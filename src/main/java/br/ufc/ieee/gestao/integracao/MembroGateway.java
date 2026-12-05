package br.ufc.ieee.gestao.integracao;

/**
 * Adaptador para a parte da Tamiris. Implementar com a classe Membro real.
 * Fazer depois (Tamiris): implementar consultando o cadastro e os cargos reais.
 * O login deve fornecer a matrícula autenticada ao ContextoGestao.
 */
public interface MembroGateway {
    boolean existe(String matricula);
    boolean ehCoordenador(String matricula);
    boolean ehAssessor(String matricula);
}
