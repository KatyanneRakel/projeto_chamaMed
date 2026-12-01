package chamamed.uniesp.Repository;

import chamamed.uniesp.Entity.FichaEntity;
import chamamed.uniesp.Enum.PrioridadeFicha;
import chamamed.uniesp.Enum.StatusFicha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Repository responsável pelas consultas e operações no banco de dados
// relacionadas às fichas.
// JpaRepository disponibiliza métodos prontos de CRUD.
public interface FichaRepository extends JpaRepository<FichaEntity, Long> {

    boolean existsByEspecialidade_IdAndStatus(Long especialidadeId, StatusFicha status);

    // Consulta personalizada em JPQL para buscar as fichas de uma especialidade,
    // considerando apenas aquelas que possuem o status informado.
    @Query("""
            SELECT f FROM FichaEntity f
            WHERE f.especialidade.id = :especialidadeId
              AND f.status = :status
            ORDER BY
              CASE WHEN f.prioridade = :preferencial THEN 0 ELSE 1 END ASC,
              f.dataHoraEmissao ASC,
              f.id ASC
            """)
    List<FichaEntity> buscarFilaOrdenada(
            // Identifica a especialidade cuja fila será consultada.
            @Param("especialidadeId") Long especialidadeId,
            // Filtra as fichas pelo status desejado.
            @Param("status") StatusFicha status,
            // Identifica qual prioridade deve ter preferência na ordenação.
            @Param("preferencial") PrioridadeFicha preferencial
    );

    // Método que busca a próxima ficha disponível para atendimento.
    // Retorna a primeira ficha da fila já ordenada.
    default Optional<FichaEntity> buscarProximaFicha(Long especialidadeId) {
        return buscarFilaOrdenada(
                especialidadeId,
                StatusFicha.AGUARDANDO,
                PrioridadeFicha.ATENDIMENTO_PREFERENCIAL
        ).stream().findFirst();
    }
}