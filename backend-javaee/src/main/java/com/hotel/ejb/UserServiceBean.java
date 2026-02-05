package com.hotel.ejb;

import com.hotel.dto.RoleDTO;
import com.hotel.dto.UserResponse;
import com.hotel.entity.Role;
import com.hotel.entity.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Stateless
public class UserServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    public User createUser(User user) {
        // Hash password before saving
        String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(12));
        user.setPassword(hashedPassword);
        em.persist(user);
        return user;
    }

    public User updateUser(Long id, User userDetails) {
        User user = em.find(User.class, id);
        if (user != null) {
            user.setFirstName(userDetails.getFirstName());
            user.setLastName(userDetails.getLastName());
            user.setEmail(userDetails.getEmail());
            user.setPhoneNumber(userDetails.getPhoneNumber());
            
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                String hashedPassword = BCrypt.hashpw(userDetails.getPassword(), BCrypt.gensalt(12));
                user.setPassword(hashedPassword);
            }
            
            return em.merge(user);
        }
        return null;
    }

    public void deleteUser(Long id) {
        User user = em.find(User.class, id);
        if (user != null) {
            em.remove(user);
        }
    }

    public User findById(Long id) {
        return em.find(User.class, id);
    }
    
    public UserResponse findUserResponseById(Long id) {
        User user = em.find(User.class, id);
        if (user == null) {
            return null;
        }
        
        // Map to DTO within transaction
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setUsername(user.getUsername());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setIsActive(user.getIsActive());
        
        // Map roles to DTOs
        List<RoleDTO> roleDTOs = user.getRoles().stream()
            .map(role -> new RoleDTO(role.getId(), role.getName(), role.getDescription()))
            .collect(java.util.stream.Collectors.toList());
        response.setRoles(roleDTOs);
        
        return response;
    }

    public Optional<User> findByEmail(String email) {
        try {
            TypedQuery<User> query = em.createNamedQuery("User.findByEmail", User.class);
            query.setParameter("email", email);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public Optional<User> findByUsername(String username) {
        try {
            TypedQuery<User> query = em.createNamedQuery("User.findByUsername", User.class);
            query.setParameter("username", username);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<User> findAllUsers() {
        TypedQuery<User> query = em.createNamedQuery("User.findAll", User.class);
        return query.getResultList();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    public boolean validatePassword(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }

    public void addRoleToUser(Long userId, Long roleId) {
        User user = em.find(User.class, userId);
        Role role = em.find(Role.class, roleId);
        
        if (user != null && role != null) {
            // Use native SQL to avoid lazy loading issues
            em.createNativeQuery("INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)")
                .setParameter(1, userId)
                .setParameter(2, roleId)
                .executeUpdate();
            em.flush();
        }
    }

    public void removeRoleFromUser(Long userId, Long roleId) {
        User user = em.find(User.class, userId);
        Role role = em.find(Role.class, roleId);
        
        if (user != null && role != null) {
            user.removeRole(role);
            em.merge(user);
        }
    }

    public void deactivateUser(Long id) {
        User user = em.find(User.class, id);
        if (user != null) {
            user.setIsActive(false);
            em.merge(user);
        }
    }

    public void activateUser(Long id) {
        User user = em.find(User.class, id);
        if (user != null) {
            user.setIsActive(true);
            em.merge(user);
        }
    }
}
