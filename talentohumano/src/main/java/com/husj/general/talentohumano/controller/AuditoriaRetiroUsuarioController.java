package com.husj.general.talentohumano.controller;

import com.husj.general.talentohumano.model.dto.response.AuditoriaRetiroUsuarioDTO;
import com.husj.general.talentohumano.service.AuditoriaRetiroUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/talento-humano/auditoria")
@RequiredArgsConstructor
@Tag(name = "Talento Humano", description = "Auditoría de retiros/activaciones de usuarios")
public class AuditoriaRetiroUsuarioController {

    private final AuditoriaRetiroUsuarioService auditoriaService;

    @Operation(summary = "Registrar auditoría de retiro/activación",
            description = "Registra un movimiento (retiro o activación) en la auditoría.",
            tags = {"Talento Humano"})
    @PostMapping
    public ResponseEntity<AuditoriaRetiroUsuarioDTO> registrarAuditoria(@RequestBody AuditoriaRetiroUsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auditoriaService.registrarAuditoria(dto));
    }

    @Operation(summary = "Listar auditoría de retiros/activaciones",
            description = "Retorna todos los registros de auditoría.",
            tags = {"Talento Humano"})
    @GetMapping
    public ResponseEntity<List<AuditoriaRetiroUsuarioDTO>> listarAuditoria() {
        return ResponseEntity.ok(auditoriaService.listarAuditoria());
    }

    @Operation(summary = "Obtener una auditoría por id",
            description = "Retorna un registro de auditoría por su id.",
            tags = {"Talento Humano"})
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerAuditoria(@PathVariable Long id) {
        AuditoriaRetiroUsuarioDTO dto = auditoriaService.obtenerAuditoria(id);
        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Registro no encontrado"));
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Actualizar una auditoría",
            description = "Actualiza los campos editables de un registro de auditoría.",
            tags = {"Talento Humano"})
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarAuditoria(@PathVariable Long id, @RequestBody AuditoriaRetiroUsuarioDTO dto) {
        auditoriaService.actualizarAuditoria(id, dto);
        return ResponseEntity.ok(Map.of("mensaje", "Registro actualizado correctamente"));
    }

    @Operation(summary = "Eliminar una auditoría",
            description = "Elimina (oculta) un registro de auditoría por su id.",
            tags = {"Talento Humano"})
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarAuditoria(@PathVariable Long id) {
        auditoriaService.eliminarAuditoria(id);
        return ResponseEntity.ok(Map.of("mensaje", "Registro eliminado correctamente"));
    }
}
