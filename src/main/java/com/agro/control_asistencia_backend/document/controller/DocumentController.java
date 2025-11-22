package com.agro.control_asistencia_backend.document.controller;

import com.agro.control_asistencia_backend.document.model.dto.DocumentDTO;
import com.agro.control_asistencia_backend.document.model.dto.PayslipDTO;
import com.agro.control_asistencia_backend.document.service.DocumentFile;
import com.agro.control_asistencia_backend.document.service.DocumentService;
import com.agro.control_asistencia_backend.document.service.PayslipService;
import com.agro.control_asistencia_backend.segurity.service.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final PayslipService payslipService;

    @Autowired
    public DocumentController(DocumentService documentService, PayslipService payslipService) {
        this.documentService = documentService;
        this.payslipService = payslipService;
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDTO> uploadDocument(@RequestParam("file") MultipartFile file,
                                                      @RequestParam("employeeId") Long employeeId,
                                                      @RequestParam("documentType") String documentType) throws IOException {
        DocumentDTO document = documentService.storeDocument(file, employeeId, documentType);
        return ResponseEntity.ok(document);
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentDTO>> getEmployeeDocuments(@PathVariable Long employeeId) {
        List<DocumentDTO> documents = documentService.getDocumentsByEmployeeId(employeeId);
        return ResponseEntity.ok(documents);
    }

    @PostMapping("/upload/payslip")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DocumentDTO> uploadPayslip(@RequestParam("file") MultipartFile file,
                                                     @RequestParam("employeeId") Long employeeId) throws IOException {
        DocumentDTO document = documentService.storeDocument(file, employeeId, "PAYSLIP");
        return ResponseEntity.ok(document);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DocumentDTO>> getMyDocuments(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Long employeeId = userDetails.getId();
        List<DocumentDTO> documents = documentService.getDocumentsByEmployeeId(employeeId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<DocumentDTO> documents = documentService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/payslips/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PayslipDTO>> getAllPayslips() {
        List<PayslipDTO> payslips = payslipService.getAllPayslips();
        return ResponseEntity.ok(payslips);
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ByteArrayResource> downloadDocument(@PathVariable Long id) throws IOException {
        return documentService.getDocumentFile(id)
                .map(documentFile -> {
                    ByteArrayResource resource = new ByteArrayResource(documentFile.content());
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + documentFile.fileName() + "\"")
                            .contentType(MediaType.APPLICATION_PDF)
                            .contentLength(documentFile.content().length)
                            .body(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
