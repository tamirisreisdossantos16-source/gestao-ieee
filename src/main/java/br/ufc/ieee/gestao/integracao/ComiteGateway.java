package br.ufc.ieee.gestao.integracao;

import java.util.List;

/**
 * Acesso aos comitês utilizado pelas telas e relatórios.
 */
public interface ComiteGateway {
    boolean existe(String idComite);
    boolean membroPertenceAoComite(String matricula, String idComite);
    boolean ehCoordenadorDoComite(String matricula, String idComite);
    List<String> listarMembros(String idComite);
}
