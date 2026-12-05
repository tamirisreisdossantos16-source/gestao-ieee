package br.ufc.ieee.gestao.modelo;

public class SituacaoPresenca {
    public static final String PRESENTE = "PRESENTE";
    public static final String FALTA = "FALTA";
    public static final String FALTA_JUSTIFICADA = "FALTA_JUSTIFICADA";

    public static boolean valida(String situacao) {
        return PRESENTE.equals(situacao) || FALTA.equals(situacao) || FALTA_JUSTIFICADA.equals(situacao);
    }
}
