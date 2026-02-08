package org.housemanager.dao;

import org.housemanager.models.Payment;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PaymentDAO {
    void save(Payment payment);
    List<Payment> findAll();
    double sumByEmployeeForPeriod(int employeeId, LocalDate startDate, LocalDate endDate);
    double sumByCompanyForPeriod(int companyId, LocalDate startDate, LocalDate endDate);
    List<Map<String, Object>> getMonthlyRevenueForCompany(int companyId, int months);
    List<Map<String, Object>> getMonthlyRevenueForAllCompanies(int months);
}
