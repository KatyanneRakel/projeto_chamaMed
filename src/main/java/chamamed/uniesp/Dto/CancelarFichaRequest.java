package chamamed.uniesp.Dto;

import jakarta.validation.constraints.NotBlank;

public class CancelarFichaRequest {
    @NotBlank(message = "Justificar cancelamento é obrigatórioi")
    private String justificar;

    public String getJustificar() {
        return justificar;
    }
    public void setJustificar(String justificar) {
        this.justificar = justificar;
    }
}
