
package ma.inpt.mlregistry;

import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TestDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public TestDataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User user = new User();
            user.setTitle("Mr");
            user.setFirstName("Test");
            user.setLastName("User");
            user.setEmail("test@example.com");
            user.setPicture("https://example.com/photo.jpg");

            userRepository.save(user);

            System.out.println("Utilisateur de test créé !");
            System.out.println("USER ID = " + user.getId());
        }
    }
}
