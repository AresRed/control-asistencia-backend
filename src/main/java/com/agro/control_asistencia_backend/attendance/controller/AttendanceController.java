package com.agro.control_asistencia_backend.attendance.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.agro.control_asistencia_backend.attendance.model.dto.AttendanceCheckRequestDTO;
import com.agro.control_asistencia_backend.attendance.model.dto.AttendanceRequestDTO;
import com.agro.control_asistencia_backend.attendance.model.dto.AttendanceResponseDTO;
import com.agro.control_asistencia_backend.attendance.model.entity.AttendanceRecord;
import com.agro.control_asistencia_backend.attendance.service.AttendanceAdminService;
import com.agro.control_asistencia_backend.attendance.service.AttendanceService;
import com.agro.control_asistencia_backend.document.model.dto.EmployeeStatusDTO;
import com.agro.control_asistencia_backend.employee.exception.FaceRecognitionException;
import com.agro.control_asistencia_backend.employee.repository.FaceRecognitionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final AttendanceAdminService adminService;
    private final FaceRecognitionService faceRecognitionService;

    @Autowired
    public AttendanceController(AttendanceService attendanceService, AttendanceAdminService adminService,
            FaceRecognitionService faceRecognitionService) {
        this.attendanceService = attendanceService;
        this.adminService = adminService;
        this.faceRecognitionService = faceRecognitionService;
    }

    @PostMapping("/register")
    public ResponseEntity<AttendanceResponseDTO> registerAttendance(
            @Valid @RequestBody AttendanceRequestDTO requestDTO) {
        AttendanceResponseDTO record = attendanceService.processAttendanceRecord(requestDTO);
        return new ResponseEntity<>(record, HttpStatus.CREATED);

    }

    @GetMapping("/status/daily")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RRHH')")
    public ResponseEntity<List<EmployeeStatusDTO>> getDailyStatus(@RequestParam LocalDate date) {
        List<EmployeeStatusDTO> statusList = adminService.getDailyAttendanceStatus(date);
        return ResponseEntity.ok(statusList);
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AttendanceRecord>> getUserAttendance(Authentication authentication) {
        // 💡 El nombre de usuario (código de empleado) se obtiene del token JWT
        String employeeCode = authentication.getName();
        List<AttendanceRecord> userAttendance = attendanceService.getAttendanceByEmployeeCode(employeeCode);
        return ResponseEntity.ok(userAttendance);
    }

    @PostMapping(value = "/check-face", consumes = {"multipart/form-data"})
    public ResponseEntity<?> registerFaceCheck(
            // La foto del rostro en vivo
            @RequestPart("liveImage") MultipartFile liveImage,
            // Los metadatos de la solicitud (device, location)
            @RequestPart("metadata") AttendanceCheckRequestDTO metadata) {

        if (liveImage.isEmpty()) {
            return new ResponseEntity<>("Se requiere la imagen para la verificación facial.", HttpStatus.BAD_REQUEST);
        }

        Long identifiedEmployeeId;
        
        // 1. Llamar al servicio de Azure para Identificación
        try {
            // Envía la foto a Azure; Azure devuelve el PersonId, 
            // el servicio mapea PersonId -> EmployeeId local.
            identifiedEmployeeId = faceRecognitionService.identifyEmployee(liveImage);

        } catch (FaceRecognitionException e) {
            // 401: Fallo de identificación (Rostro no detectado o no reconocido)
            return new ResponseEntity<>("Fallo de Identificación Facial: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            // Manejo de otros errores (IO, conexión, etc.)
            return new ResponseEntity<>("Error interno durante la verificación: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // 2. Registrar la Asistencia con el ID verificado
        AttendanceRecord record = attendanceService.processAttendanceRecord(
            identifiedEmployeeId, 
            metadata.getDeviceId(), 
            metadata.getLocation()
        );

        // 3. Respuesta de éxito
        String status = record.getRecordType().equals("IN") ? "Entrada" : "Salida";
        return ResponseEntity.ok().body("Marcaje de " + status + " exitoso para el empleado ID: " + identifiedEmployeeId);
    }
}
