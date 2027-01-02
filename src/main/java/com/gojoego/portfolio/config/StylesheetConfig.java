package com.gojoego.portfolio.config;

import java.time.Duration;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.ResourceUrlEncodingFilter;
import org.springframework.web.servlet.resource.VersionResourceResolver;

@Configuration(proxyBeanMethods = false)
class StylesheetConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registerCss(registry, "/css/**", CacheControl.noCache());
        registerCss(registry, "/css/app-{version:[a-f0-9]{32}}.css",
                CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
    }

    private void registerCss(ResourceHandlerRegistry registry, String pattern, CacheControl cacheControl) {
        registry.addResourceHandler(pattern)
                .addResourceLocations("classpath:/static/css/")
                .setCacheControl(cacheControl)
                .resourceChain(false)
                .addResolver(new VersionResourceResolver().addContentVersionStrategy("/**"));
    }

    @Bean
    FilterRegistrationBean<ResourceUrlEncodingFilter> resourceUrlEncodingFilter() {
        var registration = new FilterRegistrationBean<>(new ResourceUrlEncodingFilter());
        registration.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ERROR);
        return registration;
    }
}
