package chamamed.uniesp.Controller;

import chamamed.uniesp.Dto.CancelarFichaRequest;
import chamamed.uniesp.Dto.EmitirFichaRequest;
import chamamed.uniesp.Entity.Ficha;
import chamamed.uniesp.Service.FichaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fichas")
public class FichaController {

    private final FichaService fichaService;

    public FichaController(FichaService fichaService) {
        this.fichaService = fichaService;
    }

    @PostMapping
    public ResponseEntity<Ficha> emitir(@Valid @RequestBody EmitirFichaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fichaService.emitirFicha(request));
    }

    @GetMapping("/fila/{especialidadeId}")
    public List<Ficha> consultarFila(@PathVariable Long especialidadeId) {
        return fichaService.consultarFila(especialidadeId);
    }

    @PostMapping("/chamar-proxima/{especialidadeId}")
    public Ficha chamarProxima(@PathVariable Long especialidadeId) {
        return fichaService.chamarProxima(especialidadeId);
    }

    @PatchMapping("/{fichaId}/concluir")
    public Ficha concluir(@PathVariable Long fichaId) {
        return fichaService.concluirAtendimento(fichaId);
    }

    @PatchMapping("/{fichaId}/cancelar")
    public Ficha cancelar(@PathVariable Long fichaId, @Valid @RequestBody CancelarFichaRequest request) {
        return fichaService.cancelarFicha(fichaId, request);
    }
}