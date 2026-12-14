package com.husj.general.talentohumano.model.dto.request;

import lombok.Data;

@Data
public class ActivarUsuarioRequest {
    private String documento;
    private String usuarioActiva;
    private String nombreUsuarioActiva;
    private String observacion;
}
