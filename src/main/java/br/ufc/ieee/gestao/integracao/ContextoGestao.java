package br.ufc.ieee.gestao.integracao;

import br.ufc.ieee.gestao.interfacegrafica.TelaGestao;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import javax.swing.SwingUtilities;

/** Reune os serviços usados pelas telas de demandas, reuniões e relatórios. */
public class ContextoGestao {
    private final MembroGateway membros;
    private final ComiteGateway comites;
    private final GestaoDemandasService demandas;
    private final GestaoReunioesService reunioes;
    private final RelatorioTrimestralService relatorios;

    public ContextoGestao(MembroGateway membros, ComiteGateway comites) {
        if (membros == null || comites == null) {
            throw new IllegalArgumentException("Os cadastros de membros e comitês são obrigatórios.");
        }
        this.membros = membros;
        this.comites = comites;
        this.demandas = new GestaoDemandasService(membros, comites);
        this.reunioes = new GestaoReunioesService(membros, comites);
        this.relatorios = new RelatorioTrimestralService(demandas, reunioes);
    }

    /**
     * Fazer depois (Tamiris): chamar depois do login, usando a matrícula da sessão
     * e o comitê escolhido no menu. Não confiar em uma matrícula digitada aqui.
     * Criar um ContextoGestao para o sistema e reutilizá-lo entre as telas.
     */
    public void abrirTela(String matricula, String idComite) {
        boolean coordenador = validarAcesso(matricula, idComite);
        SwingUtilities.invokeLater(() -> {
            TelaGestao tela = new TelaGestao(demandas, reunioes, relatorios,
                    matricula, idComite, coordenador);
            tela.setVisible(true);
        });
    }

    /** Confirma cargo e vínculo sem substituir a autenticação do login. */
    public boolean validarAcesso(String matricula, String idComite) {
        if (matricula == null || matricula.isBlank() || idComite == null || idComite.isBlank()
                || !membros.existe(matricula) || !comites.existe(idComite)
                || !comites.membroPertenceAoComite(matricula, idComite)) {
            throw new SecurityException("Membro ou comitê inválido, ou membro fora do comitê.");
        }
        if (membros.ehCoordenador(matricula) && comites.ehCoordenadorDoComite(matricula, idComite)) {
            return true;
        }
        if (membros.ehAssessor(matricula)) return false;
        throw new SecurityException("Somente assessor ou coordenador do comitê pode abrir esta tela.");
    }

    // Fazer depois (Tamiris): conectar a persistência antes de fechar o programa.
}
