package com.consultation.medecin.service;

import com.consultation.medecin.config.AppConfig;
import com.consultation.medecin.model.Patient;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Started by Tomcat (see web.xml): periodically fetches the patients through the API
 * and writes one QR code per patient to {root}/{id}/qrcode/{id}-qrcode.jpg.
 */
public class PatientQrScheduler implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(PatientQrScheduler.class.getName());

    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private ScheduledExecutorService executor;
    private String cdnPatientRoot;
    private String apiUrl;
    private String qrContentUrl;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        cdnPatientRoot = AppConfig.get("app.cdn.patient-root", "APP_CDN_PATIENT_ROOT", "/usr/local/cdn/patient");
        apiUrl = AppConfig.get("app.patient.api-url", "http://localhost:8080/medecin/api/patients");
        qrContentUrl = AppConfig.get("app.patient.qr-content-url", apiUrl + "/detail?id=");
        long initialDelay = AppConfig.getLong("app.qr-scheduler.initial-delay-ms", 10_000);
        long fixedDelay = AppConfig.getLong("app.qr-scheduler.fixed-delay-ms", 300_000);

        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "patient-qr-scheduler");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleWithFixedDelay(this::generatePatientQrcodes, initialDelay, fixedDelay, TimeUnit.MILLISECONDS);
        LOGGER.info("Patient QR scheduler started: every " + fixedDelay + " ms, output " + cdnPatientRoot);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    public void generatePatientQrcodes() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(30)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                LOGGER.warning("The patient API answered HTTP " + response.statusCode());
                return;
            }
            Patient[] patients = objectMapper.readValue(response.body(), Patient[].class);
            if (patients == null) {
                LOGGER.warning("The patient API returned no data");
                return;
            }

            QRCodeWriter writer = new QRCodeWriter();
            for (Patient patient : patients) {
                generateQrCode(writer, patient);
            }
            LOGGER.info("Generated QR codes for " + patients.length + " patients");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unable to retrieve or generate patient QR codes", e);
        }
    }

    private void generateQrCode(QRCodeWriter writer, Patient patient) throws Exception {
        if (patient.getId() == null) {
            return;
        }
        Path directory = Paths.get(cdnPatientRoot, String.valueOf(patient.getId()), "qrcode");
        Files.createDirectories(directory);

        Path output = directory.resolve(patient.getId() + "-qrcode.jpg");
        BitMatrix matrix = writer.encode(qrContentUrl + patient.getId(), BarcodeFormat.QR_CODE, 512, 512);
        MatrixToImageWriter.writeToPath(matrix, "JPEG", output);
    }
}
