package io.modernpay.api;

import io.modernpay.processor.ProcesseurPaiementModerne;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "io.modernpay")
@EntityScan(basePackages = "io.modernpay.infrastructure.persistence")
@EnableJpaRepositories(basePackages = "io.modernpay.infrastructure.persistence")
public class ModernPayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ModernPayApplication.class, args);
    }

    @Bean
    public ProcesseurPaiementModerne processeurPaiementModerne() {
        return new ProcesseurPaiementModerne();
    }
}
