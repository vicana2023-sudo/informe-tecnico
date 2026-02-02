package pe.gob.mincetur.informetecnico.infrastructure.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.mincetur.informetecnico.application.dto.*;
import pe.gob.mincetur.informetecnico.application.usecase.ConsultarReunionUseCase;
import pe.gob.mincetur.informetecnico.application.usecase.ProcesarReunionUseCase;
import pe.gob.mincetur.informetecnico.domain.model.Reunion;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para operaciones con Reuniones.
 * Expone los endpoints para el frontend Angular.
 */
@Slf4j
@RestController
@RequestMapping("/reuniones")
@RequiredArgsConstructor
public class ReunionController {

    private final ProcesarReunionUseCase procesarReunionUseCase;
    private final ConsultarReunionUseCase consultarReunionUseCase;

    /**
     * POST /reuniones
     * Carga una nueva reunión con imágenes y transcripción.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReunionResponse> crearReunion(
            @RequestParam("titulo") String titulo,
            @RequestParam("fechaReunion") String fechaReunion,
            @RequestParam(value = "participantes", required = false) List<String> participantes,
            @RequestParam("imagenes") List<MultipartFile> imagenes,
            @RequestParam("transcripcion") MultipartFile transcripcion) {

        log.info("POST /reuniones - Crear nueva reunión: {}", titulo);

        try {
            // Construir request
            CrearReunionRequest request = CrearReunionRequest.builder()
                .titulo(titulo)
                .fechaReunion(LocalDateTime.parse(fechaReunion))
                .participantes(participantes)
                .build();

            // Procesar
            Reunion reunion = procesarReunionUseCase.ejecutar(request, imagenes, transcripcion);

            // Convertir a DTO de respuesta
            ReunionResponse response = convertirAResponse(reunion);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.error("Error de validación: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error creando reunión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al procesar la reunión: " + e.getMessage());
        }
    }

    /**
     * GET /reuniones/{id}
     * Obtiene una reunión por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReunionResponse> obtenerReunion(@PathVariable String id) {
        log.info("GET /reuniones/{}", id);

        try {
            Reunion reunion = consultarReunionUseCase.buscarPorId(id);
            ReunionResponse response = convertirAResponse(reunion);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Reunión no encontrada: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /reuniones
     * Lista todas las reuniones.
     */
    @GetMapping
    public ResponseEntity<List<ReunionResponse>> listarReuniones(
            @RequestParam(value = "estado", required = false) String estado) {

        log.info("GET /reuniones - Estado: {}", estado);

        try {
            List<Reunion> reuniones;

            if (estado != null && !estado.isBlank()) {
                reuniones = consultarReunionUseCase.listarPorEstado(estado);
            } else {
                reuniones = consultarReunionUseCase.listarTodas();
            }

            List<ReunionResponse> responses = reuniones.stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());

            return ResponseEntity.ok(responses);

        } catch (Exception e) {
            log.error("Error listando reuniones: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar reuniones");
        }
    }

    /**
     * GET /reuniones/{id}/informe
     * Obtiene el informe generado de una reunión.
     */
    @GetMapping("/{id}/informe")
    public ResponseEntity<InformeResponse> obtenerInforme(@PathVariable String id) {
        log.info("GET /reuniones/{}/informe", id);

        try {
            Reunion reunion = consultarReunionUseCase.buscarPorId(id);

            if (reunion.getInforme() == null) {
                log.warn("La reunión {} no tiene informe generado", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            InformeResponse response = convertirAInformeResponse(reunion);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error obteniendo informe: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    // ========== CONVERSIÓN A DTOs ==========

    private ReunionResponse convertirAResponse(Reunion reunion) {
        return ReunionResponse.builder()
            .id(reunion.getId().toString())
            .titulo(reunion.getTitulo())
            .fechaReunion(reunion.getFechaReunion())
            .participantes(reunion.getParticipantes())
            .estado(reunion.getEstado())
            .cantidadImagenes(reunion.contarImagenes())
            .tieneTranscripcion(reunion.getTranscripcion() != null)
            .tieneAnalisis(reunion.getAnalisisIA() != null)
            .tieneInforme(reunion.getInforme() != null)
            .fechaCreacion(reunion.getFechaCreacion())
            .fechaActualizacion(reunion.getFechaActualizacion())
            .build();
    }

    private InformeResponse convertirAInformeResponse(Reunion reunion) {
        var informe = reunion.getInforme();

        List<HallazgoDto> hallazgosDto = null;
        if (informe.getHallazgos() != null) {
            hallazgosDto = informe.getHallazgos().stream()
                .map(h -> HallazgoDto.builder()
                    .descripcion(h.getDescripcion())
                    .certeza(h.getCerteza().name())
                    .categoria(h.getCategoria())
                    .fuente(h.getFuente())
                    .build())
                .collect(Collectors.toList());
        }

        List<AcuerdoDto> acuerdosDto = null;
        if (informe.getAcuerdos() != null) {
            acuerdosDto = informe.getAcuerdos().stream()
                .map(a -> AcuerdoDto.builder()
                    .descripcion(a.getDescripcion())
                    .responsable(a.getResponsable())
                    .fechaCompromiso(a.getFechaCompromiso())
                    .certeza(a.getCerteza().name())
                    .estado(a.getEstado())
                    .build())
                .collect(Collectors.toList());
        }

        return InformeResponse.builder()
            .contenido(informe.getContenido())
            .hallazgos(hallazgosDto)
            .acuerdos(acuerdosDto)
            .compromisos(informe.getCompromisos())
            .fechaGeneracion(informe.getFechaGeneracion())
            .conclusion(informe.getConclusion())
            .recomendaciones(informe.getRecomendaciones())
            .build();
    }
}
