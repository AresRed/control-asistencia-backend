package com.agro.control_asistencia_backend.employee.repository;

import org.springframework.web.multipart.MultipartFile;

import com.agro.control_asistencia_backend.employee.model.entity.Employee;

public interface FaceRecognitionService {

    String enrollNewEmployee(Employee employee, MultipartFile faceImage);

    Long identifyEmployee(MultipartFile liveImage);
}
