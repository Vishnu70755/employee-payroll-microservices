package com.vishnu.payrollservice.service;

import com.vishnu.payrollservice.dto.EmployeeDTO;
import com.vishnu.payrollservice.model.Payslip;
import com.vishnu.payrollservice.repository.PayslipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PayrollService {

    private final PayslipRepository payslipRepository;
    private final RestTemplate restTemplate;

    // Base URL of employee-service. In a real deployment this would come from
    // a service registry (Eureka) or an env var — kept simple here as a property.
    @Value("${employee.service.url:http://localhost:8081}")
    private String employeeServiceUrl;

    @Autowired
    public PayrollService(PayslipRepository payslipRepository, RestTemplate restTemplate) {
        this.payslipRepository = payslipRepository;
        this.restTemplate = restTemplate;
    }

    public Payslip generatePayslip(Long employeeId) {
        // 1. Call employee-service to get this employee's data (the "microservice" part)
        EmployeeDTO employee = fetchEmployee(employeeId);

        // 2. Apply payroll business rules on top of the fetched base salary
        double basic = employee.getBaseSalary();
        double hra = basic * 0.40;          // 40% HRA
        double deductions = basic * 0.10;   // 10% flat deduction (PF/tax placeholder)
        double netPay = basic + hra - deductions;

        String currentMonth = YearMonth.now().toString();

        Payslip payslip = new Payslip(
                employee.getId(),
                employee.getName(),
                currentMonth,
                basic,
                hra,
                deductions,
                netPay,
                LocalDate.now()
        );

        return payslipRepository.save(payslip);
    }

    private EmployeeDTO fetchEmployee(Long employeeId) {
        String url = employeeServiceUrl + "/api/employees/" + employeeId;
        try {
            EmployeeDTO employee = restTemplate.getForObject(url, EmployeeDTO.class);
            if (employee == null) {
                throw new EmployeeServiceUnavailableException("Employee-service returned an empty response");
            }
            return employee;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new EmployeeNotFoundException("No employee found with id: " + employeeId);
        } catch (Exception ex) {
            throw new EmployeeServiceUnavailableException("Could not reach employee-service: " + ex.getMessage());
        }
    }

    public List<Payslip> getPayslipHistory(Long employeeId) {
        return payslipRepository.findByEmployeeId(employeeId);
    }

    public Payslip getLatestPayslip(Long employeeId) {
        List<Payslip> history = getPayslipHistory(employeeId);
        if (history.isEmpty()) {
            throw new PayslipNotFoundException("No payslips found for employee id: " + employeeId);
        }
        return history.get(history.size() - 1);
    }

    public static class EmployeeNotFoundException extends RuntimeException {
        public EmployeeNotFoundException(String message) { super(message); }
    }

    public static class EmployeeServiceUnavailableException extends RuntimeException {
        public EmployeeServiceUnavailableException(String message) { super(message); }
    }

    public static class PayslipNotFoundException extends RuntimeException {
        public PayslipNotFoundException(String message) { super(message); }
    }
}
