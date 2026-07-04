package com.smartlife.modules.auth.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.common.error.AuthErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.auth.dto.AuthLoginRequest;
import com.smartlife.modules.auth.dto.AuthLoginResponse;
import com.smartlife.modules.auth.dto.AuthRefreshResponse;
import com.smartlife.modules.auth.dto.AuthSendCodeResponse;
import com.smartlife.modules.auth.entity.EmailLoginCodeEntity;
import com.smartlife.modules.auth.entity.UserRefreshTokenEntity;
import com.smartlife.modules.auth.mapper.AuthCodeMapper;
import com.smartlife.modules.auth.mapper.RefreshTokenMapper;
import com.smartlife.modules.user.dto.UserProfileResponse;
import com.smartlife.modules.user.entity.UserEntity;
import com.smartlife.modules.user.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_USED = "USED";
    private static final String STATUS_EXPIRED = "EXPIRED";
    private static final String ROLE_USER = "USER";
    private static final String TOKEN_TYPE_ACCESS = "ACCESS";
    private static final String TOKEN_TYPE_REFRESH = "REFRESH";

    private final AuthCodeMapper authCodeMapper;
    private final RefreshTokenMapper refreshTokenMapper;
    private final UserMapper userMapper;
    private final SmartLifeProperties properties;
    private final JavaMailSender mailSender;

    public AuthService(
            AuthCodeMapper authCodeMapper,
            RefreshTokenMapper refreshTokenMapper,
            UserMapper userMapper,
            SmartLifeProperties properties,
            JavaMailSender mailSender
    ) {
        this.authCodeMapper = authCodeMapper;
        this.refreshTokenMapper = refreshTokenMapper;
        this.userMapper = userMapper;
        this.properties = properties;
        this.mailSender = mailSender;
    }

    @Transactional
    public AuthSendCodeResponse sendCode(String email) {
        String normalizedEmail = normalizeEmail(email);
        EmailLoginCodeEntity latest = authCodeMapper.findLatestByEmail(normalizedEmail);
        LocalDateTime now = LocalDateTime.now();

        if (latest != null && latest.getLastSentAt() != null
                && latest.getLastSentAt().plusSeconds(properties.getAuth().getCodeResendIntervalSeconds()).isAfter(now)) {
            throw authException(AuthErrorCode.CODE_SEND_TOO_FREQUENT);
        }

        int sendCount = latest == null || latest.getCreatedAt() == null || !latest.getCreatedAt().toLocalDate().isEqual(now.toLocalDate())
                ? 1
                : latest.getSendCount() + 1;
        if (sendCount > properties.getAuth().getCodeDailyLimit()) {
            throw authException(AuthErrorCode.CODE_SEND_TOO_FREQUENT);
        }

        String code = generateCode();
        EmailLoginCodeEntity entity = new EmailLoginCodeEntity();
        entity.setEmail(normalizedEmail);
        entity.setCode(code);
        entity.setStatus(STATUS_ACTIVE);
        entity.setExpireAt(now.plusSeconds(properties.getAuth().getCodeExpireSeconds()));
        entity.setSendCount(sendCount);
        entity.setLastSentAt(now);
        authCodeMapper.insert(entity);

        String debugCode = null;
        if (properties.getMail().isEnabled()) {
            sendEmail(normalizedEmail, code);
        } else if (properties.getAuth().isDevDebugCodeEnabled()) {
            debugCode = code;
            log.info("Email login debug code email={} code={}", normalizedEmail, code);
        }

        return new AuthSendCodeResponse(true, debugCode);
    }

    @Transactional
    public AuthLoginResponse login(AuthLoginRequest request) {
        return loginAsRole(request, ROLE_USER);
    }

    @Transactional
    public AuthLoginResponse loginAsRole(AuthLoginRequest request, String role) {
        String normalizedEmail = normalizeEmail(request.email());
        EmailLoginCodeEntity latest = authCodeMapper.findLatestByEmail(normalizedEmail);
        if (latest == null || !STATUS_ACTIVE.equals(latest.getStatus())) {
            throw authException(AuthErrorCode.CODE_INVALID);
        }
        if (latest.getExpireAt().isBefore(LocalDateTime.now())) {
            authCodeMapper.updateAsExpired(latest.getId());
            throw authException(AuthErrorCode.CODE_EXPIRED);
        }
        if (!latest.getCode().equals(request.code())) {
            throw authException(AuthErrorCode.CODE_INVALID);
        }

        UserEntity user = userMapper.findByEmail(normalizedEmail);
        if (user == null) {
            user = new UserEntity();
            user.setEmail(normalizedEmail);
            user.setNickname(defaultNickname(normalizedEmail));
            user.setAvatar("https://example.com/avatar/default-user.png");
            user.setStatus(STATUS_ACTIVE);
            user.setDefaultCityId(userMapper.findDefaultCityIdByCode(properties.getLocation().getDefaultCityCode()));
            userMapper.insert(user);
            user = userMapper.findById(user.getId());
        }

        if (!STATUS_ACTIVE.equals(user.getStatus())) {
            throw authException(AuthErrorCode.ACCOUNT_BLOCKED);
        }

        authCodeMapper.updateAsUsed(latest.getId());
        refreshTokenMapper.revokeByUserId(user.getId());

        TokenPair tokenPair = issueTokens(user.getId(), role);
        saveRefreshToken(user.getId(), tokenPair.refreshToken(), role);
        return new AuthLoginResponse(
                tokenPair.accessToken(),
                tokenPair.refreshToken(),
                properties.getJwt().getExpireSeconds(),
                UserProfileResponse.from(user)
        );
    }

    @Transactional
    public AuthRefreshResponse refresh(String refreshToken) {
        Claims claims = parseToken(refreshToken, TOKEN_TYPE_REFRESH);
        String tokenHash = hashToken(refreshToken);
        UserRefreshTokenEntity stored = refreshTokenMapper.findActiveByTokenHash(tokenHash);
        if (stored == null || stored.getExpireAt().isBefore(LocalDateTime.now()) || stored.getRevokedAt() != null) {
            throw authException(AuthErrorCode.TOKEN_EXPIRED);
        }

        refreshTokenMapper.revokeByTokenHash(tokenHash);
        Long userId = Long.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);
        TokenPair newPair = issueTokens(userId, role);
        saveRefreshToken(userId, newPair.refreshToken(), role);
        return new AuthRefreshResponse(newPair.accessToken(), newPair.refreshToken(), properties.getJwt().getExpireSeconds());
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokenMapper.revokeByTokenHash(hashToken(refreshToken));
    }

    public Claims parseAccessToken(String accessToken) {
        return parseToken(accessToken, TOKEN_TYPE_ACCESS);
    }

    private void sendEmail(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.getMail().getFrom());
        message.setTo(email);
        message.setSubject("SmartLife 登录验证码");
        message.setText("您的验证码是：" + code + "，5分钟内有效。");
        mailSender.send(message);
    }

    private TokenPair issueTokens(Long userId, String role) {
        LocalDateTime now = LocalDateTime.now();
        String accessToken = Jwts.builder()
                .subject(String.valueOf(userId))
                .issuer(properties.getJwt().getIssuer())
                .claim("role", role)
                .claim("tokenType", TOKEN_TYPE_ACCESS)
                .issuedAt(Date.from(now.atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .expiration(Date.from(now.plusSeconds(properties.getJwt().getExpireSeconds()).atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .signWith(secretKey())
                .compact();

        String refreshToken = Jwts.builder()
                .subject(String.valueOf(userId))
                .issuer(properties.getJwt().getIssuer())
                .claim("role", role)
                .claim("tokenType", TOKEN_TYPE_REFRESH)
                .claim("nonce", UUID.randomUUID().toString())
                .issuedAt(Date.from(now.atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .expiration(Date.from(now.plusSeconds(properties.getJwt().getRefreshExpireSeconds()).atZone(java.time.ZoneId.systemDefault()).toInstant()))
                .signWith(secretKey())
                .compact();

        return new TokenPair(accessToken, refreshToken);
    }

    private void saveRefreshToken(Long userId, String refreshToken, String role) {
        UserRefreshTokenEntity entity = new UserRefreshTokenEntity();
        entity.setUserId(userId);
        entity.setTokenHash(hashToken(refreshToken));
        entity.setDeviceType("MERCHANT".equals(role) ? "ADMIN_WEB" : "WEB");
        entity.setExpireAt(LocalDateTime.now().plusSeconds(properties.getJwt().getRefreshExpireSeconds()));
        refreshTokenMapper.insert(entity);
    }

    private Claims parseToken(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!expectedType.equals(claims.get("tokenType", String.class))) {
                throw authException(AuthErrorCode.TOKEN_EXPIRED);
            }
            return claims;
        } catch (Exception exception) {
            throw authException(AuthErrorCode.TOKEN_EXPIRED);
        }
    }

    private SecretKey secretKey() {
        byte[] key = hashToken(properties.getJwt().getSecret()).getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(key, "HmacSHA256");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateCode() {
        int value = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(value);
    }

    private String defaultNickname(String email) {
        String prefix = email.split("@")[0];
        return prefix.length() > 12 ? prefix.substring(0, 12) : prefix;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : hash) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "token hash failed");
        }
    }

    private BusinessException authException(AuthErrorCode errorCode) {
        return new BusinessException(errorCode.getErrorCode(), errorCode.getMessage());
    }

    private record TokenPair(String accessToken, String refreshToken) {
    }
}
