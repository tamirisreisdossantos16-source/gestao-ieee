package br.ufc.ieee.gestao.integracao;

/**
 * Adaptador para a parte da Tamiris.
 * Fazer depois: implementar consultando a classe Comite e sua lista de membros.
 */
public interface ComiteGateway {
    boolean existe(String idComite);
    boolean membroPertenceAoComite(String matricula, String idComite);
    boolean ehCoordenadorDoComite(String matricula, String idComite);
}
