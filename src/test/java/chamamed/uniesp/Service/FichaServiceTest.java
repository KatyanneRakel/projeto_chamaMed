package chamamed.uniesp.Service;

import chamamed.uniesp.Dto.CancelarFichaRequest;
import chamamed.uniesp.Entity.EspecialidadeEntity;
import chamamed.uniesp.Entity.FichaEntity;
import chamamed.uniesp.Enum.StatusFicha;
import chamamed.uniesp.Repository.EspecialidadeRepository;
import chamamed.uniesp.Repository.FichaRepository;
import chamamed.uniesp.Repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FichaServiceTest {

    private FichaRepository fichaRepository;
    private EspecialidadeRepository especialidadeRepository;
    private FichaService fichaService;

    @BeforeEach
    void setUp() {
        fichaRepository = mock(FichaRepository.class);
        especialidadeRepository = mock(EspecialidadeRepository.class);
        fichaService = new FichaService(
                fichaRepository,
                mock(PacienteRepository.class),
                especialidadeRepository
        );
    }

    @Test
    void chamarProximaRejeitaQuandoJaExisteFichaChamadaNaEspecialidade() {
        when(especialidadeRepository.findById(1L))
                .thenReturn(Optional.of(new EspecialidadeEntity("Clínica")));
        when(fichaRepository.existsByEspecialidade_IdAndStatus(1L, StatusFicha.CHAMADA))
                .thenReturn(true);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> fichaService.chamarProxima(1L)
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(fichaRepository, never()).buscarProximaFicha(1L);
    }

    @Test
    void concluirAtendimentoRejeitaFichaQueAindaAguarda() {
        FichaEntity ficha = new FichaEntity();
        ficha.setStatus(StatusFicha.AGUARDANDO);
        when(fichaRepository.findById(1L)).thenReturn(Optional.of(ficha));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> fichaService.concluirAtendimento(1L)
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(fichaRepository, never()).save(ficha);
    }

    @Test
    void concluirAtendimentoConcluiFichaChamada() {
        FichaEntity ficha = new FichaEntity();
        ficha.setStatus(StatusFicha.CHAMADA);
        when(fichaRepository.findById(1L)).thenReturn(Optional.of(ficha));
        when(fichaRepository.save(ficha)).thenReturn(ficha);

        FichaEntity resultado = fichaService.concluirAtendimento(1L);

        assertSame(ficha, resultado);
        assertEquals(StatusFicha.CONCLUIDA, resultado.getStatus());
    }

    @Test
    void cancelarFichaPermiteFichaChamada() {
        FichaEntity ficha = new FichaEntity();
        ficha.setStatus(StatusFicha.CHAMADA);
        when(fichaRepository.findById(1L)).thenReturn(Optional.of(ficha));
        when(fichaRepository.save(ficha)).thenReturn(ficha);
        CancelarFichaRequest request = new CancelarFichaRequest();
        request.setJustificar("Paciente desistiu");

        FichaEntity resultado = fichaService.cancelarFicha(1L, request);

        assertSame(ficha, resultado);
        assertEquals(StatusFicha.CANCELADA, resultado.getStatus());
    }
}
