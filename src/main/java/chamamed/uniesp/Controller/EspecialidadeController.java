package chamamed.uniesp.Controller;

import chamamed.uniesp.Entity.EspecialidadeEntity;
import chamamed.uniesp.Repository.EspecialidadeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


 //Controller Rest das especialidades medicas
 //Cada medico sera vinculado a uma especialidade, entao ela precisa exixtir antes do cadastro
@RestController
@RequestMapping("/especialidades")
public class EspecialidadeController {

      //Declara o repositorio que sera utilizada para acessar o banco
     // O final indica que essa variavel recebera o valor apenas uma vez

    private final EspecialidadeRepository especialidadeRepository;

  //Construtor
  //Recebe o repositorio como parametro e o armazena no atributo da classe

    public EspecialidadeController(EspecialidadeRepository especialidadeRepository) {
        this.especialidadeRepository = especialidadeRepository;
    }

      // Define um endpoint que responde a requisicoes HTTP POST
     // Utilizado para o cadastro de novas especialidades

    @PostMapping
    public ResponseEntity<EspecialidadeEntity> criar(@Valid @RequestBody EspecialidadeEntity especialidade) {
        EspecialidadeEntity salva = especialidadeRepository.save(especialidade);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }


     // Define um endpoint que responde requisicoes HTTP GET
     // Utilizado para consultar todas as especialidades cadastradas

    @GetMapping
    public List<EspecialidadeEntity> listar() {
        return especialidadeRepository.findAll();
    }
}