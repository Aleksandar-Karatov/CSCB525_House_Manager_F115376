package org.housemanager.service;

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
        // Find the employee in the given company with the fewest buildings
        List<Employee> employees = employeeDAO.findByCompanyId(companyId);
        if (employees.isEmpty()) {
            throw new IllegalStateException("Cannot add building. No employees in company " + companyId);
        }

        Employee employeeWithFewestBuildings = employees.stream()
            .min(Comparator.comparingInt(e -> buildingDAO.findByCompanyId(e.getCompanyId()).size()))
            .orElseThrow();

        dto.setEmployeeId(employeeWithFewestBuildings.getId());

        Building building = toEntity(dto);
        buildingDAO.save(building);
    }
    
    public BuildingDTO findById(int id) {
        Building building = buildingDAO.findById(id);
        return building != null ? toDTO(building) : null;
    }

    public void update(BuildingDTO dto) {
        Building building = toEntity(dto);
        buildingDAO.update(building);
    }

    public void delete(int id) {
        buildingDAO.delete(id);
    }

    private BuildingDTO toDTO(Building building) {
        BuildingDTO dto = new BuildingDTO();
        dto.setId(building.getId());
        dto.setAddress(building.getAddress());
        dto.setFloors(building.getFloors());
        dto.setTotalApartments(building.getTotalApartments());
        dto.setArea(building.getArea());
        dto.setCommonArea(building.getCommonArea());
        dto.setEmployeeId(building.getEmployeeId());
        dto.setFeePerSqm(building.getFeePerSqm());
        dto.setFeePerElevatorUser(building.getFeePerElevatorUser());
        dto.setFeePerPet(building.getFeePerPet());
        return dto;
    }

    private Building toEntity(BuildingDTO dto) {
        Building building = new Building();
        building.setId(dto.getId());
        building.setAddress(dto.getAddress());
        building.setFloors(dto.getFloors());
        building.setTotalApartments(dto.getTotalApartments());
        building.setArea(dto.getArea());
        building.setCommonArea(dto.getCommonArea());
        building.setEmployeeId(dto.getEmployeeId());
        building.setFeePerSqm(dto.getFeePerSqm());
        building.setFeePerElevatorUser(dto.getFeePerElevatorUser());
        building.setFeePerPet(dto.getFeePerPet());
        return building;
    }
}
