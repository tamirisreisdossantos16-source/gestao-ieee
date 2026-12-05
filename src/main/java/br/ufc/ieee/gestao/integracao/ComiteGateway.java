package br.ufc.ieee.gestao.integracao;

/**
 * Adaptador para a parte da Tamiris.
 * Fazer depois (Tamiris): implementar consultando a classe Comite, sua lista
 * de membros e seu coordenador. O menu deve fornecer o comitê selecionado.
 */
public interface ComiteGateway {
    boolean existe(String idComite);
    boolean membroPertenceAoComite(String matricula, String idComite);
    boolean ehCoordenadorDoComite(String matricula, String idComite);
}
