package br.edu.eventos.modelo;

import java.io.Serializable;
import java.util.Objects;
import br.edu.eventos.servico.RegraNegocioException;

/** Representa quem pode se inscrever em um evento. A identidade é o id. */
public class Participante implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String nome;
    private String email;

    public Participante(int id, String nome, String email) {
        if (id <= 0) throw new RegraNegocioException("O id deve ser positivo.");
        this.id = id;
        setNome(nome);
        setEmail(email);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3 || nome.trim().length() > 100)
            throw new RegraNegocioException("Nome deve ter de 3 a 100 caracteres.");
        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().length() > 150
                || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new RegraNegocioException("Informe um e-mail válido, como nome@exemplo.com.");
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public String toString() { return id + " | " + nome + " | " + email; }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Participante)) return false;
        return id == ((Participante) outro).id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
