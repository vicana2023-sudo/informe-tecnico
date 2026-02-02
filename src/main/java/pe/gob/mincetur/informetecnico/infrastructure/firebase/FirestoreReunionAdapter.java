package pe.gob.mincetur.informetecnico.infrastructure.firebase;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import pe.gob.mincetur.informetecnico.application.port.ReunionRepository;
import pe.gob.mincetur.informetecnico.domain.model.*;
import pe.gob.mincetur.informetecnico.domain.valueobject.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Adaptador de Firebase Firestore para persistencia de Reuniones.
 * Implementa el puerto ReunionRepository usando Firestore.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class FirestoreReunionAdapter implements ReunionRepository {

    private final Firestore firestore;

    @Value("${firebase.collection.reuniones}")
    private String collectionName;

    @Override
    public Reunion guardar(Reunion reunion) {
        log.info("Guardando reunión en Firestore: {}", reunion.getId());

        try {
            String docId = reunion.getId().toString();
            DocumentReference docRef = firestore.collection(collectionName).document(docId);

            // Convertir a Map para Firestore
            Map<String, Object> reunionData = convertirAMap(reunion);

            // Guardar documento principal
            ApiFuture<WriteResult> result = docRef.set(reunionData);
            result.get(); // Wait for completion

            // Guardar imágenes en subcollection
            guardarImagenes(docRef, reunion.getImagenes());

            log.info("Reunión guardada exitosamente: {}", docId);
            return reunion;

        } catch (Exception e) {
            log.error("Error guardando reunión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al guardar reunión en Firestore", e);
        }
    }

    @Override
    public Optional<Reunion> buscarPorId(ReunionId id) {
        log.info("Buscando reunión por ID: {}", id);

        try {
            DocumentReference docRef = firestore.collection(collectionName).document(id.toString());
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (!document.exists()) {
                log.warn("Reunión no encontrada: {}", id);
                return Optional.empty();
            }

            // Convertir de Firestore a dominio
            Reunion reunion = convertirAReunion(document);

            // Cargar imágenes desde subcollection
            List<Imagen> imagenes = cargarImagenes(docRef);
            reunion.setImagenes(imagenes);

            log.info("Reunión encontrada: {}", id);
            return Optional.of(reunion);

        } catch (Exception e) {
            log.error("Error buscando reunión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al buscar reunión en Firestore", e);
        }
    }

    @Override
    public List<Reunion> listarTodas() {
        log.info("Listando todas las reuniones");

        try {
            ApiFuture<QuerySnapshot> future = firestore.collection(collectionName).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            return documents.stream()
                .map(this::convertirAReunion)
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error listando reuniones: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar reuniones", e);
        }
    }

    @Override
    public List<Reunion> listarPorEstado(String estado) {
        log.info("Listando reuniones por estado: {}", estado);

        try {
            Query query = firestore.collection(collectionName)
                .whereEqualTo("estado", estado);

            ApiFuture<QuerySnapshot> future = query.get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            return documents.stream()
                .map(this::convertirAReunion)
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error listando por estado: {}", e.getMessage(), e);
            throw new RuntimeException("Error al listar reuniones por estado", e);
        }
    }

    @Override
    public boolean eliminar(ReunionId id) {
        log.info("Eliminando reunión: {}", id);

        try {
            DocumentReference docRef = firestore.collection(collectionName).document(id.toString());

            // Eliminar subcollection de imágenes primero
            eliminarImagenes(docRef);

            // Eliminar documento principal
            ApiFuture<WriteResult> result = docRef.delete();
            result.get();

            log.info("Reunión eliminada: {}", id);
            return true;

        } catch (Exception e) {
            log.error("Error eliminando reunión: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public void actualizarEstado(ReunionId id, String nuevoEstado) {
        log.info("Actualizando estado de reunión {} a {}", id, nuevoEstado);

        try {
            DocumentReference docRef = firestore.collection(collectionName).document(id.toString());

            Map<String, Object> updates = new HashMap<>();
            updates.put("estado", nuevoEstado);
            updates.put("fechaActualizacion", new Date());

            ApiFuture<WriteResult> result = docRef.update(updates);
            result.get();

            log.info("Estado actualizado exitosamente");

        } catch (Exception e) {
            log.error("Error actualizando estado: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar estado", e);
        }
    }

    // ========== MÉTODOS PRIVADOS DE CONVERSIÓN ==========

    private Map<String, Object> convertirAMap(Reunion reunion) {
        Map<String, Object> data = new HashMap<>();

        data.put("titulo", reunion.getTitulo());
        data.put("fechaReunion", convertirLocalDateTimeADate(reunion.getFechaReunion()));
        data.put("participantes", reunion.getParticipantes());
        data.put("estado", reunion.getEstado());
        data.put("fechaCreacion", convertirLocalDateTimeADate(reunion.getFechaCreacion()));
        data.put("fechaActualizacion", convertirLocalDateTimeADate(reunion.getFechaActualizacion()));

        // Transcripción
        if (reunion.getTranscripcion() != null) {
            data.put("transcripcion", convertirTranscripcionAMap(reunion.getTranscripcion()));
        }

        // Análisis IA
        if (reunion.getAnalisisIA() != null) {
            data.put("analisisIA", convertirAnalisisIAAMap(reunion.getAnalisisIA()));
        }

        // Informe
        if (reunion.getInforme() != null) {
            data.put("informe", convertirInformeAMap(reunion.getInforme()));
        }

        return data;
    }

    private Map<String, Object> convertirTranscripcionAMap(Transcripcion t) {
        Map<String, Object> map = new HashMap<>();
        map.put("contenido", t.getContenido());
        map.put("nombreArchivo", t.getNombreArchivo());
        map.put("numeroLineas", t.getNumeroLineas());
        map.put("numeroPalabras", t.getNumeroPalabras());
        return map;
    }

    private Map<String, Object> convertirAnalisisIAAMap(AnalisisIA a) {
        Map<String, Object> map = new HashMap<>();
        map.put("promptEnviado", a.getPromptEnviado());
        map.put("respuestaRaw", a.getRespuestaRaw());
        map.put("modelo", a.getModelo());
        map.put("fechaAnalisis", convertirLocalDateTimeADate(a.getFechaAnalisis()));
        map.put("tokensUtilizados", a.getTokensUtilizados());
        map.put("tiempoProcesamientoMs", a.getTiempoProcesamientoMs());
        map.put("exitoso", a.getExitoso());
        map.put("errorMensaje", a.getErrorMensaje());
        return map;
    }

    private Map<String, Object> convertirInformeAMap(Informe i) {
        Map<String, Object> map = new HashMap<>();
        map.put("contenido", i.getContenido());
        map.put("fechaGeneracion", convertirLocalDateTimeADate(i.getFechaGeneracion()));
        map.put("conclusion", i.getConclusion());

        // Hallazgos
        if (i.getHallazgos() != null) {
            List<Map<String, Object>> hallazgos = i.getHallazgos().stream()
                .map(this::convertirHallazgoAMap)
                .collect(Collectors.toList());
            map.put("hallazgos", hallazgos);
        }

        // Acuerdos
        if (i.getAcuerdos() != null) {
            List<Map<String, Object>> acuerdos = i.getAcuerdos().stream()
                .map(this::convertirAcuerdoAMap)
                .collect(Collectors.toList());
            map.put("acuerdos", acuerdos);
        }

        map.put("compromisos", i.getCompromisos());
        map.put("recomendaciones", i.getRecomendaciones());

        return map;
    }

    private Map<String, Object> convertirHallazgoAMap(Hallazgo h) {
        Map<String, Object> map = new HashMap<>();
        map.put("descripcion", h.getDescripcion());
        map.put("certeza", h.getCerteza().name());
        map.put("categoria", h.getCategoria());
        map.put("fuente", h.getFuente());
        return map;
    }

    private Map<String, Object> convertirAcuerdoAMap(Acuerdo a) {
        Map<String, Object> map = new HashMap<>();
        map.put("descripcion", a.getDescripcion());
        map.put("responsable", a.getResponsable());
        map.put("fechaCompromiso", a.getFechaCompromiso() != null ? a.getFechaCompromiso().toString() : null);
        map.put("certeza", a.getCerteza().name());
        map.put("estado", a.getEstado());
        return map;
    }

    private Reunion convertirAReunion(DocumentSnapshot doc) {
        Reunion reunion = new Reunion();
        reunion.setId(ReunionId.of(doc.getId()));
        reunion.setTitulo(doc.getString("titulo"));
        reunion.setFechaReunion(convertirDateALocalDateTime((Date) doc.get("fechaReunion")));
        reunion.setParticipantes((List<String>) doc.get("participantes"));
        reunion.setEstado(doc.getString("estado"));
        reunion.setFechaCreacion(convertirDateALocalDateTime((Date) doc.get("fechaCreacion")));
        reunion.setFechaActualizacion(convertirDateALocalDateTime((Date) doc.get("fechaActualizacion")));

        // Transcripción
        Map<String, Object> transcripcionMap = (Map<String, Object>) doc.get("transcripcion");
        if (transcripcionMap != null) {
            reunion.setTranscripcion(convertirMapATranscripcion(transcripcionMap));
        }

        // Análisis IA
        Map<String, Object> analisisMap = (Map<String, Object>) doc.get("analisisIA");
        if (analisisMap != null) {
            reunion.setAnalisisIA(convertirMapAAnalisisIA(analisisMap));
        }

        // Informe
        Map<String, Object> informeMap = (Map<String, Object>) doc.get("informe");
        if (informeMap != null) {
            reunion.setInforme(convertirMapAInforme(informeMap));
        }

        return reunion;
    }

    private Transcripcion convertirMapATranscripcion(Map<String, Object> map) {
        return Transcripcion.builder()
            .contenido((String) map.get("contenido"))
            .nombreArchivo((String) map.get("nombreArchivo"))
            .numeroLineas(((Number) map.getOrDefault("numeroLineas", 0)).intValue())
            .numeroPalabras(((Number) map.getOrDefault("numeroPalabras", 0)).intValue())
            .build();
    }

    private AnalisisIA convertirMapAAnalisisIA(Map<String, Object> map) {
        return AnalisisIA.builder()
            .promptEnviado((String) map.get("promptEnviado"))
            .respuestaRaw((String) map.get("respuestaRaw"))
            .modelo((String) map.get("modelo"))
            .fechaAnalisis(convertirDateALocalDateTime((Date) map.get("fechaAnalisis")))
            .tokensUtilizados(map.get("tokensUtilizados") != null ? ((Number) map.get("tokensUtilizados")).intValue() : null)
            .tiempoProcesamientoMs(map.get("tiempoProcesamientoMs") != null ? ((Number) map.get("tiempoProcesamientoMs")).longValue() : null)
            .exitoso((Boolean) map.get("exitoso"))
            .errorMensaje((String) map.get("errorMensaje"))
            .build();
    }

    private Informe convertirMapAInforme(Map<String, Object> map) {
        Informe informe = Informe.builder()
            .contenido((String) map.get("contenido"))
            .fechaGeneracion(convertirDateALocalDateTime((Date) map.get("fechaGeneracion")))
            .conclusion((String) map.get("conclusion"))
            .compromisos((List<String>) map.get("compromisos"))
            .recomendaciones((List<String>) map.get("recomendaciones"))
            .build();

        // Hallazgos
        List<Map<String, Object>> hallazgosMap = (List<Map<String, Object>>) map.get("hallazgos");
        if (hallazgosMap != null) {
            List<Hallazgo> hallazgos = hallazgosMap.stream()
                .map(this::convertirMapAHallazgo)
                .collect(Collectors.toList());
            informe.setHallazgos(hallazgos);
        }

        // Acuerdos
        List<Map<String, Object>> acuerdosMap = (List<Map<String, Object>>) map.get("acuerdos");
        if (acuerdosMap != null) {
            List<Acuerdo> acuerdos = acuerdosMap.stream()
                .map(this::convertirMapAAcuerdo)
                .collect(Collectors.toList());
            informe.setAcuerdos(acuerdos);
        }

        return informe;
    }

    private Hallazgo convertirMapAHallazgo(Map<String, Object> map) {
        return Hallazgo.builder()
            .descripcion((String) map.get("descripcion"))
            .certeza(NivelCerteza.valueOf((String) map.get("certeza")))
            .categoria((String) map.get("categoria"))
            .fuente((String) map.get("fuente"))
            .build();
    }

    private Acuerdo convertirMapAAcuerdo(Map<String, Object> map) {
        return Acuerdo.builder()
            .descripcion((String) map.get("descripcion"))
            .responsable((String) map.get("responsable"))
            .fechaCompromiso(map.get("fechaCompromiso") != null ?
                java.time.LocalDate.parse((String) map.get("fechaCompromiso")) : null)
            .certeza(NivelCerteza.valueOf((String) map.get("certeza")))
            .estado((String) map.get("estado"))
            .build();
    }

    // ========== MANEJO DE IMÁGENES (SUBCOLLECTION) ==========

    private void guardarImagenes(DocumentReference docRef, List<Imagen> imagenes) throws ExecutionException, InterruptedException {
        if (imagenes == null || imagenes.isEmpty()) {
            return;
        }

        CollectionReference imagenesCol = docRef.collection("imagenes");

        for (Imagen imagen : imagenes) {
            Map<String, Object> imagenData = new HashMap<>();
            imagenData.put("nombre", imagen.getNombre());
            imagenData.put("base64Data", imagen.getBase64Data());
            imagenData.put("orden", imagen.getOrden());
            imagenData.put("contentType", imagen.getContentType());
            imagenData.put("tamanioBytes", imagen.getTamanioBytes());

            ApiFuture<DocumentReference> result = imagenesCol.add(imagenData);
            result.get();
        }

        log.info("Guardadas {} imágenes en subcollection", imagenes.size());
    }

    private List<Imagen> cargarImagenes(DocumentReference docRef) throws ExecutionException, InterruptedException {
        CollectionReference imagenesCol = docRef.collection("imagenes");
        ApiFuture<QuerySnapshot> future = imagenesCol.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        return documents.stream()
            .map(doc -> Imagen.builder()
                .id(doc.getId())
                .nombre(doc.getString("nombre"))
                .base64Data(doc.getString("base64Data"))
                .orden(Objects.requireNonNull(doc.getLong("orden")).intValue())
                .contentType(doc.getString("contentType"))
                .tamanioBytes(doc.getLong("tamanioBytes"))
                .build())
            .sorted(Comparator.comparingInt(Imagen::getOrden))
            .collect(Collectors.toList());
    }

    private void eliminarImagenes(DocumentReference docRef) throws ExecutionException, InterruptedException {
        CollectionReference imagenesCol = docRef.collection("imagenes");
        ApiFuture<QuerySnapshot> future = imagenesCol.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        for (DocumentSnapshot doc : documents) {
            doc.getReference().delete().get();
        }
    }

    // ========== CONVERSIÓN DE FECHAS ==========

    private Date convertirLocalDateTimeADate(LocalDateTime ldt) {
        if (ldt == null) return null;
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    private LocalDateTime convertirDateALocalDateTime(Date date) {
        if (date == null) return null;
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
}
