package org.housemanager.dao;

import org.housemanager.models.Building;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class BuildingDAOImpl implements BuildingDAO {

    @Override
    public void save(Building building) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(building);
        tx.commit();
        em.close();
    }

    @Override
    public Building findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        Building building = em.find(Building.class, id);
        em.close();
        return building;
    }

    @Override
    public List<Building> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Building> buildings = em.createQuery("SELECT b FROM Building b", Building.class).getResultList();
        em.close();
        return buildings;
    }

    @Override
    public List<Building> findByCompanyId(int companyId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Building> query = em.createQuery(
            "SELECT b FROM Building b JOIN Employee e ON b.employeeId = e.id WHERE e.companyId = :companyId", 
            Building.class);
        query.setParameter("companyId", companyId);
        List<Building> buildings = query.getResultList();
        em.close();
        return buildings;
    }

    @Override
    public void update(Building building) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.merge(building);
        tx.commit();
        em.close();
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        Building building = em.find(Building.class, id);
        if (building != null) {
            em.remove(building);
        }
        tx.commit();
        em.close();
    }
}
