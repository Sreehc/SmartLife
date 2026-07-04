package com.smartlife.config;

import com.smartlife.infrastructure.security.AuthTokenInterceptor;
import com.smartlife.infrastructure.security.CurrentUserArgumentResolver;
import com.smartlife.infrastructure.security.InternalTokenInterceptor;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final SmartLifeProperties properties;
    private final AuthTokenInterceptor authTokenInterceptor;
    private final InternalTokenInterceptor internalTokenInterceptor;
    private final CurrentUserArgumentResolver currentUserArgumentResolver;

    public WebMvcConfiguration(
            SmartLifeProperties properties,
            AuthTokenInterceptor authTokenInterceptor,
            InternalTokenInterceptor internalTokenInterceptor,
            CurrentUserArgumentResolver currentUserArgumentResolver
    ) {
        this.properties = properties;
        this.authTokenInterceptor = authTokenInterceptor;
        this.internalTokenInterceptor = internalTokenInterceptor;
        this.currentUserArgumentResolver = currentUserArgumentResolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authTokenInterceptor);
        // 内部接口 token 校验，仅对 /internal/** 生效（集成设计 §8.1）
        registry.addInterceptor(internalTokenInterceptor)
                .addPathPatterns(InternalTokenInterceptor.INTERNAL_PATH_PREFIX + "**");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(currentUserArgumentResolver);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path mediaRoot = Paths.get(properties.getMedia().getPublicRoot()).toAbsolutePath().normalize();
        String publicUrlPrefix = normalizePublicUrlPrefix(properties.getMedia().getPublicUrlPrefix());
        registry.addResourceHandler(publicUrlPrefix + "/**")
                .addResourceLocations(mediaRoot.toUri().toString());
    }

    private String normalizePublicUrlPrefix(String publicUrlPrefix) {
        if (publicUrlPrefix == null || publicUrlPrefix.isBlank()) {
            return "/media";
        }
        return publicUrlPrefix.startsWith("/") ? publicUrlPrefix : "/" + publicUrlPrefix;
    }
}
