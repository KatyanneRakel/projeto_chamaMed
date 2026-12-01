package chamamed.uniesp.Service;

import chamamed.uniesp.Dto.CancelarFichaRequest;
import chamamed.uniesp.Dto.EmitirFichaRequest;
import chamamed.uniesp.Entity.EspecialidadeEntity;
import chamamed.uniesp.Entity.FichaEntity;
import chamamed.uniesp.Entity.PacienteEntity;
import chamamed.uniesp.Enum.PrioridadeFicha;
import chamamed.uniesp.Enum.StatusFicha;
import chamamed.uniesp.Repository.EspecialidadeRepository;
import chamamed.uniesp.Repository.FichaRepository;
import chamamed.uniesp.Repository.PacienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FichaService {

    // Repositories utilizados para consultar e salvar os dados no banco.
    private final FichaRepository fichaRepository;
    private final PacienteRepository pacienteRepository;
    private final EspecialidadeRepository especialidadeRepository;

    // Injeção de dependências pelo construtor.
    public FichaService(
            FichaRepository fichaRepository,
            PacienteRepository pacienteRepository,
            EspecialidadeRepository especialidadeRepository
    ) {
        this.fichaRepository = fichaRepository;
        this.pacienteRepository = pacienteRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    // Emite uma nova ficha para um paciente e uma especialidade.
    public FichaEntity emitirFicha(EmitirFichaRequest request) {
        // Verifica se o paciente informado existe no banco.
        PacienteEntity paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        // Busca a especialidade e verifica se ela existe.
        EspecialidadeEntity especialidade = buscarEspecialidade(request.getEspecialidadeId());

        FichaEntity ficha = new FichaEntity();
        ficha.setNumeroFicha("F-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()); // Gera um número de identificação aleatório para a ficha.
        ficha.setPaciente(paciente);
        ficha.setEspecialidade(especialidade);
        ficha.setPrioridade(request.getPrioridade());
        ficha.setDataHoraEmissao(LocalDateTime.now());// Registra a data e a hora de emissão e define o status inicial.
        ficha.setStatus(StatusFicha.AGUARDANDO);

        // Persiste a ficha no banco de dados.
        return fichaRepository.save(ficha);
    }

    // Consulta as fichas que ainda estão aguardando atendimento
    // para uma determinada especialidade.
    public List<FichaEntity> consultarFila(Long especialidadeId) {
        buscarEspecialidade(especialidadeId);
        // Delega ao repository a busca e a ordenação por prioridade e horário.
        return fichaRepository.buscarFilaOrdenada(
                especialidadeId,
                StatusFicha.AGUARDANDO,
                PrioridadeFicha.ATENDIMENTO_PREFERENCIAL
        );
    }

    // Localiza e chama a próxima ficha da fila.
    public FichaEntity chamarProxima(Long especialidadeId) {
        buscarEspecialidade(especialidadeId);

        // Busca a próxima ficha disponível. Se a fila estiver vazia, retorna erro 404.
        FichaEntity ficha = fichaRepository.buscarProximaFicha(especialidadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "A fila está vazia"));

        // Busca a próxima ficha disponível. Se a fila estiver vazia, retorna erro 404.
        if (ficha.getStatus() == StatusFicha.CONCLUIDA || ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ficha concluída ou cancelada não pode ser chamada");
        }

        // Atualiza o status e registra o horário da chamada.
        ficha.setStatus(StatusFicha.CHAMADA);
        ficha.setDataHoraChamada(LocalDateTime.now());
        return fichaRepository.save(ficha);
    }

    // Finaliza o atendimento de uma ficha.
    public FichaEntity concluirAtendimento(Long fichaId) {
        FichaEntity ficha = buscarFicha(fichaId);

        // Uma ficha cancelada não pode ser concluída.
        if (ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ficha cancelada não pode ser concluída");
        }

        ficha.setStatus(StatusFicha.CONCLUIDA);
        return fichaRepository.save(ficha);
    }
    // Cancela uma ficha e registra o motivo e o horário do cancelamento.
    public FichaEntity cancelarFicha(Long fichaId, CancelarFichaRequest request) {
        FichaEntity ficha = buscarFicha(fichaId);

        // Impede o cancelamento de uma ficha que já foi concluída.
        if (ficha.getStatus() == StatusFicha.CONCLUIDA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ficha já concluída não pode ser cancelada sem procedimento de correção"
            );
        }

        // Impede que uma ficha seja cancelada mais de uma vez.
        if (ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ficha já está cancelada");
        }


        ficha.setStatus(StatusFicha.CANCELADA);
        // Remove espaços desnecessários no início e no final do motivo.
        ficha.setMotivoCancelamento(request.getJustificar().trim());
        ficha.setDataHoraCancelamento(LocalDateTime.now());
        return fichaRepository.save(ficha);
    }

    // Método auxiliar para buscar uma especialidade pelo ID.
    // É reutilizado para evitar repetir a mesma validação em vários métodos.
    private EspecialidadeEntity buscarEspecialidade(Long id) {
        return especialidadeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Especialidade não encontrada"));
    }

    // Método auxiliar para buscar uma ficha pelo ID.
    private FichaEntity buscarFicha(Long id) {
        return fichaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ficha não encontrada"));
    }
}