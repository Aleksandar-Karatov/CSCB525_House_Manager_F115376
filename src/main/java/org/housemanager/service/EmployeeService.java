package org.housemanager.service;

import org.housemanager.dao.EmployeeDAO;
import org.housemanager.dao.EmployeeDAOImpl;
import org.housemanager.dto.EmployeeDTO;
import org.housemanager.models.Employee;

import java.util.List;
import java.util.stream.Collectors;

public class EmployeeService {
    private final EmployeeDAO employeeDAO = new EmployeeDAOImpl();

    public List<EmployeeDTO> findAll() {
        return employeeDAO.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<EmployeeDTO> findByCompanyId(int companyId) {
        return employeeDAO.findByCompanyId(companyId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(EmployeeDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name cannot be empty.");
        }
        Employee employee = toEntity(dto);
        employeeDAO.save(employee);
    }
    
    public EmployeeDTO findById(int id) {
        Employee employee = employeeDAO.findById(id);
        return employee != null ? toDTO(employee) : null;
    }

    public void update(EmployeeDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name cannot be empty.");
        }
        Employee employee = toEntity(dto);
        employeeDAO.update(employee);
    }

    public void delete(int id) {
        employeeDAO.delete(id);
    }

    private EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setCompanyId(employee.getCompanyId());
        return dto;
    }

    private Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee(dto.getName(), dto.getCompanyId());
        if (dto.getId() != 0) {
            employee.setId(dto.getId());
        }
        return employee;
    }
}
