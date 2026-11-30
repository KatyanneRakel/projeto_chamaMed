package chamamed.uniesp.Service;

import chamamed.uniesp.Entity.PacienteEntity;
import chamamed.uniesp.Repository.PacienteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PacienteService {

    // Repository responsável pelo acesso aos dados dos pacientes.
    private final PacienteRepository pacienteRepository;

    // Injeção de dependência pelo construtor.
    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    // Cadastra um novo paciente no banco de dados.
    public PacienteEntity criarPaciente(PacienteEntity paciente) {
        return pacienteRepository.save(paciente);
    }

    // Retorna a lista de todos os pacientes cadastrados.
    public List<PacienteEntity> listarPaciente() {
        return pacienteRepository.findAll();
    }

    // Busca um paciente pelo ID.
    // Retorna HTTP 200 se encontrar ou HTTP 404 se não existir.
    public ResponseEntity<PacienteEntity> buscarPacientePorId(Long id) {
        return pacienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Atualiza os dados de um paciente existente.
    public ResponseEntity<PacienteEntity> atualizarPaciente(Long id, PacienteEntity dados) {
        return pacienteRepository.findById(id)
                .map(paciente -> {
                    // Atualiza os campos com os novos dados recebidos.
                    paciente.setNome(dados.getNome());
                    paciente.setCpf(dados.getCpf());
                    paciente.setDataNasc(dados.getDataNasc());
                    paciente.setTelefone(dados.getTelefone());
                    // Salva as alterações e retorna HTTP 200.
                    return ResponseEntity.ok(pacienteRepository.save(paciente));
                })
                // Se o paciente não existir, retorna HTTP 404.
                .orElse(ResponseEntity.notFound().build());
    }

    // Exclui um paciente pelo ID.
    public ResponseEntity<Void> deletarPaciente(Long id) {
        // Verifica se o paciente existe antes de excluir.
        if (!pacienteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        // Retorna HTTP 204, indicando que a exclusão foi realizada.
        pacienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}