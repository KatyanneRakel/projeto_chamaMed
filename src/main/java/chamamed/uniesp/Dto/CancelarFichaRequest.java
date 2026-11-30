package chamamed.uniesp.Dto;

import jakarta.validation.constraints.NotBlank;

// Classe responsavel por transportar os dados enviados na requisicao de cancelamento de uma ficha
public class CancelarFichaRequest {
    @NotBlank(message = "Justificar cancelamento é obrigatórioi")
    private String justificar;

    // Metodo getter: permite acessar o valor do atributo justificar
    public String getJustificar() {
        return justificar;
    }
    // Metodo setter: permite definir ou modificar o valor do atributo justificar
    public void setJustificar(String justificar) {
        this.justificar = justificar;
    }
}
