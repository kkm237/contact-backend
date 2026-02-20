package io.github.kkm237.config;


import io.github.kkm237.model.AppUser;
import io.github.kkm237.model.Contact;
import io.github.kkm237.repository.ContactRepository;
import io.github.kkm237.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Demo Data Initializer
 * Creates sample admin and user accounts for testing
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // Admin user
        AppUser admin = AppUser.builder()
                .username("admin")
                .email("admin@contactapp.com")
                .password(passwordEncoder.encode("Admin@123"))
                .firstName("Admin")
                .lastName("System")
                .role(AppUser.Role.ADMIN)
                .enabled(true)
                .build();


        admin = userRepository.save(admin);

        // Regular user
        AppUser user = AppUser.builder()
                .username("alice")
                .email("alice@example.com")
                .password(passwordEncoder.encode("Alice@2025!"))
                .firstName("Alice")
                .lastName("Martin")
                .role(AppUser.Role.USER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        AppUser user1 = AppUser.builder()
                .username("user1")
                .email("user1@contactapp.com")
                .password(passwordEncoder.encode("User@123"))
                .firstName("Jean")
                .lastName("Dupont")
                .role(AppUser.Role.USER)
                .enabled(true)
                .build();
        user1 = userRepository.save(user1);

        AppUser user2 = AppUser.builder()
                .username("bob")
                .email("bob@example.com")
                .password(passwordEncoder.encode("Bob@2025!"))
                .firstName("Bob")
                .lastName("Dupont")
                .role(AppUser.Role.USER)
                .enabled(true)
                .build();
        user2 = userRepository.save(user2);

        // Sample contacts for alice
        String[] firstNames = {"Sophie", "Pierre", "Marie", "Jean", "Claire", "Thomas", "Emma", "Lucas"};
        String[] lastNames = {"Bernard", "Petit", "Dubois", "Moreau", "Laurent", "Simon", "Michel", "Leroy"};
        String[] categories = {"Famille", "Collègue", "Ami", "Client", "Fournisseur"};
        String[] companies = {"TechCorp", "InnovateSA", "Digital Lab", "StartupXYZ", "ConsultingPro"};

        final AppUser finalUser = user1;
        final AppUser finalUser2 = user2;

        for (int i = 0; i < firstNames.length; i++) {
            Contact contact = Contact.builder()
                    .owner(i % 2 == 0 ? finalUser : finalUser2)
                    .firstName(firstNames[i])
                    .lastName(lastNames[i])
                    .email(firstNames[i].toLowerCase() + "." + lastNames[i].toLowerCase() + "@example.com")
                    .phone("+33 6 " + (10 + i) + " " + (20 + i) + " " + (30 + i) + " " + (40 + i))
                    .company(companies[i % companies.length])
                   // .jobTitle("Développeur Senior")
                    .category(categories[i % categories.length])
                   // .favorite(i % 3 == 0)
                    .notes("Contact ajouté lors du dernier événement networking")
                    .build();
            contactRepository.save(contact);
        }

        log.info("==============================================");
        log.info("Demo data initialized:");
        log.info("  Admin: admin / Admin@2025!");
        log.info("  User1: alice / Alice@2025!");
        log.info("  User2: bob   / Bob@2025!");
        log.info("==============================================");
    }
}