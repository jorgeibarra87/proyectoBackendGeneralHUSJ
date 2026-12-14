package com.husj.general.talentohumano.model.dto.request;

import lombok.Data;

@Data
public class RetiroUsuarioRequest {
    private String documento;
    private String usuarioRetira;
    private String nombreUsuarioRetira;
    private String observacion;
}
