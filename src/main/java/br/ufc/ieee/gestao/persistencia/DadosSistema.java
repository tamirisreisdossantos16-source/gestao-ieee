package br.ufc.ieee.gestao.persistencia;

import br.ufc.ieee.gestao.integracao.DadosGestao;
import br.ufc.ieee.gestao.modelo.Comite;
import br.ufc.ieee.gestao.modelo.Membro;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Tudo o que vai para o arquivo: membros, comitês e os dados do Renan (demandas, reuniões, presenças). */
public class DadosSistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Membro> membros;
    private final List<Comite> comites;
    private final DadosGestao gestao;

    public DadosSistema(List<Membro> membros, List<Comite> comites, DadosGestao gestao) {
        this.membros = new ArrayList<>(membros);
        this.comites = new ArrayList<>(comites);
        this.gestao = gestao;
    }

    public List<Membro> getMembros() { return new ArrayList<>(membros); }
    public List<Comite> getComites() { return new ArrayList<>(comites); }
    public DadosGestao getGestao() { return gestao; }
}
