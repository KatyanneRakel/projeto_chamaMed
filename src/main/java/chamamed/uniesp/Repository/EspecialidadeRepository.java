package chamamed.uniesp.Repository;

import chamamed.uniesp.Entity.Especialidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EspecialidadeRepository extends JpaRepository<Especialidade, Long> {
    Optional<Especialidade> findByNomeIgnoreCase(String nome);
}