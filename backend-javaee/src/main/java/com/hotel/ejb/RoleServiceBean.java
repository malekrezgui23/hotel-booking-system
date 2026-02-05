package com.hotel.ejb;

import com.hotel.entity.Role;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Stateless
public class RoleServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    public Role createRole(Role role) {
        em.persist(role);
        return role;
    }

    public Role updateRole(Long id, Role roleDetails) {
        Role role = em.find(Role.class, id);
        if (role != null) {
            role.setName(roleDetails.getName());
            role.setDescription(roleDetails.getDescription());
            return em.merge(role);
        }
        return null;
    }

    public void deleteRole(Long id) {
        Role role = em.find(Role.class, id);
        if (role != null) {
            em.remove(role);
        }
    }

    public Role findById(Long id) {
        return em.find(Role.class, id);
    }

    public Optional<Role> findByName(String name) {
        try {
            TypedQuery<Role> query = em.createNamedQuery("Role.findByName", Role.class);
            query.setParameter("name", name);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<Role> findAllRoles() {
        TypedQuery<Role> query = em.createNamedQuery("Role.findAll", Role.class);
        return query.getResultList();
    }
}
