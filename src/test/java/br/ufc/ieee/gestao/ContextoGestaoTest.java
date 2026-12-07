package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.integracao.ComiteGateway;
import br.ufc.ieee.gestao.integracao.ContextoGestao;
import br.ufc.ieee.gestao.integracao.MembroGateway;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContextoGestaoTest {
    @Test
    void verificaCargoEComiteAntesDeAbrirTela() {
        MembroGateway membros = new MembroGateway() {
            public boolean existe(String matricula) { return "coord".equals(matricula) || "assessor".equals(matricula); }
            public boolean ehCoordenador(String matricula) { return "coord".equals(matricula); }
            public boolean ehAssessor(String matricula) { return "assessor".equals(matricula); }
        };
        ComiteGateway comites = new ComiteGateway() {
            public boolean existe(String id) { return "comite".equals(id); }
            public java.util.List<String> listarMembros(String id) { return new java.util.ArrayList<>(); }
            public boolean membroPertenceAoComite(String matricula, String id) { return "comite".equals(id); }
            public boolean ehCoordenadorDoComite(String matricula, String id) { return "coord".equals(matricula) && "comite".equals(id); }
        };
        ContextoGestao contexto = new ContextoGestao(membros, comites);
        assertTrue(contexto.validarAcesso("coord", "comite"));
        assertFalse(contexto.validarAcesso("assessor", "comite"));
        assertThrows(SecurityException.class, () -> contexto.validarAcesso("desconhecido", "comite"));
        assertThrows(SecurityException.class, () -> contexto.validarAcesso("coord", "outro"));
        assertThrows(SecurityException.class, () -> contexto.validarAcesso(null, "comite"));
    }
}
