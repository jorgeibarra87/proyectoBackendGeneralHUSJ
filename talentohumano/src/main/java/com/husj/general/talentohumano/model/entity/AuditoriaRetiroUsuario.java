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
@Table(name = "auditoria_retiro_usuario")
@Getter
@Setter
public class AuditoriaRetiroUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "documento", length = 32)
    private String documento;

    @Column(name = "usuario_retirado", length = 32)
    private String usuarioRetirado;

    @Column(name = "nombre_usuario_retirado", length = 255)
    private String nombreUsuarioRetirado;

    @Column(name = "usuario_ejecuta", length = 32)
    private String usuarioEjecuta;

    @Column(name = "nombre_usuario_ejecuta", length = 255)
    private String nombreUsuarioEjecuta;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "observacion", columnDefinition = "TEXT")
    private String observacion;

    @Column(name = "accion", length = 16)
    private String accion;

    @Column(name = "oculto")
    private Boolean oculto = false;
}
