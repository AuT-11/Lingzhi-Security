package com.chainera.sentinelbackend.config;

import com.chainera.sentinelbackend.service.AppDataService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("mysql")
public class LegacyDataMigration {
    @Bean
    ApplicationRunner migrateLegacyPasswords(AppDataService appDataService) {
        return args -> appDataService.migrateLegacyPasswords();
    }
}
