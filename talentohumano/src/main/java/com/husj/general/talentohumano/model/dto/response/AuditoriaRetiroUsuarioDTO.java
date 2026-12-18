package com.husj.general.talentohumano.model.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditoriaRetiroUsuarioDTO {
    private Long id;
    private String documento;
    private String usuarioRetirado;
    private String nombreUsuarioRetirado;
    private String usuarioEjecuta;
    private String nombreUsuarioEjecuta;
    private LocalDateTime fechaRegistro;
    private String observacion;
    private String accion;
    private Boolean oculto;
}
