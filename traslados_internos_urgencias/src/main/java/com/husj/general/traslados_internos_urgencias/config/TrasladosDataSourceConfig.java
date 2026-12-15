package com.husj.general.traslados_internos_urgencias.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
@Slf4j
public class TrasladosDataSourceConfig {

    @Value("${spring.datasource.quitados.jdbc-url}")
    private String quitadosUrl;

    @Value("${spring.datasource.quitados.username}")
    private String quitadosUser;

    @Value("${spring.datasource.quitados.password}")
    private String quitadosPassword;

    @Bean
    public DataSource trasladosQuitadosDataSource() {
        log.info("Iniciando PostgreSQL datasource (traslados quitados): {}", quitadosUrl);
        return DataSourceBuilder.create()
                .url(quitadosUrl)
                .username(quitadosUser)
                .password(quitadosPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
    }
}
