package com.hotel.startup;

import com.hotel.ejb.RoleServiceBean;
import com.hotel.ejb.UserServiceBean;
import com.hotel.entity.Role;
import com.hotel.entity.User;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import java.util.Optional;
import java.util.logging.Logger;

@Singleton
@Startup
public class DataInitializer {

    private static final Logger LOGGER = Logger.getLogger(DataInitializer.class.getName());

    @EJB
    private RoleServiceBean roleService;

    @EJB
    private UserServiceBean userService;

    @PostConstruct
    public void init() {
        try {
            LOGGER.info("Starting data initialization...");
            
            // Create roles if they don't exist
            createRoleIfNotExists("ROLE_USER", "Standard user role");
            createRoleIfNotExists("ROLE_ADMIN", "Administrator role");
            
            // Create admin user if doesn't exist
            createAdminUserIfNotExists();
            
            LOGGER.info("Data initialization completed successfully");
        } catch (Exception e) {
            LOGGER.severe("Error during data initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createRoleIfNotExists(String roleName, String description) {
        Optional<Role> existingRole = roleService.findByName(roleName);
        if (!existingRole.isPresent()) {
            Role role = new Role(roleName, description);
            roleService.createRole(role);
            LOGGER.info("Created role: " + roleName);
        } else {
            LOGGER.info("Role already exists: " + roleName);
        }
    }

    private void createAdminUserIfNotExists() {
        String adminUsername = "admin";
        String adminEmail = "admin@hotel.com";
        
        if (!userService.existsByUsername(adminUsername)) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPassword("Admin@123");
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setPhoneNumber("+1234567890");
            
            // Create user first
            User createdAdmin = userService.createUser(admin);
            LOGGER.info("Created admin user: " + adminUsername);
            
            // Assign ADMIN role
            Optional<Role> adminRole = roleService.findByName("ROLE_ADMIN");
            if (adminRole.isPresent()) {
                userService.addRoleToUser(createdAdmin.getId(), adminRole.get().getId());
                LOGGER.info("Assigned ROLE_ADMIN to admin user");
            }
            
            // Also assign USER role
            Optional<Role> userRole = roleService.findByName("ROLE_USER");
            if (userRole.isPresent()) {
                userService.addRoleToUser(createdAdmin.getId(), userRole.get().getId());
                LOGGER.info("Assigned ROLE_USER to admin user");
            }
            
            LOGGER.info("Admin user setup completed - Username: admin, Password: Admin@123");
        } else {
            LOGGER.info("Admin user already exists");
        }
    }
}
