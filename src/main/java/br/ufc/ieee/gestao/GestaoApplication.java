package br.ufc.ieee.gestao;

import br.ufc.ieee.gestao.interfacegrafica.JanelaPrincipal;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestaoApplication {

	public static void main(String[] args) {
		JanelaPrincipal.iniciar();
	}

}
