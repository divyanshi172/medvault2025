package com.medvault.config;

import com.medvault.model.Role;
import com.medvault.model.User;
import com.medvault.repository.RoleRepository;
import com.medvault.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, 
                                   RoleRepository roleRepository, 
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Create Roles using the ENUM
            Role adminRole = createRoleIfNotFound(roleRepository, Role.RoleName.ROLE_ADMIN);
            createRoleIfNotFound(roleRepository, Role.RoleName.ROLE_DOCTOR);
            createRoleIfNotFound(roleRepository, Role.RoleName.ROLE_PATIENT);

            // 2. Create Admin User if not exists
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("gouravdangi1505@gmail.com");
                admin.setFirstName("Gourav");
                admin.setLastName("Dangi");
                admin.setPassword(passwordEncoder.encode("admin123")); 
                admin.setIsActive(true);

                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                admin.setRoles(roles);

                userRepository.save(admin);
                System.out.println("✅ Admin user created: username='admin', password='admin123'");
            }
        };
    }

    // ✅ FIX: Changed parameter type from String to Role.RoleName
    private Role createRoleIfNotFound(RoleRepository roleRepository, Role.RoleName name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(name); // Assuming setter expects the Enum
                    return roleRepository.save(newRole);
                });
    }
}