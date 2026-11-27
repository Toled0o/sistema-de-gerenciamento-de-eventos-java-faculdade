package br.edu.eventos.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import br.edu.eventos.servico.RegraNegocioException;

/** Evento presencial. EventoOnline herda os dados comuns desta classe. */
public class Evento implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String titulo;
    private LocalDateTime dataHora;
    private int capacidade;
    private String local;

    public Evento(int id, String titulo, LocalDateTime dataHora, int capacidade, String local) {
        if (id <= 0) throw new RegraNegocioException("O id deve ser positivo.");
        this.id = id;
        setTitulo(titulo);
        setDataHora(dataHora);
        setCapacidade(capacidade);
        setLocal(local);
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public int getCapacidade() { return capacidade; }
    public String getLocal() { return local; }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().length() < 3 || titulo.trim().length() > 120)
            throw new RegraNegocioException("Título deve ter de 3 a 120 caracteres.");
        this.titulo = titulo.trim();
    }

    public void setDataHora(LocalDateTime dataHora) {
        if (dataHora == null) throw new RegraNegocioException("Data e hora são obrigatórias.");
        this.dataHora = dataHora;
    }

    public void setCapacidade(int capacidade) {
        if (capacidade < 1 || capacidade > 10000)
            throw new RegraNegocioException("Capacidade deve estar entre 1 e 10.000.");
        this.capacidade = capacidade;
    }

    public void setLocal(String local) {
        if (local == null || local.trim().length() < 3 || local.trim().length() > 200)
            throw new RegraNegocioException("Local deve ter de 3 a 200 caracteres.");
        this.local = local.trim();
    }

    /** Este método é sobrescrito na subclasse: exemplo de polimorfismo. */
    public String getDescricaoLocal() { return "Presencial: " + local; }

    @Override
    public String toString() {
        String data = dataHora.format(DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm"));
        return id + " | " + titulo + " | " + data + " | " + getDescricaoLocal()
                + " | capacidade: " + capacidade;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Evento)) return false;
        return id == ((Evento) outro).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
