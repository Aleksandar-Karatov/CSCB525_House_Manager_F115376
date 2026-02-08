package org.housemanager.dao;

import org.housemanager.models.Apartment;
import java.util.List;
import java.util.Optional;

public interface ApartmentDAO {
    void save(Apartment apartment);
    Apartment findById(int id);
    List<Apartment> findAll();
    List<Apartment> findByBuildingId(int buildingId);
    Optional<Apartment> findByBuildingIdAndNumber(int buildingId, String number);
    void update(Apartment apartment);
    void delete(int id);
}
