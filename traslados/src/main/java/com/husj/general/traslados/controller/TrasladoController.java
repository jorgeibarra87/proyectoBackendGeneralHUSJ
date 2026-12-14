package com.husj.general.traslados.controller;

import com.husj.general.traslados.model.dto.response.TrasladoResponseDTO;
import com.husj.general.traslados.service.TrasladoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api-dinamica/traslados-internos")
@RequiredArgsConstructor
@Tag(name = "Traslados Internos", description = "Pacientes con traslado interno desde urgencias (Dinámica)")
public class TrasladoController {

    private final TrasladoService trasladoService;

    @Operation(summary = "Listar traslados internos por rango de fechas",
            description = "Retorna los pacientes con traslado interno desde urgencias entre dos fechas.",
            tags = {"Traslados Internos"})
    @GetMapping
    public ResponseEntity<List<TrasladoResponseDTO>> listarPorRangoFechas(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        log.info("GET /api-dinamica/traslados-internos - fechaInicio: {}, fechaFin: {}", fechaInicio, fechaFin);
        List<TrasladoResponseDTO> response = trasladoService.listarPorRangoFechas(fechaInicio, fechaFin);
        log.info("Total registros: {}", response.size());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Quitar traslados internos",
            description = "Marca los traslados internos (por OID) para que no se muestren en consultas futuras.",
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
