package br.ufc.ieee.gestao.interfacegrafica;

import br.ufc.ieee.gestao.integracao.ComiteGatewayImpl;
import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.MembroGatewayImpl;
import br.ufc.ieee.gestao.modelo.Assessor;
import br.ufc.ieee.gestao.modelo.Comite;
import br.ufc.ieee.gestao.modelo.Coordenador;
import br.ufc.ieee.gestao.modelo.Membro;
import br.ufc.ieee.gestao.modelo.Presidente;
import br.ufc.ieee.gestao.persistencia.ArmazenamentoArquivo;
import br.ufc.ieee.gestao.servico.SistemaIEEE;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Janela de entrada e administração do sistema desktop. */
public class JanelaPrincipal extends JFrame {
    private final SistemaIEEE sistema = new SistemaIEEE();
    private final ContextoGestao contexto = new ContextoGestao(new MembroGatewayImpl(sistema), new ComiteGatewayImpl(sistema));
    private final JTextArea saida = new JTextArea();
    private final JLabel status = new JLabel("Nenhum membro conectado");
    private final JPanel painelAdministracao = new JPanel(new GridLayout(0, 1, 5, 5));
    private final JPanel painelMembro = new JPanel(new GridLayout(0, 1, 5, 5));
    private JButton botaoPrimeiroPresidente;
    private final String arquivo;
    private String matricula;
    private boolean carregamentoFalhou;

    public JanelaPrincipal(String arquivo) {
        super("Gestão IEEE UFC");
        this.arquivo = arquivo;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botao(topo, "Entrar", () -> entrar());
        botao(topo, "Sair da conta", () -> { contexto.fecharTelas(); matricula = null; atualizarStatus(); });
        topo.add(status);
        add(topo, BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridLayout(0, 1, 5, 5));
        grade.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        botaoPrimeiroPresidente = botao(grade, "Cadastrar primeiro presidente", () -> primeiroPresidente());
        botao(painelAdministracao, "Cadastrar membro", () -> cadastrarMembro());
        botao(painelAdministracao, "Atualizar membro", () -> atualizarMembro());
        botao(painelAdministracao, "Desligar membro", () -> desligarMembro());
        botao(painelAdministracao, "Promover membro", () -> mudarCargo(true));
        botao(painelAdministracao, "Rebaixar membro", () -> mudarCargo(false));
        botao(painelAdministracao, "Listar ou buscar membros", () -> listarMembros());
        botao(painelAdministracao, "Criar comitê", () -> criarComite());
        botao(painelAdministracao, "Renomear comitê", () -> renomearComite());
        botao(painelAdministracao, "Definir coordenador", () -> definirCoordenador());
        botao(painelAdministracao, "Adicionar membro ao comitê", () -> alterarMembroComite(true));
        botao(painelAdministracao, "Remover membro do comitê", () -> alterarMembroComite(false));
        botao(painelAdministracao, "Listar comitês", () -> listarComites());
        botao(painelMembro, "Atualizar meus dados", () -> atualizarMembro());
        botao(painelMembro, "Abrir demandas e reuniões", () -> abrirGestao());
        grade.add(painelAdministracao);
        grade.add(painelMembro);
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(grade, BorderLayout.NORTH);
        add(new JScrollPane(lateral), BorderLayout.WEST);
        saida.setEditable(false);
        saida.setLineWrap(true);
        saida.setWrapStyleWord(true);
        add(new JScrollPane(saida), BorderLayout.CENTER);
        setSize(950, 700);
        setLocationRelativeTo(null);
        contexto.setAoAlterar(() -> salvar());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (carregamentoFalhou) { dispose(); return; }
                try { salvar(); contexto.fecharTelas(); dispose(); }
                catch (IllegalStateException erro) { aviso(erro.getMessage()); }
            }
        });
        carregar();
        atualizarStatus();
    }

    public static void iniciar() {
        SwingUtilities.invokeLater(() -> {
            JanelaPrincipal janela = new JanelaPrincipal("gestao-ieee.dat");
            janela.setVisible(true);
        });
    }

    private void carregar() {
        try {
            if (ArmazenamentoArquivo.carregar(arquivo, sistema, contexto)) {
                saida.setText("Dados carregados. Entre usando sua matrícula.\n");
            } else {
                saida.setText("Primeiro acesso: cadastre o primeiro presidente.\n");
            }
        } catch (IOException | ClassNotFoundException erro) {
            carregamentoFalhou = true;
            saida.setText("Não foi possível carregar os dados. Nenhuma alteração será salva.\n" + erro.getMessage());
            aviso("Não foi possível carregar os dados. O arquivo original foi preservado.");
        }
    }

    private void salvar() {
        if (carregamentoFalhou) throw new IllegalStateException("Os dados não foram carregados; o arquivo original foi preservado.");
        try { ArmazenamentoArquivo.salvar(arquivo, sistema, contexto); }
        catch (IOException erro) { throw new IllegalStateException("Não foi possível salvar. As alterações permanecem apenas nesta sessão.", erro); }
    }

    private void entrar() {
        String valor = JOptionPane.showInputDialog(this, "Matrícula:");
        if (valor == null) return;
        Membro membro = sistema.buscar(valor.trim());
        contexto.fecharTelas();
        matricula = membro.getMatricula();
        atualizarStatus();
        saida.setText("Bem-vindo(a), " + membro.getNome() + ".\n");
    }

    private void atualizarStatus() {
        boolean administrador = false;
        boolean usuarioDeComite = false;
        if (matricula == null || !sistema.existeMembro(matricula)) {
            matricula = null;
            status.setText("Nenhum membro conectado");
        } else {
            Membro membro = sistema.buscar(matricula);
            status.setText(membro.getNome() + " - " + membro.getCargo() + " (" + matricula + ")");
            administrador = membro.podeAdministrar();
            usuarioDeComite = membro instanceof Assessor || membro instanceof Coordenador;
        }
        botaoPrimeiroPresidente.setVisible(!carregamentoFalhou && sistema.listarMembros().isEmpty());
        painelAdministracao.setVisible(administrador && !carregamentoFalhou);
        painelMembro.setVisible(usuarioDeComite && !carregamentoFalhou);
    }

    private void exigirEntrada() {
        if (carregamentoFalhou) throw new IllegalStateException("Corrija o problema de leitura antes de usar o sistema.");
        if (matricula == null) throw new IllegalStateException("Entre com sua matrícula primeiro.");
    }

    private void primeiroPresidente() {
        if (carregamentoFalhou) throw new IllegalStateException("Os dados existentes não puderam ser carregados.");
        String[] d = formulario("Primeiro presidente", "Nome", "Matrícula", "E-mail", "Curso", "Data de ingresso (AAAA-MM-DD)");
        if (d == null) return;
        sistema.cadastrarPresidenteInicial(d[0], d[1], d[2], d[3], data(d[4]));
        salvar(); atualizarStatus();
        saida.setText("Presidente cadastrado. Entre com a matrícula para continuar.\n");
    }

    private void cadastrarMembro() {
        exigirEntrada();
        String[] cargos = {"Assessor", "Coordenador", "Presidente"};
        String cargo = (String) JOptionPane.showInputDialog(this, "Cargo:", "Cadastrar membro",
                JOptionPane.QUESTION_MESSAGE, null, cargos, cargos[0]);
        if (cargo == null) return;
        String[] d = formulario("Cadastrar membro", "Nome", "Matrícula", "E-mail", "Curso", "Data de ingresso (AAAA-MM-DD)");
        if (d == null) return;
        Membro novo;
        if (cargo.equals("Coordenador")) novo = new Coordenador(d[0], d[1], d[2], d[3], data(d[4]));
        else if (cargo.equals("Presidente")) novo = new Presidente(d[0], d[1], d[2], d[3], data(d[4]));
        else novo = new Assessor(d[0], d[1], d[2], d[3], data(d[4]));
        sistema.cadastrarMembro(matricula, novo);
        salvar();
        saida.setText("Membro cadastrado: " + novo + "\n");
    }

    private void atualizarMembro() {
        exigirEntrada();
        String[] d = formulario("Atualizar membro", "Matrícula", "Novo nome", "Novo e-mail", "Novo curso");
        if (d == null) return;
        sistema.atualizarMembro(matricula, d[0], d[1], d[2], d[3]);
        salvar(); atualizarStatus();
        saida.setText("Dados atualizados.\n");
    }

    private void desligarMembro() {
        exigirEntrada();
        String[] d = formulario("Desligar membro", "Matrícula");
        if (d == null) return;
        if (JOptionPane.showConfirmDialog(this, "Desligar " + d[0] + "?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        sistema.desligarMembro(matricula, d[0]);
        salvar(); saida.setText("Membro desligado.\n");
    }

    private void mudarCargo(boolean promover) {
        exigirEntrada();
        String[] d = formulario(promover ? "Promover membro" : "Rebaixar membro", "Matrícula");
        if (d == null) return;
        Membro membro = promover ? sistema.promover(matricula, d[0]) : sistema.rebaixar(matricula, d[0]);
        salvar(); atualizarStatus(); saida.setText("Cargo atualizado: " + membro + "\n");
    }

    private void listarMembros() {
        exigirEntrada();
        String trecho = JOptionPane.showInputDialog(this, "Nome ou matrícula (vazio para listar todos):");
        if (trecho == null) return;
        saida.setText("Membros:\n");
        for (Membro membro : sistema.buscarMembros(trecho)) saida.append(membro + "\n");
    }

    private void criarComite() {
        exigirEntrada();
        String[] d = formulario("Criar comitê", "ID", "Nome", "Matrícula do coordenador");
        if (d == null) return;
        sistema.criarComite(matricula, d[0], d[1], d[2]);
        salvar(); saida.setText("Comitê criado.\n");
    }

    private void renomearComite() {
        exigirEntrada();
        String[] d = formulario("Renomear comitê", "ID do comitê", "Novo nome");
        if (d == null) return;
        sistema.renomearComite(matricula, d[0], d[1]);
        salvar(); saida.setText("Comitê atualizado.\n");
    }

    private void definirCoordenador() {
        exigirEntrada();
        String[] d = formulario("Definir coordenador", "ID do comitê", "Matrícula do coordenador");
        if (d == null) return;
        sistema.definirCoordenador(matricula, d[0], d[1]);
        salvar(); saida.setText("Coordenador atualizado.\n");
    }

    private void alterarMembroComite(boolean adicionar) {
        exigirEntrada();
        String[] d = formulario(adicionar ? "Adicionar membro" : "Remover membro", "ID do comitê", "Matrícula");
        if (d == null) return;
        if (adicionar) sistema.adicionarMembroAoComite(matricula, d[0], d[1]);
        else sistema.removerMembroDoComite(matricula, d[0], d[1]);
        salvar(); saida.setText("Comitê atualizado.\n");
    }

    private void listarComites() {
        exigirEntrada();
        saida.setText("Comitês:\n");
        for (Comite c : sistema.listarComites()) {
            saida.append(c + " | Coordenador: " + c.getMatriculaCoordenador() + " | Membros: " + c.getMatriculasMembros() + "\n");
        }
    }

    private void abrirGestao() {
        exigirEntrada();
        List<Comite> disponiveis = sistema.comitesDoMembro(matricula);
        if (disponiveis.isEmpty()) throw new IllegalStateException("Você não participa de um comitê.");
        Comite escolhido = (Comite) JOptionPane.showInputDialog(this, "Selecione seu comitê:", "Comitê",
                JOptionPane.QUESTION_MESSAGE, null, disponiveis.toArray(), disponiveis.get(0));
        if (escolhido != null) contexto.abrirTela(matricula, escolhido.getId());
    }

    private JButton botao(JPanel painel, String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> {
            try { acao.run(); }
            catch (IllegalArgumentException | IllegalStateException | SecurityException erro) { aviso(erro.getMessage()); }
        });
        painel.add(botao);
        return botao;
    }

    private String[] formulario(String titulo, String... rotulos) {
        JPanel painel = new JPanel(new GridLayout(rotulos.length, 2, 5, 5));
        JTextField[] campos = new JTextField[rotulos.length];
        for (int i = 0; i < rotulos.length; i++) {
            painel.add(new JLabel(rotulos[i] + ":"));
            campos[i] = new JTextField(18);
            painel.add(campos[i]);
        }
        if (JOptionPane.showConfirmDialog(this, painel, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        String[] dados = new String[campos.length];
        for (int i = 0; i < campos.length; i++) dados[i] = campos[i].getText().trim();
        return dados;
    }

    private LocalDate data(String valor) {
        try { return LocalDate.parse(valor); }
        catch (DateTimeParseException erro) { throw new IllegalArgumentException("Data inválida. Use AAAA-MM-DD."); }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
