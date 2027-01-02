package com.gojoego.portfolio.config;

import java.util.List;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

@Configuration(proxyBeanMethods = false)
@Profile("db")
class DatabaseConfig {

    // Check before Flyway opens a connection with unresolved datasource placeholders.
    @Bean
    static BeanFactoryPostProcessor requiredDatabaseSettings(Environment environment) {
        return factory -> {
            for (String name : List.of("DB_URL", "DB_USERNAME", "DB_PASSWORD")) {
                if (!StringUtils.hasText(environment.getProperty(name))) {
                    throw new IllegalStateException("The db profile requires " + name);
                }
            }
        };
    }
}
