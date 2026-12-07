package br.ufc.ieee.gestao.integracao;

import br.ufc.ieee.gestao.servico.SistemaIEEE;

/** Liga o contrato do Renan (MembroGateway) ao cadastro real de membros. */
public class MembroGatewayImpl implements MembroGateway {
    private final SistemaIEEE sistema;

    public MembroGatewayImpl(SistemaIEEE sistema) { this.sistema = sistema; }

    @Override public boolean existe(String matricula) { return sistema.existeMembro(matricula); }
    @Override public boolean ehCoordenador(String matricula) { return sistema.ehCoordenador(matricula); }
    @Override public boolean ehAssessor(String matricula) { return sistema.ehAssessor(matricula); }
}
