package com.vishnu.payrollservice.controller;

import com.vishnu.payrollservice.model.Payslip;
import com.vishnu.payrollservice.service.PayrollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    @Autowired
    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/generate/{employeeId}")
    public ResponseEntity<Payslip> generatePayslip(@PathVariable Long employeeId) {
        Payslip payslip = payrollService.generatePayslip(employeeId);
        return new ResponseEntity<>(payslip, HttpStatus.CREATED);
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<Payslip> getLatestPayslip(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getLatestPayslip(employeeId));
    }

    @GetMapping("/history/{employeeId}")
    public ResponseEntity<List<Payslip>> getPayslipHistory(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getPayslipHistory(employeeId));
    }

    @ExceptionHandler(PayrollService.EmployeeNotFoundException.class)
    public ResponseEntity<String> handleEmployeeNotFound(PayrollService.EmployeeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(PayrollService.EmployeeServiceUnavailableException.class)
    public ResponseEntity<String> handleServiceUnavailable(PayrollService.EmployeeServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ex.getMessage());
    }

    @ExceptionHandler(PayrollService.PayslipNotFoundException.class)
    public ResponseEntity<String> handlePayslipNotFound(PayrollService.PayslipNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
