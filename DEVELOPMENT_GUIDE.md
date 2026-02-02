# 🔧 Guía de Desarrollo

## Para Desarrolladores que Extenderán el Sistema

Esta guía te ayudará a agregar nuevas funcionalidades al sistema siguiendo la arquitectura hexagonal implementada.

---

## 📐 Principios de Arquitectura

### 1. Arquitectura Hexagonal (Ports & Adapters)

**Regla de Oro:** Las dependencias siempre van desde afuera hacia adentro:

```
Infrastructure → Application → Domain
```

- **Domain**: NO depende de nadie (lógica de negocio pura)
- **Application**: Depende solo de Domain
- **Infrastructure**: Depende de Application y Domain

### 2. Separación de Responsabilidades

- **Domain**: Define QUÉ es (entidades, reglas de negocio)
- **Application**: Define CÓMO se usa (casos de uso, orquestación)
- **Infrastructure**: Define CON QUÉ se implementa (DB, HTTP, etc.)

---

## 🎯 Cómo Agregar una Nueva Funcionalidad

### Ejemplo: Agregar "Exportar Informe a PDF"

#### Paso 1: Definir en el Dominio (si es necesario)

**¿Necesita una nueva entidad?**
- Si es un concepto de negocio → Crear en `domain/model/`
- Si es un atributo de una entidad existente → Agregar a la entidad

**¿Necesita un Value Object?**
- Si es un concepto inmutable con validación → Crear en `domain/valueobject/`

```java
// domain/valueobject/FormatoExportacion.java
public enum FormatoExportacion {
    PDF, DOCX, HTML
}
```

#### Paso 2: Crear el Puerto (Interface) en Application

**Archivo:** `application/port/PdfExportService.java`

```java
package pe.gob.mincetur.informetecnico.application.port;

import pe.gob.mincetur.informetecnico.domain.model.Informe;

public interface PdfExportService {
    byte[] exportarAPdf(Informe informe);
    boolean soportaFormato(String formato);
}
```

#### Paso 3: Crear el Caso de Uso

**Archivo:** `application/usecase/ExportarInformePdfUseCase.java`

```java
package pe.gob.mincetur.informetecnico.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.gob.mincetur.informetecnico.application.port.PdfExportService;
import pe.gob.mincetur.informetecnico.application.port.ReunionRepository;
import pe.gob.mincetur.informetecnico.domain.model.Informe;
import pe.gob.mincetur.informetecnico.domain.valueobject.ReunionId;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportarInformePdfUseCase {

    private final ReunionRepository reunionRepository;
    private final PdfExportService pdfExportService;

    public byte[] ejecutar(String reunionId) {
        log.info("Exportando informe a PDF: {}", reunionId);

        var reunion = reunionRepository.buscarPorId(ReunionId.of(reunionId))
            .orElseThrow(() -> new RuntimeException("Reunión no encontrada"));

        if (reunion.getInforme() == null) {
            throw new RuntimeException("La reunión no tiene informe");
        }

        return pdfExportService.exportarAPdf(reunion.getInforme());
    }
}
```

#### Paso 4: Implementar el Adaptador

**Archivo:** `infrastructure/pdf/PdfExportAdapter.java`

```java
package pe.gob.mincetur.informetecnico.infrastructure.pdf;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.gob.mincetur.informetecnico.application.port.PdfExportService;
import pe.gob.mincetur.informetecnico.domain.model.Informe;

import java.io.ByteArrayOutputStream;

@Slf4j
@Service
public class PdfExportAdapter implements PdfExportService {

    @Override
    public byte[] exportarAPdf(Informe informe) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            // Agregar contenido
            document.add(new Paragraph("INFORME TÉCNICO"));
            document.add(new Paragraph(informe.getContenido()));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Error generando PDF: {}", e.getMessage());
            throw new RuntimeException("Error al generar PDF", e);
        }
    }

    @Override
    public boolean soportaFormato(String formato) {
        return "PDF".equalsIgnoreCase(formato);
    }
}
```

#### Paso 5: Agregar Dependencia en build.gradle.kts

```kotlin
dependencies {
    // ... existing dependencies ...
    
    // Para exportar PDF
    implementation("com.itextpdf:itextpdf:5.5.13.3")
}
```

#### Paso 6: Crear DTO (si es necesario)

**Archivo:** `application/dto/ExportarPdfRequest.java`

```java
package pe.gob.mincetur.informetecnico.application.dto;

import lombok.Data;

@Data
public class ExportarPdfRequest {
    private String formato; // "PDF", "DOCX", etc.
    private boolean incluirImagenes;
}
```

#### Paso 7: Exponer Endpoint REST

**Archivo:** `infrastructure/rest/ReunionController.java` (agregar método)

```java
/**
 * GET /reuniones/{id}/informe/exportar
 * Exporta el informe a PDF
 */
@GetMapping("/{id}/informe/exportar")
public ResponseEntity<byte[]> exportarInformePdf(@PathVariable String id) {
    log.info("GET /reuniones/{}/informe/exportar", id);

    try {
        byte[] pdfBytes = exportarInformePdfUseCase.ejecutar(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "informe-" + id + ".pdf");

        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);

    } catch (RuntimeException e) {
        log.error("Error exportando PDF: {}", e.getMessage());
        return ResponseEntity.notFound().build();
    }
}
```

#### Paso 8: Actualizar Documentación

Agregar en `API_DOCUMENTATION.md`:

```markdown
### 5. Exportar Informe a PDF

**GET** `/reuniones/{id}/informe/exportar`

Exporta el informe técnico a formato PDF.

#### Response (200 OK)
- Content-Type: application/pdf
- Body: Archivo PDF binario
```

---

## 🧪 Testing

### Test Unitario del Caso de Uso

```java
@Test
void deberiaExportarInformeAPdf() {
    // Given
    String reunionId = "test-id";
    Reunion reunion = crearReunionConInforme();
    when(reunionRepository.buscarPorId(any())).thenReturn(Optional.of(reunion));
    when(pdfExportService.exportarAPdf(any())).thenReturn(new byte[100]);

    // When
    byte[] resultado = useCase.ejecutar(reunionId);

    // Then
    assertNotNull(resultado);
    assertEquals(100, resultado.length);
}
```

### Test de Integración

```java
@SpringBootTest
@AutoConfigureMockMvc
class ExportarPdfIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deberiaExportarPdfDesdeAPI() throws Exception {
        mockMvc.perform(get("/api/reuniones/{id}/informe/exportar", "test-id"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"));
    }
}
```

---

## 📋 Checklist de Nueva Funcionalidad

Antes de hacer commit:

- [ ] **Domain**: Entidades/Value Objects creados (si aplica)
- [ ] **Application**: Puerto (interface) definido
- [ ] **Application**: Caso de uso implementado
- [ ] **Application**: DTOs creados (si aplica)
- [ ] **Infrastructure**: Adaptador implementado
- [ ] **Infrastructure**: Controller endpoint agregado
- [ ] **Configuration**: Dependencias agregadas en build.gradle.kts
- [ ] **Tests**: Tests unitarios escritos
- [ ] **Tests**: Tests de integración escritos
- [ ] **Documentación**: API_DOCUMENTATION.md actualizado
- [ ] **Validación**: Sin errores de compilación
- [ ] **Logs**: Logging apropiado agregado

---

## 🎨 Patrones de Diseño Usados

### 1. Dependency Injection

```java
@Service
@RequiredArgsConstructor  // Lombok genera constructor
public class MiUseCase {
    private final MiRepository repository;
    // Spring inyecta automáticamente
}
```

### 2. Builder Pattern

```java
Reunion reunion = Reunion.builder()
    .titulo("Mi Reunión")
    .fechaReunion(LocalDateTime.now())
    .build();
```

### 3. Factory Pattern

```java
public static Reunion crear(String titulo, LocalDateTime fecha) {
    Reunion reunion = new Reunion();
    reunion.setId(ReunionId.generate());
    // ... inicialización
    return reunion;
}
```

### 4. Repository Pattern

```java
public interface ReunionRepository {
    Reunion guardar(Reunion reunion);
    Optional<Reunion> buscarPorId(ReunionId id);
}
```

---

## 🔍 Convenciones de Código

### Naming

- **Clases**: PascalCase (`ReunionController`)
- **Métodos**: camelCase (`procesarReunion`)
- **Constantes**: UPPER_SNAKE_CASE (`MAX_FILE_SIZE`)
- **Packages**: lowercase (`informetecnico`)

### Estructura de Métodos

```java
public ReturnType metodoEjemplo(ParameterType param) {
    // 1. Validaciones
    if (param == null) {
        throw new IllegalArgumentException("...");
    }

    // 2. Logging
    log.info("Procesando...");

    try {
        // 3. Lógica principal
        var resultado = procesarDatos(param);

        // 4. Logging de éxito
        log.info("Procesado exitosamente");

        return resultado;

    } catch (Exception e) {
        // 5. Manejo de errores
        log.error("Error: {}", e.getMessage(), e);
        throw new RuntimeException("Error al procesar", e);
    }
}
```

### Logging

```java
// Niveles
log.debug("Detalle técnico: {}", variable);  // Solo en desarrollo
log.info("Operación normal: {}", id);        // Operaciones importantes
log.warn("Advertencia: {}", mensaje);        // Problemas no críticos
log.error("Error: {}", e.getMessage(), e);   // Errores
```

---

## 🚫 Anti-Patrones a Evitar

### ❌ NO: Lógica de negocio en Controllers

```java
// MAL
@PostMapping
public ResponseEntity<?> crear(@RequestBody Dto dto) {
    if (dto.getTitulo().isEmpty()) {  // ❌ Validación aquí
        // ... lógica de negocio en controller
    }
}
```

```java
// BIEN
@PostMapping
public ResponseEntity<?> crear(@Valid @RequestBody Dto dto) {
    var resultado = useCase.ejecutar(dto);  // ✅ Delegar al use case
    return ResponseEntity.ok(resultado);
}
```

### ❌ NO: Domain dependiendo de Infrastructure

```java
// MAL - en domain/model/Reunion.java
import com.google.cloud.firestore.Firestore;  // ❌

public class Reunion {
    private Firestore firestore;  // ❌ Domain no debe conocer Firestore
}
```

```java
// BIEN - en domain/model/Reunion.java
public class Reunion {
    private ReunionId id;
    private String titulo;
    // Solo conceptos de negocio, sin dependencias externas ✅
}
```

### ❌ NO: Usar Entidades de Dominio como DTOs

```java
// MAL
@PostMapping
public ResponseEntity<Reunion> crear() {  // ❌ Exponiendo entidad
    return ResponseEntity.ok(reunion);
}
```

```java
// BIEN
@PostMapping
public ResponseEntity<ReunionResponse> crear() {  // ✅ Usando DTO
    var dto = convertirADto(reunion);
    return ResponseEntity.ok(dto);
}
```

---

## 🔧 Herramientas de Desarrollo

### IDE Recomendado
- **IntelliJ IDEA** (Community o Ultimate)
- **VS Code** con extensiones Java

### Plugins Útiles
- Lombok
- Spring Boot Tools
- Git Integration

### Comandos Gradle Útiles

```powershell
# Compilar
.\gradlew.bat build

# Ejecutar
.\gradlew.bat bootRun

# Limpiar
.\gradlew.bat clean

# Tests
.\gradlew.bat test

# Ver dependencias
.\gradlew.bat dependencies

# Verificar versión
.\gradlew.bat --version
```

---

## 📚 Recursos de Aprendizaje

### Arquitectura Hexagonal
- https://alistair.cockburn.us/hexagonal-architecture/
- https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/

### Domain-Driven Design
- "Domain-Driven Design" - Eric Evans
- https://martinfowler.com/tags/domain%20driven%20design.html

### Spring Boot
- https://spring.io/guides
- https://docs.spring.io/spring-boot/docs/current/reference/html/

---

## 🤝 Flujo de Trabajo Git

### Crear Feature Branch

```bash
git checkout -b feature/exportar-pdf
```

### Commits

```bash
git add .
git commit -m "feat: agregar exportación a PDF

- Crear PdfExportService (puerto)
- Implementar PdfExportAdapter
- Agregar endpoint REST
- Actualizar documentación"
```

### Convenciones de Commit

- `feat:` Nueva funcionalidad
- `fix:` Corrección de bug
- `docs:` Cambios en documentación
- `refactor:` Refactorización de código
- `test:` Agregar o modificar tests
- `chore:` Tareas de mantenimiento

---

## ✅ Conclusión

Siguiendo esta guía, podrás agregar nuevas funcionalidades manteniendo la arquitectura limpia y escalable del proyecto.

**Recuerda:**
1. Domain es el centro, NO depende de nadie
2. Application orquesta, depende solo de Domain
3. Infrastructure implementa, depende de Application y Domain
4. Siempre usa Ports (interfaces) antes de Adapters
5. Tests son obligatorios
6. Documentación es parte del código

---

**¿Dudas?** Revisa el código existente como referencia. Cada capa tiene ejemplos completos.

*Happy Coding! 🚀*
