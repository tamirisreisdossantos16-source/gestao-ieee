package br.ufc.ieee.gestao.integracao;

import br.ufc.ieee.gestao.modelo.Demanda;
import br.ufc.ieee.gestao.modelo.Presenca;
import br.ufc.ieee.gestao.modelo.Reuniao;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Dados da parte de Renan que precisam ser integrados ao arquivo geral.
 * Fazer depois (Tamiris): combinar o formato de armazenamento com o arquivo do sistema.
 * Arquivos antigos com estados em enum precisam de conversão antes de serem carregados.
 */
public class DadosGestao implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Demanda> demandas;
    private final List<Reuniao> reunioes;
    private final List<Presenca> presencas;

    public DadosGestao(List<Demanda> demandas, List<Reuniao> reunioes, List<Presenca> presencas) {
        this.demandas = new ArrayList<>(demandas);
        this.reunioes = new ArrayList<>(reunioes);
        this.presencas = new ArrayList<>(presencas);
    }

    public List<Demanda> getDemandas() { return new ArrayList<>(demandas); }
    public List<Reuniao> getReunioes() { return new ArrayList<>(reunioes); }
    public List<Presenca> getPresencas() { return new ArrayList<>(presencas); }
}
