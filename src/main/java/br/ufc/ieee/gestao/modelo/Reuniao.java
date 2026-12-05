package br.ufc.ieee.gestao.modelo;

import java.time.LocalDate;
import java.io.Serializable;

public class Reuniao implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final String idComite;
    private final LocalDate data;
    private final String pauta;

    public Reuniao(long id, String idComite, LocalDate data, String pauta) {
        if (id <= 0 || idComite == null || idComite.isBlank() || data == null || pauta == null || pauta.isBlank()) {
            throw new IllegalArgumentException("Id, comite, data e pauta sao obrigatorios.");
        }
        this.id = id;
        this.idComite = idComite;
        this.data = data;
        this.pauta = pauta;
    }

    public long getId() { return id; }
    public String getIdComite() { return idComite; }
    public LocalDate getData() { return data; }
    public String getPauta() { return pauta; }
}
