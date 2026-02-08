package org.housemanager.service;

import jakarta.persistence.PersistenceException;
import org.housemanager.dao.BuildingDAO;
import org.housemanager.dao.BuildingDAOImpl;
import org.housemanager.dao.EmployeeDAO;
import org.housemanager.dao.EmployeeDAOImpl;
import org.housemanager.dto.BuildingDTO;
import org.housemanager.models.Building;
import org.housemanager.models.Employee;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BuildingService {
    private final BuildingDAO buildingDAO = new BuildingDAOImpl();
    private final EmployeeDAO employeeDAO = new EmployeeDAOImpl();

    public List<BuildingDTO> findByCompanyId(int companyId) {
        return buildingDAO.findByCompanyId(companyId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(BuildingDTO dto, int companyId) {
        Employee employee;
        if (dto.getEmployeeId() != 0) {
            employee = employeeDAO.findById(dto.getEmployeeId());
        } else {
            List<Employee> employees = employeeDAO.findByCompanyId(companyId);
            if (employees.isEmpty()) {
                throw new IllegalStateException("Cannot add building. No employees in company " + companyId);
            }
            employee = employees.stream()
                .min(Comparator.comparingLong(e -> buildingDAO.countByEmployeeId(e.getId())))
                .orElseThrow();
        }

        Building building = new Building();
        updateEntityFromDTO(building, dto);
        building.setEmployee(employee);
        
        buildingDAO.save(building);
    }
    
    public BuildingDTO findById(int id) {
        Building building = buildingDAO.findById(id);
        return building != null ? toDTO(building) : null;
    }

    public void update(BuildingDTO dto) {
        Building building = buildingDAO.findById(dto.getId());
        if (building != null) {
            updateEntityFromDTO(building, dto);
            if (dto.getEmployeeId() != 0 && dto.getEmployeeId() != building.getEmployee().getId()) {
                Employee employee = employeeDAO.findById(dto.getEmployeeId());
                building.setEmployee(employee);
            }
            buildingDAO.update(building);
        }
    }

    public void delete(int id) {
        try {
            buildingDAO.delete(id);
        } catch (PersistenceException e) {
            throw new IllegalStateException("Cannot delete building: It still has apartments with recorded payments.", e);
        }
    }

    private BuildingDTO toDTO(Building building) {
        BuildingDTO dto = new BuildingDTO();
        dto.setId(building.getId());
        dto.setAddress(building.getAddress());
        dto.setFloors(building.getFloors());
        dto.setTotalApartments(building.getTotalApartments());
        dto.setBuiltUpArea(building.getBuiltUpArea());
        dto.setCommonPartsArea(building.getCommonPartsArea());
        if (building.getEmployee() != null) {
            dto.setEmployeeId(building.getEmployee().getId());
            dto.setEmployeeName(building.getEmployee().getName());
        }
        dto.setFeePerSqm(building.getFeePerSqm());
        dto.setFeePerResidentWithElevator(building.getFeePerResidentWithElevator());
        dto.setFeePerPet(building.getFeePerPet());
        return dto;
    }

    private void updateEntityFromDTO(Building building, BuildingDTO dto) {
        building.setAddress(dto.getAddress());
        building.setFloors(dto.getFloors());
        building.setTotalApartments(dto.getTotalApartments());
        building.setBuiltUpArea(dto.getBuiltUpArea());
        building.setCommonPartsArea(dto.getCommonPartsArea());
        building.setFeePerSqm(dto.getFeePerSqm());
        building.setFeePerResidentWithElevator(dto.getFeePerResidentWithElevator());
        building.setFeePerPet(dto.getFeePerPet());
    }
}
