package com.realestate.erp;

import com.realestate.erp.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Real Estate ERP SaaS platform bootstrap.
 * Foundation layer only — business modules are added in subsequent iterations.
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties(AppProperties.class)
public class RealEstateErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(RealEstateErpApplication.class, args);
    }
}
