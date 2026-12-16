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

    @Value("${spring.datasource.talentohumano-auditoria.jdbc-url}")
    private String auditoriaUrl;

    @Value("${spring.datasource.talentohumano-auditoria.username}")
    private String auditoriaUser;

    @Value("${spring.datasource.talentohumano-auditoria.password}")
    private String auditoriaPassword;

    @Bean
    public DataSource talentohumanoAuditoriaDataSource() {
        log.info("Iniciando PostgreSQL datasource (talento humano auditoria): {}", auditoriaUrl);
        return DataSourceBuilder.create()
                .url(auditoriaUrl)
                .username(auditoriaUser)
                .password(auditoriaPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }
}
