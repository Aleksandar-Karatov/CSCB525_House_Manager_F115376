package org.housemanager.service;

import org.hibernate.exception.ConstraintViolationException;
import org.housemanager.dao.ApartmentDAO;
import org.housemanager.dao.ApartmentDAOImpl;
import org.housemanager.dao.BuildingDAO;
import org.housemanager.dao.BuildingDAOImpl;
import org.housemanager.dto.ApartmentDTO;
import org.housemanager.models.Apartment;
import org.housemanager.models.Building;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ApartmentService {
    private final ApartmentDAO apartmentDAO = new ApartmentDAOImpl();
    private final BuildingDAO buildingDAO = new BuildingDAOImpl();
    private final PaymentService paymentService = new PaymentService();

    public List<ApartmentDTO> findByBuildingId(int buildingId) {
        return apartmentDAO.findByBuildingId(buildingId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(ApartmentDTO dto) {
        Building building = buildingDAO.findById(dto.getBuildingId());
        if (building == null) {
            throw new IllegalArgumentException("Building not found.");
        }
        validateApartment(dto, building, 0);

        Apartment apartment = new Apartment();
        updateEntityFromDTO(apartment, dto);
        apartment.setBuilding(building);
        apartmentDAO.save(apartment);
    }
    
    public ApartmentDTO findById(int id) {
        Apartment apartment = apartmentDAO.findById(id);
        return apartment != null ? toDTO(apartment) : null;
    }

    public void update(ApartmentDTO dto) {
        Apartment apartment = apartmentDAO.findById(dto.getId());
        if (apartment != null) {
            validateApartment(dto, apartment.getBuilding(), apartment.getId());
            updateEntityFromDTO(apartment, dto);
            apartmentDAO.update(apartment);
        }
    }

    public void delete(int id) {
        try {
            apartmentDAO.delete(id);
        } catch (ConstraintViolationException e) {
            throw new IllegalStateException("Cannot delete apartment: It has associated payments.", e);
        }
    }

    private void validateApartment(ApartmentDTO dto, Building building, int currentApartmentId) {
        if (building.getApartments().size() >= building.getTotalApartments() && currentApartmentId == 0) {
            throw new IllegalStateException("Cannot add new apartment: Building is at maximum capacity.");
        }

        Optional<Apartment> existing = apartmentDAO.findByBuildingIdAndNumber(building.getId(), dto.getNumber());
        if (existing.isPresent() && existing.get().getId() != currentApartmentId) {
            throw new IllegalArgumentException("Apartment number '" + dto.getNumber() + "' already exists in this building.");
        }
    }

    private ApartmentDTO toDTO(Apartment apartment) {
        ApartmentDTO dto = new ApartmentDTO();
        dto.setId(apartment.getId());
        dto.setNumber(apartment.getNumber());
        dto.setArea(apartment.getArea());
        if (apartment.getBuilding() != null) {
            dto.setBuildingId(apartment.getBuilding().getId());
        }
        dto.setOwnerName(apartment.getOwnerName());
        dto.setNumberOfResidents(apartment.getNumberOfResidents());
        dto.setElevatorUsersCount(apartment.getElevatorUsersCount());
        dto.setHasPet(apartment.isHasPet());
        dto.setLastPaymentDate(apartment.getLastPaymentDate());
        dto.setCalculatedFee(paymentService.calculateFee(apartment));


        return dto;
    }

    private void updateEntityFromDTO(Apartment apartment, ApartmentDTO dto) {
        apartment.setNumber(dto.getNumber());
        apartment.setArea(dto.getArea());
        apartment.setOwnerName(dto.getOwnerName());
        apartment.setNumberOfResidents(dto.getNumberOfResidents());
        apartment.setElevatorUsersCount(dto.getElevatorUsersCount());
        apartment.setHasPet(dto.isHasPet());
    }
}
