package br.edu.eventos.modelo;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import br.edu.eventos.servico.RegraNegocioException;

/** Herança: reutiliza os atributos de Evento e acrescenta o link de acesso. */
public class EventoOnline extends Evento {
    private static final long serialVersionUID = 1L;
    private String link;

    public EventoOnline(int id, String titulo, LocalDateTime dataHora, int capacidade, String link) {
        super(id, titulo, dataHora, capacidade, "Ambiente virtual");
        setLink(link);
    }

    public String getLink() { return link; }

    public void setLink(String link) {
        try {
            URI endereco = new URI(link == null ? "" : link.trim());
            if (endereco.getHost() == null || !"https".equalsIgnoreCase(endereco.getScheme())
                    || endereco.getUserInfo() != null || link.length() > 300)
                throw new URISyntaxException("", "É necessário um endereço HTTPS.");
            this.link = endereco.toString();
        } catch (URISyntaxException erro) {
            throw new RegraNegocioException("Link deve ser HTTPS, como https://exemplo.com/sala.");
        }
    }

    @Override
    public String getDescricaoLocal() { return "Online: " + link; }

    @Override
    public String toString() { return super.toString(); }

    /** O id é único entre eventos presenciais e online. Preserva o contrato da classe base. */
    @Override
    public boolean equals(Object outro) { return super.equals(outro); }

    @Override
    public int hashCode() { return super.hashCode(); }
}
