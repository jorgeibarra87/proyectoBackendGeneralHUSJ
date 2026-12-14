package com.husj.general.talentohumano.model.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RetiroUsuarioTrazaDTO {
    private Long id;
    private String documentoRetirado;
    private String usuarioRetira;
    private String nombreUsuarioRetira;
    private LocalDateTime fechaRetiro;
    private String observacion;
    private String estado;
    private Boolean oculto;
}
