package org.housemanager.dao;

import org.housemanager.models.Resident;
import java.util.List;

public interface ResidentDAO {
    void save(Resident resident);
    Resident findById(int id);
    List<Resident> findAll();
    List<Resident> findByApartmentId(int apartmentId);
    void update(Resident resident);
    void delete(int id);
}
