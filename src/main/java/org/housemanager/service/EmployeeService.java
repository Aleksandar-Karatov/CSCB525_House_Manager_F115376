package org.housemanager.service;

import org.housemanager.dao.*;
import org.housemanager.dto.EmployeeDTO;
import org.housemanager.models.Building;
import org.housemanager.models.Company;
import org.housemanager.models.Employee;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class EmployeeService {
    private final EmployeeDAO employeeDAO = new EmployeeDAOImpl();
    private final CompanyDAO companyDAO = new CompanyDAOImpl();
    private final BuildingDAO buildingDAO = new BuildingDAOImpl();
    private final PaymentDAO paymentDAO = new PaymentDAOImpl();

    public List<EmployeeDTO> findByCompanyId(int companyId) {
        return employeeDAO.findByCompanyId(companyId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(EmployeeDTO dto) {
        Company company = companyDAO.findById(dto.getCompanyId());
        if (company == null) {
            throw new IllegalArgumentException("Company not found");
        }
        Employee employee = new Employee(dto.getName(), company);
        employeeDAO.save(employee);
    }
    
    public EmployeeDTO findById(int id) {
        Employee employee = employeeDAO.findById(id);
        return employee != null ? toDTO(employee) : null;
    }

    public void update(EmployeeDTO dto) {
        Employee employee = employeeDAO.findById(dto.getId());
        if (employee != null) {
            employee.setName(dto.getName());
            employeeDAO.update(employee);
        }
    }

    public void delete(int id) {
        Employee employeeToDelete = employeeDAO.findById(id);
        if (employeeToDelete == null) return;

        List<Building> buildingsToReassign = employeeDAO.findById(id).getBuildings();
        if (!buildingsToReassign.isEmpty()) {
            List<Employee> otherEmployees = employeeDAO.findByCompanyId(employeeToDelete.getCompany().getId());
            otherEmployees.remove(employeeToDelete);

            if (!otherEmployees.isEmpty()) {
                Employee employeeWithFewestBuildings = otherEmployees.stream()
                    .min(Comparator.comparingLong(e -> buildingDAO.countByEmployeeId(e.getId())))
                    .orElse(otherEmployees.get(0));
                
                for (Building building : buildingsToReassign) {
                    building.setEmployee(employeeWithFewestBuildings);
                    buildingDAO.update(building);
                }
            }
        }
        employeeDAO.delete(id);
    }

    private EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        if (employee.getCompany() != null) {
            dto.setCompanyId(employee.getCompany().getId());
            dto.setCompanyName(employee.getCompany().getName());
        }
        dto.setBuildingCount(buildingDAO.countByEmployeeId(employee.getId()));
        
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        dto.setMonthlyRevenue(paymentDAO.sumByEmployeeForPeriod(employee.getId(), startOfMonth, today));

        return dto;
    }
}
