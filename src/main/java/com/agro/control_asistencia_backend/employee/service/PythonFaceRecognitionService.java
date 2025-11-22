package com.agro.control_asistencia_backend.employee.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.agro.control_asistencia_backend.employee.model.entity.Employee;
import com.agro.control_asistencia_backend.employee.repository.FaceRecognitionService;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PythonFaceRecognitionService implements FaceRecognitionService {

    private final String pythonScriptPath = "face-recognition-service/app.py";
    private final String pythonExecutable = "python"; // O la ruta completa si no está en el PATH

    @Override
    public String enrollNewEmployee(Employee employee, MultipartFile faceImage) {
        Path tempFile = null;
        try {
            tempFile = saveTemporalFile(faceImage);
            String employeeId = employee.getId().toString();

            ProcessBuilder pb = new ProcessBuilder(
                pythonExecutable, 
                pythonScriptPath, 
                "enroll", 
                "--image", tempFile.toAbsolutePath().toString(), 
                "--employeeId", employeeId
            );
            pb.redirectErrorStream(true);

            Process process = pb.start();
            
            // Leer la salida del proceso
            String output = new BufferedReader(new InputStreamReader(process.getInputStream()))
                .lines().collect(Collectors.joining("\n"));

            boolean finished = process.waitFor(1, TimeUnit.MINUTES);
            if (!finished) {
                process.destroy();
                throw new RuntimeException("El script de Python tardó demasiado en responder.");
            }

            if (process.exitValue() != 0) {
                throw new RuntimeException("Error al ejecutar el script de Python: " + output);
            }
            
            System.out.println("Python script output: " + output);
            return employeeId;

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al procesar la imagen: " + e.getMessage());
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException e) {
                    // Log error or handle it
                }
            }
        }
    }

    @Override
    public Long identifyEmployee(MultipartFile liveImage) {
        Path tempFile = null;
        try {
            tempFile = saveTemporalFile(liveImage);

            ProcessBuilder pb = new ProcessBuilder(
                pythonExecutable, 
                pythonScriptPath, 
                "recognize", 
                "--image", tempFile.toAbsolutePath().toString()
            );
            pb.redirectErrorStream(true);

            Process process = pb.start();

            String output = new BufferedReader(new InputStreamReader(process.getInputStream()))
                .lines().collect(Collectors.joining("\n")).trim();

            boolean finished = process.waitFor(1, TimeUnit.MINUTES);
            if (!finished) {
                process.destroy();
                throw new RuntimeException("El script de Python tardó demasiado en responder.");
            }

            if (process.exitValue() != 0) {
                System.err.println("Error del script de Python: " + output);
                return null; // O lanzar una excepción específica
            }

            if (output != null && !output.isEmpty()) {
                return Long.parseLong(output);
            } else {
                return null;
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error al procesar la imagen: " + e.getMessage());
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException e) {
                    // Log error or handle it
                }
            }
        }
    }

    private Path saveTemporalFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "temp";
        String extension = "";
        int i = originalFilename.lastIndexOf('.');
        if (i > 0) {
            extension = originalFilename.substring(i);
        }
        Path tempFile = Files.createTempFile(UUID.randomUUID().toString(), extension);
        Files.write(tempFile, file.getBytes());
        return tempFile;
    }
}
