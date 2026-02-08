package org.housemanager.dao;

import org.housemanager.models.Building;
import java.util.List;

public interface BuildingDAO {
    void save(Building building);
    Building findById(int id);
    List<Building> findAll();
    List<Building> findByCompanyId(int companyId);
    long countByEmployeeId(int employeeId);
    void update(Building building);
    void delete(int id);
}
