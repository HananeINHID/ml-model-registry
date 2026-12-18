
package ma.inpt.mlregistry.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ma.inpt.mlregistry.entity.Tag;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);
}
