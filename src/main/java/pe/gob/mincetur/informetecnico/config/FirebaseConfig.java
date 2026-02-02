package pe.gob.mincetur.informetecnico.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Configuración de Firebase Firestore.
 * Inicializa Firebase desde el Service Account JSON.
 */
@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${firebase.service-account-path}")
    private String serviceAccountPath;

    @Value("${firebase.database-url}")
    private String databaseUrl;

    /**
     * Bean de Firestore inicializado con credenciales.
     * Se ejecuta al inicio de la aplicación.
     */
    @Bean
    public Firestore firestore() throws IOException {
        log.info("Inicializando Firebase Firestore...");

        try {
            // Verificar si ya existe una instancia de FirebaseApp
            if (FirebaseApp.getApps().isEmpty()) {
                GoogleCredentials credentials = obtenerCredenciales();

                FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setDatabaseUrl(databaseUrl)
                    .build();

                FirebaseApp.initializeApp(options);
                log.info("Firebase inicializado exitosamente");
            } else {
                log.info("Firebase ya estaba inicializado");
            }

            Firestore firestore = FirestoreClient.getFirestore();
            log.info("Firestore client obtenido exitosamente");

            return firestore;

        } catch (Exception e) {
            log.error("Error inicializando Firebase: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo inicializar Firebase: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene las credenciales de Firebase desde archivo o classpath.
     */
    private GoogleCredentials obtenerCredenciales() throws IOException {
        log.debug("Cargando credenciales desde: {}", serviceAccountPath);

        try {
            InputStream serviceAccount;

            // Intentar cargar desde classpath
            if (serviceAccountPath.startsWith("classpath:")) {
                String resourcePath = serviceAccountPath.substring("classpath:".length());
                serviceAccount = getClass().getClassLoader().getResourceAsStream(resourcePath);

                if (serviceAccount == null) {
                    throw new IOException("No se encontró el archivo en classpath: " + resourcePath);
                }
                log.info("Credenciales cargadas desde classpath");
            }
            // Intentar cargar desde sistema de archivos
            else {
                serviceAccount = new FileInputStream(serviceAccountPath);
                log.info("Credenciales cargadas desde archivo: {}", serviceAccountPath);
            }

            return GoogleCredentials.fromStream(serviceAccount);

        } catch (IOException e) {
            log.error("Error cargando credenciales de Firebase: {}", e.getMessage());
            throw e;
        }
    }
}
