package com.husj.general.talentohumano.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
@Slf4j
public class TalentoHumanoDataSourceConfig {

    @Value("${spring.datasource.talentohumano-traza.jdbc-url}")
    private String trazaUrl;

    @Value("${spring.datasource.talentohumano-traza.username}")
    private String trazaUser;

    @Value("${spring.datasource.talentohumano-traza.password}")
    private String trazaPassword;

    @Bean
    public DataSource talentohumanoTrazaDataSource() {
        log.info("Iniciando PostgreSQL datasource (talento humano traza): {}", trazaUrl);
        return DataSourceBuilder.create()
                .url(trazaUrl)
                .username(trazaUser)
                .password(trazaPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }
}
