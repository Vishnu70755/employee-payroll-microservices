package com.vishnu.payrollservice.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payslips")
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long employeeId;

    private String employeeName;

    @Column(name = "pay_month")
private String month; // e.g. "2026-07"

    private Double basic;

    private Double hra;

    private Double deductions;

    private Double netPay;

    private LocalDate generatedOn;

    public Payslip() {}

    public Payslip(Long employeeId, String employeeName, String month, Double basic,
                    Double hra, Double deductions, Double netPay, LocalDate generatedOn) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.month = month;
        this.basic = basic;
        this.hra = hra;
        this.deductions = deductions;
        this.netPay = netPay;
        this.generatedOn = generatedOn;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public Double getBasic() { return basic; }
    public void setBasic(Double basic) { this.basic = basic; }

    public Double getHra() { return hra; }
    public void setHra(Double hra) { this.hra = hra; }

    public Double getDeductions() { return deductions; }
    public void setDeductions(Double deductions) { this.deductions = deductions; }

    public Double getNetPay() { return netPay; }
    public void setNetPay(Double netPay) { this.netPay = netPay; }

    public LocalDate getGeneratedOn() { return generatedOn; }
    public void setGeneratedOn(LocalDate generatedOn) { this.generatedOn = generatedOn; }
}
