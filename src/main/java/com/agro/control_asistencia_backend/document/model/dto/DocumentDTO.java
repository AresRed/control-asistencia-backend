package com.agro.control_asistencia_backend.document.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentDTO {
    private Long id;
    private String fileName;
    private String documentType;
    private LocalDate uploadDate;
    private String downloadUrl;
    private String employeeName;
    private String employeeCode;
    private String uploadedBy; // Opcional, dependiendo de la lógica de negocio
}
