
package ma.inpt.mlregistry.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import ma.inpt.mlregistry.entity.MlModel;

public interface ModelRepository extends
        JpaRepository<MlModel, String>,
        JpaSpecificationExecutor<MlModel> {
}
