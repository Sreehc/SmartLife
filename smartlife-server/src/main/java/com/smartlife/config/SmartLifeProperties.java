package com.smartlife.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "smartlife")
public class SmartLifeProperties {

    private final Jwt jwt = new Jwt();
    private final Cache cache = new Cache();
    private final Auth auth = new Auth();
    private final Mail mail = new Mail();
    private final Location location = new Location();
    private final Media media = new Media();
    private final Flashsale flashsale = new Flashsale();
    private final Admin admin = new Admin();
    private final SmartLifeAi smartlifeAi = new SmartLifeAi();

    public Jwt getJwt() {
        return jwt;
    }

    public Cache getCache() {
        return cache;
    }

    public Auth getAuth() {
        return auth;
    }

    public Mail getMail() {
        return mail;
    }

    public Location getLocation() {
        return location;
    }

    public Media getMedia() {
        return media;
    }

    public Flashsale getFlashsale() {
        return flashsale;
    }

    public Admin getAdmin() {
        return admin;
    }

    public SmartLifeAi getSmartlifeAi() {
        return smartlifeAi;
    }

    public static class SmartLifeAi {
        private boolean enabled = true;
        private String baseUrl = "http://smartlife-ai:8000";
        private String internalToken = "";
        private long connectTimeoutMs = 1000;
        private long readTimeoutMs = 8000;
        private final CircuitBreaker circuitBreaker = new CircuitBreaker();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getInternalToken() {
            return internalToken;
        }

        public void setInternalToken(String internalToken) {
            this.internalToken = internalToken;
        }

        public long getConnectTimeoutMs() {
            return connectTimeoutMs;
        }

        public void setConnectTimeoutMs(long connectTimeoutMs) {
            this.connectTimeoutMs = connectTimeoutMs;
        }

        public long getReadTimeoutMs() {
            return readTimeoutMs;
        }

        public void setReadTimeoutMs(long readTimeoutMs) {
            this.readTimeoutMs = readTimeoutMs;
        }

        public CircuitBreaker getCircuitBreaker() {
            return circuitBreaker;
        }

        public static class CircuitBreaker {
            private int failureThreshold = 5;
            private long openDurationMs = 30000;

            public int getFailureThreshold() {
                return failureThreshold;
            }

            public void setFailureThreshold(int failureThreshold) {
                this.failureThreshold = failureThreshold;
            }

            public long getOpenDurationMs() {
                return openDurationMs;
            }

            public void setOpenDurationMs(long openDurationMs) {
                this.openDurationMs = openDurationMs;
            }
        }
    }

    public static class Jwt {
        private String issuer = "smartlife";
        private String secret = "change-me";
        private long expireSeconds = 7200;
        private long refreshExpireSeconds = 604800;

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpireSeconds() {
            return expireSeconds;
        }

        public void setExpireSeconds(long expireSeconds) {
            this.expireSeconds = expireSeconds;
        }

        public long getRefreshExpireSeconds() {
            return refreshExpireSeconds;
        }

        public void setRefreshExpireSeconds(long refreshExpireSeconds) {
            this.refreshExpireSeconds = refreshExpireSeconds;
        }
    }

    public static class Cache {
        private long defaultTtlSeconds = 300;

        public long getDefaultTtlSeconds() {
            return defaultTtlSeconds;
        }

        public void setDefaultTtlSeconds(long defaultTtlSeconds) {
            this.defaultTtlSeconds = defaultTtlSeconds;
        }
    }

    public static class Auth {
        private long codeExpireSeconds = 300;
        private long codeResendIntervalSeconds = 60;
        private int codeDailyLimit = 20;
        private boolean devDebugCodeEnabled = true;

        public long getCodeExpireSeconds() {
            return codeExpireSeconds;
        }

        public void setCodeExpireSeconds(long codeExpireSeconds) {
            this.codeExpireSeconds = codeExpireSeconds;
        }

        public long getCodeResendIntervalSeconds() {
            return codeResendIntervalSeconds;
        }

        public void setCodeResendIntervalSeconds(long codeResendIntervalSeconds) {
            this.codeResendIntervalSeconds = codeResendIntervalSeconds;
        }

        public int getCodeDailyLimit() {
            return codeDailyLimit;
        }

        public void setCodeDailyLimit(int codeDailyLimit) {
            this.codeDailyLimit = codeDailyLimit;
        }

        public boolean isDevDebugCodeEnabled() {
            return devDebugCodeEnabled;
        }

        public void setDevDebugCodeEnabled(boolean devDebugCodeEnabled) {
            this.devDebugCodeEnabled = devDebugCodeEnabled;
        }
    }

    public static class Mail {
        private boolean enabled;
        private String from = "noreply@smartlife.local";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }
    }

    public static class Location {
        private String defaultCityCode = "SH";

        public String getDefaultCityCode() {
            return defaultCityCode;
        }

        public void setDefaultCityCode(String defaultCityCode) {
            this.defaultCityCode = defaultCityCode;
        }
    }

    public static class Media {
        private String publicRoot = "storage/public";
        private String publicUrlPrefix = "/media";

        public String getPublicRoot() {
            return publicRoot;
        }

        public void setPublicRoot(String publicRoot) {
            this.publicRoot = publicRoot;
        }

        public String getPublicUrlPrefix() {
            return publicUrlPrefix;
        }

        public void setPublicUrlPrefix(String publicUrlPrefix) {
            this.publicUrlPrefix = publicUrlPrefix;
        }
    }

    public static class Flashsale {
        private String redisPrefix = "flashsale";
        private String queueName = "flashsale.order.create.queue";
        private String exchange = "flashsale.order.exchange";
        private String routingKey = "flashsale.order.create";
        private long taskExpireSeconds = 900;
        private boolean consumerEnabled = false;

        public String getRedisPrefix() {
            return redisPrefix;
        }

        public void setRedisPrefix(String redisPrefix) {
            this.redisPrefix = redisPrefix;
        }

        public String getQueueName() {
            return queueName;
        }

        public void setQueueName(String queueName) {
            this.queueName = queueName;
        }

        public String getExchange() {
            return exchange;
        }

        public void setExchange(String exchange) {
            this.exchange = exchange;
        }

        public String getRoutingKey() {
            return routingKey;
        }

        public void setRoutingKey(String routingKey) {
            this.routingKey = routingKey;
        }

        public long getTaskExpireSeconds() {
            return taskExpireSeconds;
        }

        public void setTaskExpireSeconds(long taskExpireSeconds) {
            this.taskExpireSeconds = taskExpireSeconds;
        }

        public boolean isConsumerEnabled() {
            return consumerEnabled;
        }

        public void setConsumerEnabled(boolean consumerEnabled) {
            this.consumerEnabled = consumerEnabled;
        }
    }

    public static class Admin {
        private String defaultAdminEmail = "user1@smartlife.local";

        public String getDefaultAdminEmail() {
            return defaultAdminEmail;
        }

        public void setDefaultAdminEmail(String defaultAdminEmail) {
            this.defaultAdminEmail = defaultAdminEmail;
        }
    }
}
