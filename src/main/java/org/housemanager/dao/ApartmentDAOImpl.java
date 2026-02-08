package org.housemanager.dao;

import org.housemanager.models.Apartment;
import org.housemanager.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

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
        try {
            TypedQuery<Apartment> query = em.createQuery(
                "SELECT a FROM Apartment a " +
                "JOIN FETCH a.building b " +
                "LEFT JOIN FETCH b.apartments " +
                "LEFT JOIN FETCH b.employee e " +
                "LEFT JOIN FETCH e.company " +
                "WHERE a.id = :id", 
                Apartment.class);
            query.setParameter("id", id);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Apartment> findAll() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        return em.createQuery("SELECT a FROM Apartment a", Apartment.class).getResultList();
    }

    @Override
    public List<Apartment> findByBuildingId(int buildingId) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        TypedQuery<Apartment> query = em.createQuery(
            "SELECT a FROM Apartment a JOIN FETCH a.building WHERE a.building.id = :buildingId", 
            Apartment.class);
        query.setParameter("buildingId", buildingId);
        List<Apartment> apartments = query.getResultList();
        em.close();
        return apartments;
    }

    @Override
    public Optional<Apartment> findByBuildingIdAndNumber(int buildingId, String number) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            TypedQuery<Apartment> query = em.createQuery(
                "SELECT a FROM Apartment a WHERE a.building.id = :buildingId AND a.number = :number", 
                Apartment.class);
            query.setParameter("buildingId", buildingId);
            query.setParameter("number", number);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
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
