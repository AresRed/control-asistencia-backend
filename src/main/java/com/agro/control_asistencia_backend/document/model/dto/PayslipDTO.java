package com.agro.control_asistencia_backend.document.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayslipDTO {
    private Long id;
    private String employeeName;
    private String employeeDni;
    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;
    private Long totalRegularMinutes;
    private Long totalOvertimeMinutes;
    private BigDecimal regularPay;
    private BigDecimal overtimePay;
    private BigDecimal netSalary;
    private String documentPath;
}
