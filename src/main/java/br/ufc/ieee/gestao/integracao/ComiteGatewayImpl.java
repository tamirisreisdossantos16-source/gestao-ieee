package br.ufc.ieee.gestao.integracao;

import br.ufc.ieee.gestao.servico.SistemaIEEE;
import java.util.ArrayList;
import java.util.List;

/** Liga o contrato do Renan (ComiteGateway) aos comitês reais. */
public class ComiteGatewayImpl implements ComiteGateway {
    private final SistemaIEEE sistema;

    public ComiteGatewayImpl(SistemaIEEE sistema) { this.sistema = sistema; }

    @Override public boolean existe(String idComite) { return sistema.existeComite(idComite); }
    @Override public boolean membroPertenceAoComite(String matricula, String idComite) {
        return sistema.membroPertenceAoComite(matricula, idComite);
    }
    @Override public boolean ehCoordenadorDoComite(String matricula, String idComite) {
        return sistema.ehCoordenadorDoComite(matricula, idComite);
    }
    @Override public List<String> listarMembros(String idComite) {
        return new ArrayList<>(sistema.buscarComite(idComite).getMatriculasMembros());
    }
}
