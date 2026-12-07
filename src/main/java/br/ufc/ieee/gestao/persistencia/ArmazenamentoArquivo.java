package br.ufc.ieee.gestao.persistencia;

import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.MembroGatewayImpl;
import br.ufc.ieee.gestao.integracao.ComiteGatewayImpl;
import br.ufc.ieee.gestao.servico.SistemaIEEE;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Salva e carrega TODO o estado do sistema em um único arquivo (RF05). */
public final class ArmazenamentoArquivo {
    private ArmazenamentoArquivo() { }

    /**
     * Grava primeiro em um arquivo temporário e só depois troca pelo definitivo,
     * para que uma falha no meio da gravação não corrompa o arquivo anterior.
     */
    public static void salvar(String arquivo, SistemaIEEE sistema, ContextoGestao contexto) throws IOException {
        DadosSistema dados = new DadosSistema(sistema.listarMembros(), sistema.listarComites(), contexto.obterDados());
        Path destino = Path.of(arquivo);
        Path temporario = Path.of(arquivo + ".tmp");
        try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(temporario))) {
            saida.writeObject(dados);
        }
        Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Carrega o arquivo para dentro do sistema e do contexto.
     * Devolve false se o arquivo ainda não existe (primeira execução).
     * Use somente arquivos gerados pelo próprio sistema (serialização Java).
     */
    public static boolean carregar(String arquivo, SistemaIEEE sistema, ContextoGestao contexto)
            throws IOException, ClassNotFoundException {
        Path origem = Path.of(arquivo);
        if (!Files.exists(origem)) return false;
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(origem))) {
            Object lido = entrada.readObject();
            if (!(lido instanceof DadosSistema)) throw new IOException("Arquivo do sistema inválido.");
            DadosSistema dados = (DadosSistema) lido;
            try {
                // Valida ambas as partes antes de alterar o sistema em uso.
                SistemaIEEE sistemaTemporario = new SistemaIEEE();
                sistemaTemporario.restaurar(dados.getMembros(), dados.getComites());
                ContextoGestao contextoTemporario = new ContextoGestao(
                        new MembroGatewayImpl(sistemaTemporario), new ComiteGatewayImpl(sistemaTemporario));
                contextoTemporario.restaurarDados(dados.getGestao());
                sistema.restaurar(dados.getMembros(), dados.getComites());
                contexto.restaurarDados(dados.getGestao());
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new IOException("Dados do sistema inválidos no arquivo.", e);
            }
        }
        return true;
    }
}
