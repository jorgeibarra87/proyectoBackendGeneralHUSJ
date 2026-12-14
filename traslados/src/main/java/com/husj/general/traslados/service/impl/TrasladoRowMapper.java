package com.husj.general.traslados.service.impl;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TrasladoRowMapper implements RowMapper<TrasladoResponseDTO> {

    @Override
    public TrasladoResponseDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
        TrasladoResponseDTO dto = new TrasladoResponseDTO();
        Object oid = rs.getObject("OID");
        dto.setOid(oid == null ? null : String.valueOf(oid));
        dto.setHc(trim(rs.getString("HC")));
        dto.setNombre(trim(rs.getString("NOMBRE")));
        Object edad = rs.getObject("EDAD");
        dto.setEdad(edad instanceof Number n ? n.intValue() : null);
        dto.setEntidad(trim(rs.getString("ENTIDAD")));
        dto.setArea(trim(rs.getString("AREA")));
        dto.setFechaAtencion(trim(rs.getString("FECHA_ATENCION")));
        dto.setHora(trim(rs.getString("HORA")));
        dto.setTrasladoInterno(trim(rs.getString("TRASLADO_INTERNO")));
        dto.setDestino(trim(rs.getString("DESTINO")));
        return dto;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
