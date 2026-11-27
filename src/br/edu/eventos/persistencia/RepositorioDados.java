package br.edu.eventos.persistencia;

import java.io.IOException;
import br.edu.eventos.modelo.DadosSistema;

/** Interface: o serviço conhece o contrato, não os detalhes de gravação. */
public interface RepositorioDados {
    DadosSistema carregar() throws IOException;
    void salvar(DadosSistema dados) throws IOException;
}
