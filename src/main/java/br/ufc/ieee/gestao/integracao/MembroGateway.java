package br.ufc.ieee.gestao.integracao;

/**
 * Adaptador para a parte da Tamiris. Implementar com a classe Membro real.
 * Fazer depois: associar as permissões aos cargos Assessor, Coordenador e Presidente.
 */
public interface MembroGateway {
    boolean existe(String matricula);
    boolean ehCoordenador(String matricula);
    boolean ehAssessor(String matricula);
}
