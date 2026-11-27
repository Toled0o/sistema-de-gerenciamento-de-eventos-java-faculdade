package br.edu.eventos.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/** Liga um participante a um evento pelos ids; cancelamentos preservam o histórico. */
public class Inscricao implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final int eventoId;
    private final int participanteId;
    private final LocalDateTime criadaEm;
    private final boolean ativa;

    public Inscricao(int id, int eventoId, int participanteId, LocalDateTime criadaEm, boolean ativa) {
        if (id <= 0 || eventoId <= 0 || participanteId <= 0 || criadaEm == null)
            throw new br.edu.eventos.servico.RegraNegocioException("Dados da inscrição inválidos.");
        this.id = id;
        this.eventoId = eventoId;
        this.participanteId = participanteId;
        this.criadaEm = criadaEm;
        this.ativa = ativa;
    }

    public int getId() { return id; }
    public int getEventoId() { return eventoId; }
    public int getParticipanteId() { return participanteId; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public boolean isAtiva() { return ativa; }

    /** Retorna outra instância para não alterar o estado antes de salvar com sucesso. */
    public Inscricao cancelada() { return new Inscricao(id, eventoId, participanteId, criadaEm, false); }

    @Override
    public String toString() {
        return id + " | evento #" + eventoId + " | participante #" + participanteId
                + " | " + (ativa ? "ATIVA" : "CANCELADA");
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Inscricao)) return false;
        return id == ((Inscricao) outro).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
