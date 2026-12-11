package io.github.elistenorio.logbook.entity.enums;

import java.util.Arrays;
import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoMedida {

    PESO("Peso", "Peso (kg)", "kg", 20, 400, null),
    PERCENTUAL_GORDURA("% gordura", "Gordura (%)", "%", 2, 70, null),
    PESCOCO("Pescoço", "Pescoço", "cm", 10, 300, null),
    OMBROS("Ombros", "Ombros", "cm", 10, 300, null),
    PEITO("Peito", "Peito", "cm", 10, 300, null),
    CINTURA("Cintura", "Cintura", "cm", 10, 300, null),
    ABDOMEN("Abdômen", "Abdômen", "cm", 10, 300, null),
    QUADRIL("Quadril", "Quadril", "cm", 10, 300, null),
    BRACO_ESQUERDO("Braço", "Braço esq.", "cm", 10, 300, Lado.ESQUERDO),
    BRACO_DIREITO("Braço", "Braço dir.", "cm", 10, 300, Lado.DIREITO),
    ANTEBRACO_ESQUERDO("Antebraço", "Antebraço esq.", "cm", 10, 300, Lado.ESQUERDO),
    ANTEBRACO_DIREITO("Antebraço", "Antebraço dir.", "cm", 10, 300, Lado.DIREITO),
    COXA_ESQUERDA("Coxa", "Coxa esq.", "cm", 10, 300, Lado.ESQUERDO),
    COXA_DIREITA("Coxa", "Coxa dir.", "cm", 10, 300, Lado.DIREITO),
    PANTURRILHA_ESQUERDA("Panturrilha", "Panturrilha esq.", "cm", 10, 300, Lado.ESQUERDO),
    PANTURRILHA_DIREITA("Panturrilha", "Panturrilha dir.", "cm", 10, 300, Lado.DIREITO);

    private final String nome;
    private final String rotulo;
    private final String unidade;
    private final int minimo;
    private final int maximo;
    private final Lado lado;

    public String getChave() {
        return lado == null ? name() : name().substring(0, name().lastIndexOf('_'));
    }

    public boolean isEmCm() {
        return "cm".equals(unidade);
    }

    public String comUnidade(String numero) {
        return "%".equals(unidade) ? numero + "%" : numero + " " + unidade;
    }

    public String getFaixa() {
        return "Use de " + minimo + " a " + comUnidade(String.valueOf(maximo)) + ".";
    }

    public static List<TipoMedida> daChave(String chave) {
        return Arrays.stream(values()).filter(tipo -> tipo.getChave().equals(chave)).toList();
    }

    public static List<TipoMedida> foraDeCm() {
        return Arrays.stream(values()).filter(tipo -> !tipo.isEmCm()).toList();
    }

    public static List<TipoMedida> emCm() {
        return Arrays.stream(values()).filter(TipoMedida::isEmCm).toList();
    }

    public enum Lado {
        ESQUERDO, DIREITO
    }
}
