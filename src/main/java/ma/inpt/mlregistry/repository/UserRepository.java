
package ma.inpt.mlregistry.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ma.inpt.mlregistry.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByEmailIgnoreCase(String email);
}
