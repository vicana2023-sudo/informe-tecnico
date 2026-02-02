package pe.gob.mincetur.informetecnico.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.mincetur.informetecnico.application.dto.CrearReunionRequest;
import pe.gob.mincetur.informetecnico.application.port.OllamaService;
import pe.gob.mincetur.informetecnico.application.port.ReunionRepository;
import pe.gob.mincetur.informetecnico.domain.model.*;
import pe.gob.mincetur.informetecnico.domain.valueobject.ReunionId;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Caso de uso: Procesar una nueva reunión.
 * Recibe imágenes y transcripción, las persiste y ejecuta el análisis con IA.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcesarReunionUseCase {

    private final ReunionRepository reunionRepository;
    private final OllamaService ollamaService;
    private final GenerarInformeUseCase generarInformeUseCase;

    /**
     * Ejecuta el procesamiento completo de una reunión.
     *
     * @param request Los metadatos de la reunión
     * @param imagenes Las imágenes capturadas
     * @param archivoTranscripcion El archivo .txt con la transcripción
     * @return La reunión procesada
     */
    public Reunion ejecutar(CrearReunionRequest request,
                           List<MultipartFile> imagenes,
                           MultipartFile archivoTranscripcion) {
        log.info("Iniciando procesamiento de reunión: {}", request.getTitulo());

        try {
            // 1. Crear entidad de dominio
            Reunion reunion = Reunion.crear(
                request.getTitulo(),
                request.getFechaReunion(),
                request.getParticipantes()
            );

            // 2. Procesar imágenes
            procesarImagenes(reunion, imagenes);

            // 3. Procesar transcripción
            procesarTranscripcion(reunion, archivoTranscripcion);

            // 4. Validar que se pueda analizar
            if (!reunion.puedeSerAnalizada()) {
                throw new IllegalStateException("La reunión no tiene los datos necesarios para ser analizada");
            }

            // 5. Guardar estado inicial
            reunion = reunionRepository.guardar(reunion);
            log.info("Reunión guardada con ID: {}", reunion.getId());

            // 6. Analizar con IA (asíncrono en producción, síncrono para demo)
            analizarConIA(reunion);

            return reunion;

        } catch (Exception e) {
            log.error("Error procesando reunión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al procesar la reunión: " + e.getMessage(), e);
        }
    }

    private void procesarImagenes(Reunion reunion, List<MultipartFile> imagenes) {
        if (imagenes == null || imagenes.isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar al menos una imagen");
        }

        log.info("Procesando {} imágenes", imagenes.size());
        int orden = 1;

        for (MultipartFile archivo : imagenes) {
            try {
                Imagen imagen = Imagen.builder()
                    .id("img_" + orden)
                    .nombre(archivo.getOriginalFilename())
                    .base64Data(Base64.getEncoder().encodeToString(archivo.getBytes()))
                    .orden(orden)
                    .contentType(archivo.getContentType())
                    .tamanioBytes(archivo.getSize())
                    .build();

                reunion.agregarImagen(imagen);
                orden++;

            } catch (Exception e) {
                log.error("Error procesando imagen {}: {}", archivo.getOriginalFilename(), e.getMessage());
                throw new RuntimeException("Error al procesar imagen: " + e.getMessage(), e);
            }
        }

        log.info("Imágenes procesadas exitosamente: {}", reunion.contarImagenes());
    }

    private void procesarTranscripcion(Reunion reunion, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar el archivo de transcripción");
        }

        try {
            String contenido = new String(archivo.getBytes(), StandardCharsets.UTF_8);

            Transcripcion transcripcion = Transcripcion.builder()
                .contenido(contenido)
                .nombreArchivo(archivo.getOriginalFilename())
                .build();

            reunion.establecerTranscripcion(transcripcion);
            log.info("Transcripción procesada: {} líneas, {} palabras",
                    transcripcion.getNumeroLineas(), transcripcion.getNumeroPalabras());

        } catch (Exception e) {
            log.error("Error procesando transcripción: {}", e.getMessage());
            throw new RuntimeException("Error al procesar transcripción: " + e.getMessage(), e);
        }
    }

    private void analizarConIA(Reunion reunion) {
        log.info("Iniciando análisis con IA para reunión: {}", reunion.getId());

        try {
            reunion.marcarComoEnProceso();
            reunionRepository.guardar(reunion);

            // Extraer datos para el análisis
            String transcripcion = reunion.getTranscripcion().getContenido();
            List<String> imagenesBase64 = reunion.getImagenes().stream()
                .map(Imagen::getBase64Data)
                .toList();

            // Llamar a Ollama
            AnalisisIA analisis = ollamaService.analizarReunion(transcripcion, imagenesBase64);
            reunion.establecerAnalisisIA(analisis);

            // Generar informe si el análisis fue exitoso
            if (analisis.fueExitoso()) {
                Informe informe = generarInformeUseCase.ejecutar(
                    analisis.getRespuestaRaw(),
                    reunion.getTitulo(),
                    reunion.getFechaReunion().toString()
                );
                reunion.establecerInforme(informe);
            }

            // Guardar resultado final
            reunionRepository.guardar(reunion);
            log.info("Análisis completado para reunión: {}", reunion.getId());

        } catch (Exception e) {
            log.error("Error en análisis de IA: {}", e.getMessage(), e);
            reunion.marcarComoError("Error en análisis de IA: " + e.getMessage());
            reunionRepository.guardar(reunion);
            throw new RuntimeException("Error en análisis de IA: " + e.getMessage(), e);
        }
    }
}
