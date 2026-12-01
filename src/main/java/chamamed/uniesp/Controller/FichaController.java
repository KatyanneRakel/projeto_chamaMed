package chamamed.uniesp.Controller;

import chamamed.uniesp.Dto.CancelarFichaRequest;
import chamamed.uniesp.Dto.EmitirFichaRequest;
import chamamed.uniesp.Entity.FichaEntity;
import chamamed.uniesp.Service.FichaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fichas")
public class FichaController {

    //Declara o Service responsavel por executar as operacoes com fichas
    private final FichaService fichaService;


    //Construtor
    // Recebe o FichaService e armazena no atributo da classe

    public FichaController(FichaService fichaService) {
        this.fichaService = fichaService;
    }

     //Define um endpoint POST para emitir uma nova ficha
    @PostMapping
    public ResponseEntity<FichaEntity> emitir(@Valid @RequestBody EmitirFichaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fichaService.emitirFicha(request));
    }


    //Define um endpoint GET para consultar a fila de uma especialidade
    //o Id da especialidade sera recebida diretamente pela URL
    @GetMapping("/fila/{especialidadeId}")
    public List<FichaEntity> consultarFila(@PathVariable Long especialidadeId) {
        return fichaService.consultarFila(especialidadeId);
    }


    //Define um endpoint POST para chamar o proximo da fila
    @PostMapping("/chamar-proxima/{especialidadeId}")
    public FichaEntity chamarProxima(@PathVariable Long especialidadeId) {
        return fichaService.chamarProxima(especialidadeId);
    }


    //Define um endpoint PATCH para concluir o atendimento de uma ficha
    @PatchMapping("/{fichaId}/concluir")
    public FichaEntity concluir(@PathVariable Long fichaId) {
        return fichaService.concluirAtendimento(fichaId);
    }


    //Define um endpoint PATCH para cancelar uma ficha
    @PatchMapping("/{fichaId}/cancelar")
    public FichaEntity cancelar(@PathVariable Long fichaId, @Valid @RequestBody CancelarFichaRequest request) {
        return fichaService.cancelarFicha(fichaId, request);
    }
}