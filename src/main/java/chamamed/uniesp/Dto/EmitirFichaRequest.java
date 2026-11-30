package chamamed.uniesp.Dto;

import chamamed.uniesp.Enum.PrioridadeFicha;
import jakarta.validation.constraints.NotNull;

// Classe responsável por transportar os dados necessários
// para a emissão de uma nova ficha de atendimento.
public class EmitirFichaRequest {

    // Verifica se o ID do paciente foi informado.
    // Caso esteja nulo, apresenta a mensagem de erro.
    @NotNull(message = "O ID do paciente é obrigatório")
    private Long pacienteId;

    // Verifica se o ID da especialidade foi informado.
    // Esse ID identifica a especialidade para a qual a ficha será emitida.
    @NotNull(message = "O ID da especialidade é obrigatório")
    private Long especialidadeId;

    // Verifica se a prioridade foi informada.
    // O tipo PrioridadeFicha é um Enum que representa as prioridades permitidas.
    @NotNull(message = "A prioridade é obrigatória")
    private PrioridadeFicha prioridade;


    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Long getEspecialidadeId() {
        return especialidadeId;
    }

    public void setEspecialidadeId(Long especialidadeId) {
        this.especialidadeId = especialidadeId;
    }

    public PrioridadeFicha getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(PrioridadeFicha prioridade) {
        this.prioridade = prioridade;
    }
}