package com.agro.control_asistencia_backend.employee.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.agro.control_asistencia_backend.employee.exception.FaceRecognitionException;
import com.agro.control_asistencia_backend.employee.model.entity.Employee;
import com.agro.control_asistencia_backend.employee.repository.EmployeeRepository;
import com.agro.control_asistencia_backend.employee.repository.FaceRecognitionService;

@RestController
@RequestMapping("/api/admin/employees")
public class EmployeeAdminController {

    private final EmployeeRepository employeeRepository;
    private final FaceRecognitionService faceRecognitionService;

    @Autowired
    public EmployeeAdminController(EmployeeRepository employeeRepository, 
                                   FaceRecognitionService faceRecognitionService) {
        this.employeeRepository = employeeRepository;
        this.faceRecognitionService = faceRecognitionService;
    }

    /**
     * POST /api/admin/employees/{employeeId}/enroll-face
     * Endpoint para registrar el rostro de un empleado.
     * La imagen debe enviarse como 'multipart/form-data'.
     */
    @PostMapping("/{employeeId}/enroll-face")
    public ResponseEntity<?> enrollEmployeeFace(
            @PathVariable Long employeeId,
            @RequestParam("faceImage") MultipartFile faceImage) {

        // 1. Validaciones
        if (faceImage.isEmpty()) {
            return new ResponseEntity<>("Se requiere una imagen del rostro para el enrolamiento.", HttpStatus.BAD_REQUEST);
        }

        // 2. Buscar al empleado localmente
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + employeeId));

        // 3. Llamar al servicio para indexar el rostro
        String faceId;
        try {
            faceId = faceRecognitionService.enrollNewEmployee(employee, faceImage);
        } catch (FaceRecognitionException e) {
            return new ResponseEntity<>("Error al registrar rostro: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            return new ResponseEntity<>("Error interno durante el enrolamiento: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // 4. Guardar el FaceId en el campo de identificación biométrica del empleado
        employee.setBiometricHash(faceId);
        employeeRepository.save(employee);

        return ResponseEntity.ok().body(
            "Rostro registrado exitosamente." 
            + " Empleado: " + employee.getFirstName() + " " + employee.getLastName() 
            + ". Face ID guardado: " + faceId
        );
    }
}
