package chamamed.uniesp.Repository;

import chamamed.uniesp.Entity.EspecialidadeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EspecialidadeRepository extends JpaRepository<EspecialidadeEntity, Long> {
    Optional<EspecialidadeEntity> findByNomeIgnoreCase(String nome);
}