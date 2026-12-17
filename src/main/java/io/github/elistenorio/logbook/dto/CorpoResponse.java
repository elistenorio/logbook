package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import io.github.elistenorio.logbook.entity.MedidaCorporal;
import io.github.elistenorio.logbook.entity.enums.TipoMedida;

public record CorpoResponse(List<Pilula> pilulas, List<PeriodoDoGrafico> periodos, List<Resumo> resumo,
                            boolean emPar, String graficoJson, String inicio, String fim,
                            List<Mes> historico, List<Ponto> linha) {

    private static final DateTimeFormatter DIA_E_MES = DateTimeFormatter.ofPattern("dd/MM");

    public enum Periodo {
        DIAS_30("30", "30 dias", "em 30 dias", 30),
        DIAS_90("90", "90 dias", "em 90 dias", 90),
        ANO("ano", "1 ano", "em 1 ano", 365),
        TUDO("tudo", "Tudo", "no total", 0);

        private final String codigo;
        private final String nome;
        private final String texto;
        private final int dias;

        Periodo(String codigo, String nome, String texto, int dias) {
            this.codigo = codigo;
            this.nome = nome;
            this.texto = texto;
            this.dias = dias;
        }

        public static Periodo doCodigo(String codigo) {
            return Arrays.stream(values()).filter(p -> p.codigo.equals(codigo)).findFirst().orElse(DIAS_30);
        }

        boolean contem(LocalDate data, LocalDate hoje) {
            return dias == 0 || !data.isBefore(hoje.minusDays(dias));
        }
    }

    public record Pilula(String chave, String nome, boolean selecionada) {
    }

    public record PeriodoDoGrafico(String codigo, String nome, boolean selecionado) {
    }

    public record Resumo(String lado, String valor, Variacao variacao) {
    }

    public record Variacao(int sinal, String texto) {
    }

    public record Mes(String mes, List<Registro> registros) {
    }

    public record Registro(LocalDate data, int dia, String diaDaSemana, String valor, List<Variacao> variacoes) {
    }

    public record Ponto(LocalDate data, BigDecimal valor) {
    }

    public boolean vazio() {
        return pilulas.isEmpty();
    }

    public boolean temGrafico() {
        return graficoJson != null;
    }

    public static CorpoResponse semMedidas() {
        return new CorpoResponse(List.of(), List.of(), List.of(), false, null, null, null, List.of(), List.of());
    }

    public static CorpoResponse de(List<String> chaves, String chave, Periodo periodo, List<MedidaCorporal> medidas,
                                   LocalDate hoje) {
        List<TipoMedida> tipos = TipoMedida.daChave(chave);
        boolean emPar = tipos.size() > 1;
        List<Pilula> pilulas = chaves.stream()
                .map(c -> new Pilula(c, TipoMedida.daChave(c).getFirst().getNome(), c.equals(chave)))
                .toList();
        List<PeriodoDoGrafico> periodos = Arrays.stream(Periodo.values())
                .map(p -> new PeriodoDoGrafico(p.codigo, p.nome, p == periodo))
                .toList();

        Map<TipoMedida, List<MedidaCorporal>> porTipo = new LinkedHashMap<>();
        tipos.forEach(tipo -> porTipo.put(tipo, new ArrayList<>()));
        medidas.forEach(medida -> porTipo.get(medida.getTipo()).add(medida));

        List<Resumo> resumo = new ArrayList<>();
        StringBuilder json = new StringBuilder("{\"series\":[");
        LocalDate primeiro = null;
        LocalDate ultimo = null;
        boolean temPonto = false;
        List<Ponto> linha = null;
        for (Map.Entry<TipoMedida, List<MedidaCorporal>> entrada : porTipo.entrySet()) {
            TipoMedida tipo = entrada.getKey();
            List<MedidaCorporal> lista = entrada.getValue();
            List<MedidaCorporal> noPeriodo = lista.stream().filter(m -> periodo.contem(m.getData(), hoje)).toList();
            String lado = tipo.getLado() == null ? null : (tipo.getLado() == TipoMedida.Lado.ESQUERDO ? "Esquerdo" : "Direito");
            String valor = lista.isEmpty() ? "—" : tipo.comUnidade(numero(lista.getLast().getValor()));
            Variacao variacao = null;
            if (noPeriodo.size() > 1) {
                BigDecimal diferenca = noPeriodo.getLast().getValor().subtract(noPeriodo.getFirst().getValor());
                variacao = new Variacao(diferenca.signum(), tipo.comUnidade(numero(diferenca.abs())) + " " + periodo.texto);
            }
            resumo.add(new Resumo(lado, valor, variacao));
            if (linha == null) {
                linha = noPeriodo.stream().map(m -> new Ponto(m.getData(), m.getValor())).toList();
            }

            if (json.charAt(json.length() - 1) == '}') {
                json.append(',');
            }
            String serie = tipo.getLado() == null ? "UNICO" : tipo.getLado().name();
            json.append("{\"lado\":\"").append(serie).append("\",\"pontos\":[");
            for (int i = 0; i < noPeriodo.size(); i++) {
                MedidaCorporal medida = noPeriodo.get(i);
                json.append(i == 0 ? "" : ",").append('[').append(medida.getData().toEpochDay()).append(',')
                        .append(medida.getValor().toPlainString()).append(']');
                primeiro = primeiro == null || medida.getData().isBefore(primeiro) ? medida.getData() : primeiro;
                ultimo = ultimo == null || medida.getData().isAfter(ultimo) ? medida.getData() : ultimo;
                temPonto = true;
            }
            json.append("]}");
        }
        json.append("]}");

        return new CorpoResponse(pilulas, periodos, resumo, emPar, temPonto ? json.toString() : null,
                temPonto ? primeiro.format(DIA_E_MES) : null, temPonto ? ultimo.format(DIA_E_MES) : null,
                historico(porTipo), linha);
    }

    private static List<Mes> historico(Map<TipoMedida, List<MedidaCorporal>> porTipo) {
        List<TipoMedida> tipos = List.copyOf(porTipo.keySet());
        TipoMedida principal = tipos.getFirst();
        Map<LocalDate, Map<TipoMedida, MedidaCorporal>> porDia = new TreeMap<>(Comparator.reverseOrder());
        Map<TipoMedida, Map<LocalDate, BigDecimal>> anteriores = new LinkedHashMap<>();
        porTipo.forEach((tipo, lista) -> {
            Map<LocalDate, BigDecimal> anterior = new LinkedHashMap<>();
            BigDecimal ultimo = null;
            for (MedidaCorporal medida : lista) {
                porDia.computeIfAbsent(medida.getData(), d -> new LinkedHashMap<>()).put(tipo, medida);
                anterior.put(medida.getData(), ultimo);
                ultimo = medida.getValor();
            }
            anteriores.put(tipo, anterior);
        });

        Map<YearMonth, List<Registro>> porMes = new LinkedHashMap<>();
        porDia.forEach((data, doDia) -> {
            List<String> valores = new ArrayList<>();
            List<Variacao> variacoes = new ArrayList<>();
            for (TipoMedida tipo : tipos) {
                MedidaCorporal medida = doDia.get(tipo);
                valores.add(medida == null ? "—" : numero(medida.getValor()));
                BigDecimal anterior = medida == null ? null : anteriores.get(tipo).get(data);
                if (anterior == null) {
                    variacoes.add(new Variacao(0, "—"));
                } else {
                    BigDecimal diferenca = medida.getValor().subtract(anterior);
                    variacoes.add(new Variacao(diferenca.signum(), numero(diferenca.abs())));
                }
            }
            String valor = principal.comUnidade(String.join(" · ", valores));
            porMes.computeIfAbsent(YearMonth.from(data), m -> new ArrayList<>())
                    .add(new Registro(data, data.getDayOfMonth(), HistoricoResponse.diaDaSemana(data), valor, variacoes));
        });
        return porMes.entrySet().stream()
                .map(entrada -> new Mes(HistoricoResponse.nomeDoMes(entrada.getKey()), List.copyOf(entrada.getValue())))
                .toList();
    }

    static String numero(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("0.0#", DecimalFormatSymbols.getInstance(Locale.of("pt", "BR")));
        return formato.format(valor);
    }
}
