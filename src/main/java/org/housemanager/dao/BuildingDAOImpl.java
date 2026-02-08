package org.housemanager.dao;

import org.housemanager.models.Building;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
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
        try {
            TypedQuery<Building> query = em.createQuery(
                "SELECT b FROM Building b " +
                "LEFT JOIN FETCH b.apartments " +
                "LEFT JOIN FETCH b.employee " +
                "WHERE b.id = :id", 
                Building.class);
            query.setParameter("id", id);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Building> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        return em.createQuery("SELECT b FROM Building b", Building.class).getResultList();
    }

    @Override
    public List<Building> findByCompanyId(int companyId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Building> query = em.createQuery(
            "SELECT b FROM Building b LEFT JOIN FETCH b.employee WHERE b.employee.company.id = :companyId",
            Building.class);
        query.setParameter("companyId", companyId);
        List<Building> buildings = query.getResultList();
        em.close();
        return buildings;
    }

    @Override
    public long countByEmployeeId(int employeeId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(b) FROM Building b WHERE b.employee.id = :employeeId", 
            Long.class);
        query.setParameter("employeeId", employeeId);
        long count = query.getSingleResult();
        em.close();
        return count;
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
