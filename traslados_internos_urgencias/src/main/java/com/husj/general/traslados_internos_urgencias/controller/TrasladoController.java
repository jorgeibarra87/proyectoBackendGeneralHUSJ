package com.husj.general.traslados_internos_urgencias.controller;

import com.husj.general.traslados_internos_urgencias.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados_internos_urgencias.service.TrasladoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/traslados-internos")
@RequiredArgsConstructor
@Tag(name = "Traslados Internos Quitados", description = "Gestión de traslados internos quitados (tabla local)")
public class TrasladoController {

    private final TrasladoService trasladoService;

    @Operation(summary = "Quitar traslados internos",
            description = "Guarda los traslados internos (por OID) para que no se muestren.",
            tags = {"Traslados Internos"})
    @PostMapping("/quitar")
    public ResponseEntity<Void> quitar(@RequestBody List<TrasladoResponseDTO> traslados) {
        trasladoService.quitar(traslados);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Listar traslados internos quitados",
            description = "Retorna los traslados internos que fueron quitados.",
            tags = {"Traslados Internos"})
    @GetMapping("/quitados")
    public ResponseEntity<List<TrasladoResponseDTO>> listarQuitados() {
        return ResponseEntity.ok(trasladoService.listarQuitados());
    }

    @Operation(summary = "Restaurar traslados internos",
            description = "Restaura (muestra de nuevo) los traslados internos indicados por OID.",
            tags = {"Traslados Internos"})
    @PostMapping("/restaurar")
    public ResponseEntity<Void> restaurar(@RequestBody List<String> oids) {
        trasladoService.restaurar(oids);
        return ResponseEntity.ok().build();
    }
}
