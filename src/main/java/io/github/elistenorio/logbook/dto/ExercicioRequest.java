package io.github.elistenorio.logbook.dto;

import java.util.HashSet;
import java.util.Set;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExercicioRequest {

    @NotBlank(message = "Informe o nome.")
    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String nome;

    @NotNull(message = "Escolha o grupo muscular.")
    private GrupoMuscular grupoMuscular;

    private Set<GrupoMuscular> gruposSecundarios = new HashSet<>();

    @NotNull(message = "Escolha o equipamento.")
    private Equipamento equipamento;

    @NotNull(message = "Escolha o tipo.")
    private TipoExercicio tipo;

    public static ExercicioRequest novo(String nome) {
        ExercicioRequest request = new ExercicioRequest();
        request.setNome(comPrimeiraMaiuscula(nome));
        request.setTipo(TipoExercicio.PESO_REPS);
        return request;
    }

    public static ExercicioRequest de(Exercicio exercicio) {
        ExercicioRequest request = new ExercicioRequest();
        request.setNome(exercicio.getNome());
        request.setGrupoMuscular(exercicio.getGrupoMuscular());
        request.setGruposSecundarios(new HashSet<>(exercicio.getGruposSecundarios()));
        request.setEquipamento(exercicio.getEquipamento());
        request.setTipo(exercicio.getTipo());
        return request;
    }

    private static String comPrimeiraMaiuscula(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpo = texto.strip();
        return limpo.substring(0, 1).toUpperCase() + limpo.substring(1);
    }
}
