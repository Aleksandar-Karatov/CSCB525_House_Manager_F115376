package org.housemanager.service;

import org.housemanager.dao.ApartmentDAO;
import org.housemanager.dao.ApartmentDAOImpl;
import org.housemanager.dto.ApartmentDTO;
import org.housemanager.models.Apartment;

import java.util.List;
import java.util.stream.Collectors;

public class ApartmentService {
    private final ApartmentDAO apartmentDAO = new ApartmentDAOImpl();

    public List<ApartmentDTO> findByBuildingId(int buildingId) {
        return apartmentDAO.findByBuildingId(buildingId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void save(ApartmentDTO dto) {
        Apartment apartment = toEntity(dto);
        apartmentDAO.save(apartment);
    }
    
    public ApartmentDTO findById(int id) {
        Apartment apartment = apartmentDAO.findById(id);
        return apartment != null ? toDTO(apartment) : null;
    }

    public void update(ApartmentDTO dto) {
        Apartment apartment = toEntity(dto);
        apartmentDAO.update(apartment);
    }

    public void delete(int id) {
        apartmentDAO.delete(id);
    }

    private ApartmentDTO toDTO(Apartment apartment) {
        ApartmentDTO dto = new ApartmentDTO();
        dto.setId(apartment.getId());
        dto.setBuildingId(apartment.getBuildingId());
        dto.setNumber(apartment.getNumber());
        dto.setArea(apartment.getArea());
        dto.setFloor(apartment.getFloor());
        dto.setOwnerName(apartment.getOwnerName());
        dto.setHasPet(apartment.isHasPet());
        return dto;
    }

    private Apartment toEntity(ApartmentDTO dto) {
        Apartment apartment = new Apartment();
        apartment.setId(dto.getId());
        apartment.setBuildingId(dto.getBuildingId());
        apartment.setNumber(dto.getNumber());
        apartment.setArea(dto.getArea());
        apartment.setFloor(dto.getFloor());
        apartment.setOwnerName(dto.getOwnerName());
        apartment.setHasPet(dto.isHasPet());
        return apartment;
    }
}
