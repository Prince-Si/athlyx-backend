package in.co.princesingh.athlyx.auth.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.auth.models.Role;
import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.auth.repository.RoleRepository;
import in.co.princesingh.athlyx.auth.repository.UserRepository;

@Component
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        String adminUsername = "Prince-Si";
        String adminEmail = "princelaxmisingh@gmail.com";
        String adminPassword = "#55PriSin@";

        // 1. Check if admin already exists
        if (userRepository.existsByUsername(adminUsername)) {
            System.out.println("Admin user already exists. Skipping initialization.");
            return;
        }

        // 2. Find ROLE_ADMIN
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ROLE_ADMIN");
                    return roleRepository.save(role);
                });

        // 3. Create admin user
        User admin = new User();

        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));

        // 4. Assign ADMIN role
        admin.getRoles().add(adminRole);

        // 5. Save admin
        userRepository.save(admin);

        System.out.println("========================================");
        System.out.println("Default ADMIN user created successfully.");
        System.out.println("Username: " + adminUsername);
        System.out.println("========================================");
    }
}