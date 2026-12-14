package com.husj.general.traslados.model.dto.response;

import lombok.Data;

@Data
public class TrasladoResponseDTO {
    private String oid;
    private String hc;
    private String nombre;
    private Integer edad;
    private String entidad;
    private String area;
    private String fechaAtencion;
    private String hora;
    private String trasladoInterno;
    private String destino;
}
