-- Insertar documentos de prueba para los empleados existentes

-- Certificado de Trabajo para el Empleado con ID 1
INSERT INTO document (file_name, file_path, document_type, upload_date, employee_id)
VALUES ('Certificado_Laboral_Empleado1.pdf', 'document-storage/certificado_laboral_empleado1.pdf', 'CERTIFICATE', CURRENT_TIMESTAMP, 1);

-- Certificado de Capacitación para el Empleado con ID 2
INSERT INTO document (file_name, file_path, document_type, upload_date, employee_id)
VALUES ('Certificado_Capacitacion_Empleado2.pdf', 'document-storage/certificado_capacitacion_empleado2.pdf', 'CERTIFICATE', CURRENT_TIMESTAMP, 2);
