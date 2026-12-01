package chamamed.uniesp.Entity;

import chamamed.uniesp.Enum.PrioridadeFicha;
import chamamed.uniesp.Enum.StatusFicha;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

// Define a classe Ficha como uma entidade do banco de dados.
@Entity
public class FichaEntity {

    // Identificador único da ficha, gerado automaticamente pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Número identificador da ficha, que não pode ser nulo nem repetido.
    @Column(nullable = false, unique = true)
    private String numeroFicha;

    // Relacionamento muitos para um: várias fichas podem pertencer ao mesmo paciente.
    // A ficha precisa obrigatoriamente estar associada a um paciente.
    @NotNull(message = "O paciente é obrigatório")
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private PacienteEntity paciente;

    // Relacionamento muitos para um: várias fichas podem pertencer à mesma especialidade.
    @NotNull(message = "A especialidade é obrigatória")
    @ManyToOne(optional = false)
    @JoinColumn(name = "especialidade_id", nullable = false)
    private EspecialidadeEntity especialidade;

    // Define a prioridade do atendimento utilizando um Enum.
    // Os valores são armazenados como texto no banco de dados.
    @NotNull(message = "A prioridade é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioridadeFicha prioridade;

    // Registra automaticamente a data e a hora de emissão da ficha.
    @Column(nullable = false)
    private LocalDateTime dataHoraEmissao;

    // Armazena o status atual da ficha, também utilizando um Enum.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusFicha status;

    // Registra quando o paciente foi chamado para atendimento.
    private LocalDateTime dataHoraChamada;

    // Registra quando a ficha foi cancelada.
    private LocalDateTime dataHoraCancelamento;

    // Armazena a justificativa do cancelamento.
    private String motivoCancelamento;

    // Executa automaticamente antes de salvar uma nova ficha.
    // Define a data de emissão e o status inicial, caso não tenham sido informados.
    @PrePersist
    protected void aoCriar() {
        if (this.dataHoraEmissao == null) {
            this.dataHoraEmissao = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = StatusFicha.AGUARDANDO;
        }
    }

    // Getters e setters permitem acessar e modificar os atributos da ficha.
    public Long getId() {
        return id;
    }

    public String getNumeroFicha() {
        return numeroFicha;
    }

    public void setNumeroFicha(String numeroFicha) {
        this.numeroFicha = numeroFicha;
    }

    public PacienteEntity getPaciente() {
        return paciente;
    }

    public void setPaciente(PacienteEntity paciente) {
        this.paciente = paciente;
    }

    public EspecialidadeEntity getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(EspecialidadeEntity especialidade) {
        this.especialidade = especialidade;
    }

    public PrioridadeFicha getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(PrioridadeFicha prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDateTime getDataHoraEmissao() {
        return dataHoraEmissao;
    }

    public void setDataHoraEmissao(LocalDateTime dataHoraEmissao) {
        this.dataHoraEmissao = dataHoraEmissao;
    }

    public StatusFicha getStatus() {
        return status;
    }

    public void setStatus(StatusFicha status) {
        this.status = status;
    }

    public LocalDateTime getDataHoraChamada() {
        return dataHoraChamada;
    }

    public void setDataHoraChamada(LocalDateTime dataHoraChamada) {
        this.dataHoraChamada = dataHoraChamada;
    }

    public LocalDateTime getDataHoraCancelamento() {
        return dataHoraCancelamento;
    }

    public void setDataHoraCancelamento(LocalDateTime dataHoraCancelamento) {
        this.dataHoraCancelamento = dataHoraCancelamento;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public void setMotivoCancelamento(String motivoCancelamento) {
        this.motivoCancelamento = motivoCancelamento;
    }
}