package com.vanbora.api;

import com.vanbora.api.shared.fee.FeeProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ponto de entrada da API VanBora - Responsável. Fica no pacote raiz
 * {@code com.vanbora.api} para que o component scan e o entity/repository scan do
 * Spring Boot alcancem também as classes de {@code vanbora-shared-core} (mesmo
 * pacote raiz), sem precisar de {@code @ComponentScan}/{@code @EntityScan} explícitos.
 */
@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(FeeProperties.class)
public class VanBoraResponsavelApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(VanBoraResponsavelApiApplication.class, args);
    }
}
