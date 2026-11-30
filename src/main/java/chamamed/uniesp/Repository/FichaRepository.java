package chamamed.uniesp.Repository;

import chamamed.uniesp.Entity.Ficha;
import chamamed.uniesp.Enum.PrioridadeFicha;
import chamamed.uniesp.Enum.StatusFicha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FichaRepository extends JpaRepository<Ficha, Long> {

    @Query("""
            SELECT f FROM Ficha f
            WHERE f.especialidade.id = :especialidadeId
              AND f.status = :status
            ORDER BY
              CASE WHEN f.prioridade = :preferencial THEN 0 ELSE 1 END ASC,
              f.dataHoraEmissao ASC,
              f.id ASC
            """)
    List<Ficha> buscarFilaOrdenada(
            @Param("especialidadeId") Long especialidadeId,
            @Param("status") StatusFicha status,
            @Param("preferencial") PrioridadeFicha preferencial
    );

    default Optional<Ficha> buscarProximaFicha(Long especialidadeId) {
        return buscarFilaOrdenada(
                especialidadeId,
                StatusFicha.AGUARDANDO,
                PrioridadeFicha.ATENDIMENTO_PREFERENCIAL
        ).stream().findFirst();
    }
}