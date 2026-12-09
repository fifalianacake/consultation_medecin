package com.consultation.medecin.service;

import com.consultation.medecin.config.AppConfig;
import com.consultation.medecin.model.Patient;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Standalone program, run while the app is up (see generate-qr.sh): fetches the patients
 * through the API, scans the CDN folder, and writes a QR code only for the patients that do
 * not have one yet: {root}/{id}/qrcode/{id}-qrcode.jpg.
 */
public class PatientQrGenerator {
    private static final Logger LOGGER = Logger.getLogger(PatientQrGenerator.class.getName());

    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private final String cdnPatientRoot;
    private final String apiUrl;
    private final String qrContentUrl;

    public PatientQrGenerator() {
        cdnPatientRoot = AppConfig.get("app.cdn.patient-root", "APP_CDN_PATIENT_ROOT", "/usr/local/cdn/patient");
        apiUrl = AppConfig.get("app.patient.api-url", "http://localhost:8080/medecin/api/patients");
        qrContentUrl = AppConfig.get("app.patient.qr-content-url", apiUrl + "/detail?id=");
    }

    public static void main(String[] args) {
        PatientQrGenerator generator = new PatientQrGenerator();
        LOGGER.info("Scanning " + generator.cdnPatientRoot + " against " + generator.apiUrl);
        System.exit(generator.generatePatientQrcodes() ? 0 : 1);
    }

    /** @return false if the API could not be read or a QR code could not be written */
    public boolean generatePatientQrcodes() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(30)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                LOGGER.warning("The patient API answered HTTP " + response.statusCode());
                return false;
            }
            Patient[] patients = objectMapper.readValue(response.body(), Patient[].class);
            if (patients == null) {
                LOGGER.warning("The patient API returned no data");
                return false;
            }

            Set<Integer> withQr = scanExistingQrcodes();
            QRCodeWriter writer = new QRCodeWriter();
            List<Integer> created = new ArrayList<>();
            for (Patient patient : patients) {
                if (patient.getId() != null && !withQr.contains(patient.getId())) {
                    generateQrCode(writer, patient);
                    created.add(patient.getId());
                }
            }
            LOGGER.info(patients.length + " patients, " + withQr.size() + " QR codes already present, "
                    + "created " + created.size() + (created.isEmpty() ? "" : " " + created));
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unable to retrieve or generate patient QR codes (is the app running?)", e);
            return false;
        }
    }

    /** Ids of the patients whose {root}/{id}/qrcode/{id}-qrcode.jpg already exists. */
    private Set<Integer> scanExistingQrcodes() throws IOException {
        Set<Integer> ids = new HashSet<>();
        Path root = Paths.get(cdnPatientRoot);
        if (!Files.isDirectory(root)) {
            return ids;
        }
        try (DirectoryStream<Path> folders = Files.newDirectoryStream(root, Files::isDirectory)) {
            for (Path folder : folders) {
                String name = folder.getFileName().toString();
                if (name.matches("\\d+") && Files.isRegularFile(qrPath(Integer.valueOf(name)))) {
                    ids.add(Integer.valueOf(name));
                }
            }
        }
        return ids;
    }

    /**
     * Writes the QR code of patient {@code id} if it does not exist yet (used by PatientQrWorker).
     * @return true if a file was created, false if it was already there
     */
    public boolean generateFor(int id) throws Exception {
        if (Files.isRegularFile(qrPath(id))) {
            return false;
        }
        Patient patient = new Patient();
        patient.setId(id);
        generateQrCode(new QRCodeWriter(), patient);
        return true;
    }

    private Path qrPath(Integer id) {
        return Paths.get(cdnPatientRoot, String.valueOf(id), "qrcode", id + "-qrcode.jpg");
    }

    private void generateQrCode(QRCodeWriter writer, Patient patient) throws Exception {
        Path output = qrPath(patient.getId());
        Files.createDirectories(output.getParent());
        BitMatrix matrix = writer.encode(qrContentUrl + patient.getId(), BarcodeFormat.QR_CODE, 512, 512);
        MatrixToImageWriter.writeToPath(matrix, "JPEG", output);
    }
}
