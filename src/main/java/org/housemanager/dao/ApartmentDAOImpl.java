package org.housemanager.dao;

import org.housemanager.models.Apartment;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class ApartmentDAOImpl implements ApartmentDAO {

    @Override
    public void save(Apartment apartment) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(apartment);
        tx.commit();
        em.close();
    }

    @Override
    public Apartment findById(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        Apartment apartment = em.find(Apartment.class, id);
        em.close();
        return apartment;
    }

    @Override
    public List<Apartment> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        List<Apartment> apartments = em.createQuery("SELECT a FROM Apartment a", Apartment.class).getResultList();
        em.close();
        return apartments;
    }

    @Override
    public List<Apartment> findByBuildingId(int buildingId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Apartment> query = em.createQuery("SELECT a FROM Apartment a WHERE a.buildingId = :buildingId", Apartment.class);
        query.setParameter("buildingId", buildingId);
        List<Apartment> apartments = query.getResultList();
        em.close();
        return apartments;
    }

    @Override
    public void update(Apartment apartment) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.merge(apartment);
        tx.commit();
        em.close();
    }

    @Override
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        Apartment apartment = em.find(Apartment.class, id);
        if (apartment != null) {
            em.remove(apartment);
        }
        tx.commit();
        em.close();
    }
}
