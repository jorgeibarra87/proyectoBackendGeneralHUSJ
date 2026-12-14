package com.husj.general.talentohumano.controller;

import com.husj.general.talentohumano.model.dto.request.ActivarUsuarioRequest;
import com.husj.general.talentohumano.model.dto.request.RetiroUsuarioRequest;
import com.husj.general.talentohumano.model.dto.response.RetiroUsuarioTrazaDTO;
import com.husj.general.talentohumano.service.RetiroUsuarioService;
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
@RequestMapping("/api-dinamica/talento-humano")
@RequiredArgsConstructor
@Tag(name = "Talento Humano", description = "Retiro, activación de usuarios y gestión de la traza")
public class RetiroUsuarioController {

    private final RetiroUsuarioService retiroUsuarioService;

    @Operation(summary = "Retirar usuario",
            description = "Actualiza el estado del usuario en Dinámica y registra la traza del movimiento.",
            tags = {"Talento Humano"})
    @PostMapping("/retirar-usuario")
    public ResponseEntity<?> retirarUsuario(@RequestBody RetiroUsuarioRequest request) {
        int afectados = retiroUsuarioService.retirar(request);
        if (afectados == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontró un usuario con el documento " + request.getDocumento()));
        }
        return ResponseEntity.ok(Map.of("mensaje", "Usuario retirado correctamente"));
    }

    @Operation(summary = "Activar usuario",
            description = "Reactivar un usuario cambiando su estado a 1 en Dinámica.",
            tags = {"Talento Humano"})
    @PostMapping("/activar-usuario")
    public ResponseEntity<?> activarUsuario(@RequestBody ActivarUsuarioRequest request) {
        int afectados = retiroUsuarioService.activar(request);
        if (afectados == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontró un usuario con el documento " + request.getDocumento()));
        }
        return ResponseEntity.ok(Map.of("mensaje", "Usuario activado correctamente"));
    }

    @Operation(summary = "Buscar usuario por documento",
            description = "Retorna el nombre (USUDESCRI) del usuario de Dinámica por documento.",
            tags = {"Talento Humano"})
    @GetMapping("/usuario/{documento}")
    public ResponseEntity<?> buscarUsuario(@PathVariable String documento) {
        String nombre = retiroUsuarioService.buscarNombreUsuario(documento);
        if (nombre == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontró un usuario con el documento " + documento));
        }
        return ResponseEntity.ok(Map.of("nombre", nombre));
    }

    @Operation(summary = "Registro de usuarios retirados",
            description = "Retorna la traza de todos los retiros de usuarios realizados.",
            tags = {"Talento Humano"})
    @GetMapping("/retirados")
    public ResponseEntity<List<RetiroUsuarioTrazaDTO>> listarRetirados() {
        return ResponseEntity.ok(retiroUsuarioService.listarTraza());
    }

    @Operation(summary = "Obtener una traza por id",
            description = "Retorna un registro de la traza por su id.",
            tags = {"Talento Humano"})
    @GetMapping("/retirados/{id}")
    public ResponseEntity<?> obtenerRetirado(@PathVariable Long id) {
        RetiroUsuarioTrazaDTO dto = retiroUsuarioService.obtenerTraza(id);
        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", "Registro no encontrado"));
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Actualizar una traza",
            description = "Actualiza los campos editables de un registro de la traza.",
            tags = {"Talento Humano"})
    @PutMapping("/retirados/{id}")
    public ResponseEntity<?> actualizarRetirado(@PathVariable Long id, @RequestBody RetiroUsuarioTrazaDTO dto) {
        retiroUsuarioService.actualizarTraza(id, dto);
        return ResponseEntity.ok(Map.of("mensaje", "Registro actualizado correctamente"));
    }

    @Operation(summary = "Eliminar una traza",
            description = "Elimina un registro de la traza por su id.",
            tags = {"Talento Humano"})
    @DeleteMapping("/retirados/{id}")
    public ResponseEntity<?> eliminarRetirado(@PathVariable Long id) {
        retiroUsuarioService.eliminarTraza(id);
        return ResponseEntity.ok(Map.of("mensaje", "Registro eliminado correctamente"));
    }
}
