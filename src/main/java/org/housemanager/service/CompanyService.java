package org.housemanager.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.housemanager.dao.CompanyDAO;
import org.housemanager.dao.CompanyDAOImpl;
import org.housemanager.dao.PaymentDAO;
import org.housemanager.dao.PaymentDAOImpl;
import org.housemanager.dto.CompanyDTO;
import org.housemanager.dto.MonthlyRevenueDTO;
import org.housemanager.models.Company;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CompanyService {
    private final CompanyDAO companyDAO = new CompanyDAOImpl();
    private final PaymentDAO paymentDAO = new PaymentDAOImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<CompanyDTO> findAll() {
        return companyDAO.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(CompanyDTO dto) {
        Company company = new Company(dto.getName());
        companyDAO.save(company);
    }
    
    public CompanyDTO findById(int id) {
        Company company = companyDAO.findById(id);
        return company != null ? toDTO(company) : null;
    }

    public void update(CompanyDTO dto) {
        Company company = companyDAO.findById(dto.getId());
        if (company != null) {
            company.setName(dto.getName());
            companyDAO.update(company);
        }
    }

    public void delete(int id) {
        companyDAO.delete(id);
    }

    public String getCompanyRevenueAsJson(int companyId, int months) {
        List<Map<String, Object>> rawData;
        if (companyId == 0) {
            rawData = paymentDAO.getMonthlyRevenueForAllCompanies(months);
        } else {
            rawData = paymentDAO.getMonthlyRevenueForCompany(companyId, months);
        }
        
        List<MonthlyRevenueDTO> revenueData = rawData.stream()
            .map(row -> new MonthlyRevenueDTO((String) row.get("month"), (Double) row.get("total")))
            .collect(Collectors.toList());

        List<MonthlyRevenueDTO> completeData = new ArrayList<>();
        YearMonth startMonth = YearMonth.now().minusMonths(months - 1);
        for (int i = 0; i < months; i++) {
            YearMonth currentMonth = startMonth.plusMonths(i);
            String monthStr = currentMonth.toString();
            double total = revenueData.stream()
                .filter(r -> r.getMonth().equals(monthStr))
                .mapToDouble(MonthlyRevenueDTO::getTotal)
                .findFirst()
                .orElse(0.0);
            completeData.add(new MonthlyRevenueDTO(monthStr, total));
        }

        try {
            return objectMapper.writeValueAsString(completeData);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private CompanyDTO toDTO(Company company) {
        CompanyDTO dto = new CompanyDTO();
        dto.setId(company.getId());
        dto.setName(company.getName());

        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        dto.setMonthlyRevenue(paymentDAO.sumByCompanyForPeriod(company.getId(), startOfMonth, today));

        return dto;
    }
}
