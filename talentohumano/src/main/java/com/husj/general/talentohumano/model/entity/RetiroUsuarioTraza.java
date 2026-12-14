package com.husj.general.talentohumano.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "retiro_usuario_traza")
@Getter
@Setter
public class RetiroUsuarioTraza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "documento_retirado", length = 32)
    private String documentoRetirado;

    @Column(name = "usuario_retira", length = 32)
    private String usuarioRetira;

    @Column(name = "nombre_usuario_retira", length = 255)
    private String nombreUsuarioRetira;

    @Column(name = "fecha_retiro")
    private LocalDateTime fechaRetiro;

    @Column(name = "observacion", columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "estado", length = 16)
    private String estado;

    @Column(name = "oculto")
    private Boolean oculto = false;
}
