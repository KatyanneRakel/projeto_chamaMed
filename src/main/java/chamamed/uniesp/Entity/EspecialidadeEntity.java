package chamamed.uniesp.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

// @Entity indica que essa classe representa uma entidade do banco de dados.
// O JPA utilizará essa classe para mapear os registros da tabela.
@Entity
public class EspecialidadeEntity {
    // @Id indica que esse atributo é a chave primária da tabela.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome da especialidade é obrigatório")

    // @Column configura a coluna correspondente no banco de dados.
    // nullable = false impede valores nulos.
    // unique = true impede que existam nomes duplicados.
    @Column(nullable = false, unique = true)
    private String nome;

    // Construtor vazio.
    // É necessário para que o JPA consiga criar objetos dessa entidade.
    public EspecialidadeEntity() {
    }

    // Construtor que recebe o nome da especialidade.
    // Permite criar um objeto já informando seu nome.
    public EspecialidadeEntity(String nome) {
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}