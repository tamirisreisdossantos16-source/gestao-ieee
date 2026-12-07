package br.ufc.ieee.gestao.integracao;

/**
 * Acesso ao cadastro e aos cargos utilizado pelas telas e serviços.
 */
public interface MembroGateway {
    boolean existe(String matricula);
    boolean ehCoordenador(String matricula);
    boolean ehAssessor(String matricula);
}
