package com.husj.general.traslados_internos_urgencias.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "traslado_interno_quitado")
@Getter
@Setter
public class TrasladoQuitado {

    @Id
    @Column(name = "identificador", nullable = false, length = 64)
    private String identificador;

    @Column(name = "hc", length = 32)
    private String hc;

    @Column(name = "nombre", length = 255)
    private String nombre;

    @Column(name = "fecha_atencion", length = 32)
    private String fechaAtencion;

    @Column(name = "hora", length = 16)
    private String hora;

    @Column(name = "area", length = 255)
    private String area;

    @Column(name = "destino", length = 255)
    private String destino;

    @Column(name = "fecha_quitado")
    private LocalDateTime fechaQuitado;
}
