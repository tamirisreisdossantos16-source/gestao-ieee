package br.ufc.ieee.gestao.integracao;

import br.ufc.ieee.gestao.interfacegrafica.TelaGestao;
import br.ufc.ieee.gestao.relatorio.RelatorioTrimestralService;
import br.ufc.ieee.gestao.servico.GestaoDemandasService;
import br.ufc.ieee.gestao.servico.GestaoReunioesService;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Reune os serviços usados pelas telas de demandas, reuniões e relatórios. */
public class ContextoGestao {
    private final MembroGateway membros;
    private final ComiteGateway comites;
    private final GestaoDemandasService demandas;
    private final GestaoReunioesService reunioes;
    private final RelatorioTrimestralService relatorios;
    private Runnable aoAlterar = () -> { };
    private final List<TelaGestao> telas = new ArrayList<>();

    public ContextoGestao(MembroGateway membros, ComiteGateway comites) {
        if (membros == null || comites == null) {
            throw new IllegalArgumentException("Os cadastros de membros e comitês são obrigatórios.");
        }
        this.membros = membros;
        this.comites = comites;
        this.demandas = new GestaoDemandasService(membros, comites);
        this.reunioes = new GestaoReunioesService(membros, comites);
        this.relatorios = new RelatorioTrimestralService(demandas, reunioes, comites);
    }

    /** Abre a tela usando a matrícula obtida pelo login simulado. */
    public void abrirTela(String matricula, String idComite) {
        boolean coordenador = validarAcesso(matricula, idComite);
        SwingUtilities.invokeLater(() -> {
            TelaGestao tela = new TelaGestao(demandas, reunioes, relatorios,
                    matricula, idComite, coordenador, aoAlterar);
            telas.add(tela);
            tela.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) { telas.remove(tela); }
            });
            tela.setVisible(true);
        });
    }

    public void fecharTelas() {
        for (TelaGestao tela : new ArrayList<>(telas)) tela.dispose();
        telas.clear();
    }

    public void setAoAlterar(Runnable aoAlterar) {
        if (aoAlterar == null) throw new IllegalArgumentException("Ação de salvamento inválida.");
        this.aoAlterar = aoAlterar;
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

    public DadosGestao obterDados() {
        return new DadosGestao(demandas.listarTodas(), reunioes.listarTodas(), reunioes.listarTodasPresencas());
    }

    public void restaurarDados(DadosGestao dados) {
        if (dados == null) throw new IllegalArgumentException("Dados invalidos.");
        // Valida tudo em serviços temporários antes de substituir os dados em uso.
        GestaoDemandasService novasDemandas = new GestaoDemandasService(membros, comites);
        GestaoReunioesService novasReunioes = new GestaoReunioesService(membros, comites);
        novasDemandas.restaurar(dados.getDemandas());
        novasReunioes.restaurar(dados.getReunioes(), dados.getPresencas());
        demandas.restaurar(novasDemandas.listarTodas());
        reunioes.restaurar(novasReunioes.listarTodas(), novasReunioes.listarTodasPresencas());
    }

    /** Arquivo separado para a parte de Renan; usar somente arquivos confiáveis. */
    public void salvar(String arquivo) throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            saida.writeObject(obterDados());
        }
    }

    public void carregar(String arquivo) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof DadosGestao)) throw new IOException("Arquivo de gestao invalido.");
            try {
                restaurarDados((DadosGestao) objeto);
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new IOException("Dados de gestao invalidos.", e);
            }
        }
    }

}
