package br.edu.eventos.servico;

/** Diferencia um erro de regra de negócio de uma falha ao ler ou salvar um arquivo. */
public class RegraNegocioException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) { super(mensagem); }

    @Override
    public String toString() { return "Regra não atendida: " + getMessage(); }

    /** Exceções são ocorrências independentes; a igualdade é por identidade. */
    @Override
    public boolean equals(Object outro) { return this == outro; }

    @Override
    public int hashCode() { return System.identityHashCode(this); }
}
