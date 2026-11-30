package chamamed.uniesp.Service;

import chamamed.uniesp.Dto.CancelarFichaRequest;
import chamamed.uniesp.Dto.EmitirFichaRequest;
import chamamed.uniesp.Entity.Especialidade;
import chamamed.uniesp.Entity.Ficha;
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

    private final FichaRepository fichaRepository;
    private final PacienteRepository pacienteRepository;
    private final EspecialidadeRepository especialidadeRepository;

    public FichaService(
            FichaRepository fichaRepository,
            PacienteRepository pacienteRepository,
            EspecialidadeRepository especialidadeRepository
    ) {
        this.fichaRepository = fichaRepository;
        this.pacienteRepository = pacienteRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    public Ficha emitirFicha(EmitirFichaRequest request) {
        PacienteEntity paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente não encontrado"));

        Especialidade especialidade = buscarEspecialidade(request.getEspecialidadeId());

        Ficha ficha = new Ficha();
        ficha.setNumeroFicha("F-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        ficha.setPaciente(paciente);
        ficha.setEspecialidade(especialidade);
        ficha.setPrioridade(request.getPrioridade());
        ficha.setDataHoraEmissao(LocalDateTime.now());
        ficha.setStatus(StatusFicha.AGUARDANDO);

        return fichaRepository.save(ficha);
    }

    public List<Ficha> consultarFila(Long especialidadeId) {
        buscarEspecialidade(especialidadeId);
        return fichaRepository.buscarFilaOrdenada(
                especialidadeId,
                StatusFicha.AGUARDANDO,
                PrioridadeFicha.ATENDIMENTO_PREFERENCIAL
        );
    }

    public Ficha chamarProxima(Long especialidadeId) {
        buscarEspecialidade(especialidadeId);

        Ficha ficha = fichaRepository.buscarProximaFicha(especialidadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "A fila está vazia"));

        if (ficha.getStatus() == StatusFicha.CONCLUIDA || ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ficha concluída ou cancelada não pode ser chamada");
        }

        ficha.setStatus(StatusFicha.CHAMADA);
        ficha.setDataHoraChamada(LocalDateTime.now());
        return fichaRepository.save(ficha);
    }

    public Ficha concluirAtendimento(Long fichaId) {
        Ficha ficha = buscarFicha(fichaId);

        if (ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ficha cancelada não pode ser concluída");
        }

        ficha.setStatus(StatusFicha.CONCLUIDA);
        return fichaRepository.save(ficha);
    }

    public Ficha cancelarFicha(Long fichaId, CancelarFichaRequest request) {
        Ficha ficha = buscarFicha(fichaId);

        if (ficha.getStatus() == StatusFicha.CONCLUIDA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ficha já concluída não pode ser cancelada sem procedimento de correção"
            );
        }

        if (ficha.getStatus() == StatusFicha.CANCELADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ficha já está cancelada");
        }

        ficha.setStatus(StatusFicha.CANCELADA);
        ficha.setMotivoCancelamento(request.getJustificar().trim());
        ficha.setDataHoraCancelamento(LocalDateTime.now());
        return fichaRepository.save(ficha);
    }

    private Especialidade buscarEspecialidade(Long id) {
        return especialidadeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Especialidade não encontrada"));
    }

    private Ficha buscarFicha(Long id) {
        return fichaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ficha não encontrada"));
    }
}