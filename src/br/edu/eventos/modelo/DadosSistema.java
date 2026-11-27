package br.edu.eventos.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Agrupa as coleções que serão salvas juntas em um único arquivo. */
public class DadosSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Evento> eventos;
    private final List<Participante> participantes;
    private final List<Inscricao> inscricoes;

    public DadosSistema() {
        eventos = new ArrayList<>();
        participantes = new ArrayList<>();
        inscricoes = new ArrayList<>();
    }

    /** Cópia das listas para preparar uma operação sem modificar o estado atual. */
    public DadosSistema(DadosSistema origem) {
        eventos = new ArrayList<>(origem.eventos);
        participantes = new ArrayList<>(origem.participantes);
        inscricoes = new ArrayList<>(origem.inscricoes);
    }

    // As listas são usadas internamente pelo serviço e pela persistência.
    public List<Evento> getEventos() { return eventos; }
    public List<Participante> getParticipantes() { return participantes; }
    public List<Inscricao> getInscricoes() { return inscricoes; }

    @Override
    public String toString() {
        return "DadosSistema: " + eventos.size() + " eventos, " + participantes.size()
                + " participantes e " + inscricoes.size() + " inscrições.";
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof DadosSistema)) return false;
        DadosSistema dados = (DadosSistema) outro;
        return eventos.equals(dados.eventos) && participantes.equals(dados.participantes)
                && inscricoes.equals(dados.inscricoes);
    }

    @Override
    public int hashCode() { return Objects.hash(eventos, participantes, inscricoes); }
}
