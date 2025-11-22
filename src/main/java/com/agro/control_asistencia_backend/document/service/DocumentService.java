package com.agro.control_asistencia_backend.document.service;

import com.agro.control_asistencia_backend.document.model.dto.DocumentDTO;
import com.agro.control_asistencia_backend.document.model.entity.Document;
import com.agro.control_asistencia_backend.document.repository.DocumentRepository;
import com.agro.control_asistencia_backend.employee.model.entity.Employee;
import com.agro.control_asistencia_backend.employee.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final Path fileStorageLocation;

    @Autowired
    public DocumentService(DocumentRepository documentRepository, EmployeeRepository employeeRepository) {
        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.fileStorageLocation = Paths.get("document-storage").toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public DocumentDTO storeDocument(MultipartFile file, Long employeeId, String documentType) throws IOException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path targetLocation = this.fileStorageLocation.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation);

        Document document = new Document();
        document.setFileName(file.getOriginalFilename());
        document.setFilePath(targetLocation.toString());
        document.setDocumentType(documentType);
        document.setUploadDate(LocalDate.now());
        document.setEmployee(employee);

        document = documentRepository.save(document);

        return mapToDTO(document);
    }

    public List<DocumentDTO> getDocumentsByEmployeeId(Long employeeId) {
        return documentRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DocumentDTO> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private DocumentDTO mapToDTO(Document document) {
        Employee employee = document.getEmployee();
        String employeeName = (employee != null) ? employee.getFirstName() + " " + employee.getLastName() : "N/A";
        String employeeCode = (employee != null) ? employee.getEmployeeCode() : "N/A";

        return DocumentDTO.builder()
                .id(document.getId())
                .fileName(document.getFileName())
                .documentType(document.getDocumentType())
                .uploadDate(document.getUploadDate())
                .downloadUrl("/api/documents/" + document.getId() + "/download")
                .employeeName(employeeName)
                .employeeCode(employeeCode)
                .uploadedBy("Admin") // Asumiendo que el admin sube los documentos
                .build();
    }

    public String generatePayslipPdf(com.agro.control_asistencia_backend.document.model.entity.Payslip payslip) throws IOException {
        String fileName = "payslip_" + payslip.getEmployee().getId() + "_" + payslip.getPayPeriodEnd() + ".pdf";
        Path targetLocation = this.fileStorageLocation.resolve(fileName);

        com.itextpdf.kernel.pdf.PdfWriter writer = new com.itextpdf.kernel.pdf.PdfWriter(targetLocation.toString());
        com.itextpdf.kernel.pdf.PdfDocument pdf = new com.itextpdf.kernel.pdf.PdfDocument(writer);
        com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdf);

        document.add(new com.itextpdf.layout.element.Paragraph("Boleta de Pago"));
        document.add(new com.itextpdf.layout.element.Paragraph("Empleado: " + payslip.getEmployee().getFirstName() + " " + payslip.getEmployee().getLastName()));
        document.add(new com.itextpdf.layout.element.Paragraph("Periodo: " + payslip.getPayPeriodStart() + " - " + payslip.getPayPeriodEnd()));
        document.add(new com.itextpdf.layout.element.Paragraph("Salario Neto: " + payslip.getNetSalary()));

        document.close();

        return targetLocation.toString();
    }

    public Optional<DocumentFile> getDocumentFile(Long documentId) throws IOException {
        Optional<Document> documentOptional = documentRepository.findById(documentId);
        if (documentOptional.isEmpty()) {
            return Optional.empty();
        }

        Document document = documentOptional.get();
        Path path = Paths.get(document.getFilePath());
        byte[] content = Files.readAllBytes(path);
        return Optional.of(new DocumentFile(document.getFileName(), content));
    }
}
