package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.entity.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationRepository extends JpaRepository<Evaluation, String> {
    Page<Evaluation> findByModel_Id(String modelId, Pageable pageable);
    Page<Evaluation> findByAuthor_Id(String authorId, Pageable pageable);
    boolean existsByAuthor_Id(String authorId);
    boolean existsByModel_Id(String modelId);
}
