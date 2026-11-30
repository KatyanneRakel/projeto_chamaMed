package chamamed.uniesp.Dto;

import chamamed.uniesp.Enum.PrioridadeFicha;
import jakarta.validation.constraints.NotNull;

public class EmitirFichaRequest {

    @NotNull(message = "O ID do paciente é obrigatório")
    private Long pacienteId;

    @NotNull(message = "O ID da especialidade é obrigatório")
    private Long especialidadeId;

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