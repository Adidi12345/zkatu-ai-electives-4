package kz.zkatu.electives;

import kz.zkatu.electives.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ZkatuElectivesApplication {
    public static void main(String[] args) {
        SpringApplication.run(ZkatuElectivesApplication.class, args);
    }

    @Bean
    CommandLineRunner ensureSeedPasswords(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            userRepository.findByUsername("student1").ifPresent(u -> {
                if (!encoder.matches("Student123!", u.getPasswordHash())) {
                    u.setPasswordHash(encoder.encode("Student123!"));
                    userRepository.save(u);
                }
            });
            userRepository.findByUsername("student2").ifPresent(u -> {
                if (!encoder.matches("Student123!", u.getPasswordHash())) {
                    u.setPasswordHash(encoder.encode("Student123!"));
                    userRepository.save(u);
                }
            });
            userRepository.findByUsername("admin").ifPresent(u -> {
                if (!encoder.matches("Admin123!", u.getPasswordHash())) {
                    u.setPasswordHash(encoder.encode("Admin123!"));
                    userRepository.save(u);
                }
            });
        };
    }
}
