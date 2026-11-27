package br.edu.eventos.servico;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import br.edu.eventos.modelo.*;
import br.edu.eventos.persistencia.RepositorioDados;

/**
 * Regras de negócio sobre objetos na memória.
 * O arquivo é lido no construtor e gravado APENAS pelo método salvar().
 */
public class SistemaEventos {
    private final RepositorioDados repositorio;
    private DadosSistema dados;
    private boolean alterado;

    public SistemaEventos(RepositorioDados repositorio) throws IOException {
        this.repositorio = java.util.Objects.requireNonNull(repositorio);
        dados = repositorio.carregar(); // ÚNICA carga da sessão.
        try {
            validarCarga();
        } catch (RuntimeException erro) {
            throw new IOException("Dados inconsistentes. O arquivo original foi preservado.", erro);
        }
    }

    /** Valida também dados carregados: a desserialização não chama os construtores. */
    private void validarCarga() {
        if (dados == null) throw new RegraNegocioException("Dados ausentes.");
        Set<Integer> ids = new HashSet<>();
        Set<String> emails = new HashSet<>();
        for (Participante participante : dados.getParticipantes()) {
            Participante validado = copiarParticipante(participante);
            if (!ids.add(validado.getId()) || !emails.add(validado.getEmail()))
                throw new RegraNegocioException("Participante ou e-mail duplicado no arquivo.");
        }
        ids.clear();
        for (Evento evento : dados.getEventos()) {
            Evento validado = copiarEvento(evento);
            if (!ids.add(validado.getId())) throw new RegraNegocioException("Evento duplicado.");
        }
        ids.clear();
        Set<String> vinculos = new HashSet<>();
        for (Inscricao inscricao : dados.getInscricoes()) {
            new Inscricao(inscricao.getId(), inscricao.getEventoId(), inscricao.getParticipanteId(),
                    inscricao.getCriadaEm(), inscricao.isAtiva());
            eventoInterno(inscricao.getEventoId());
            participanteInterno(inscricao.getParticipanteId());
            if (!ids.add(inscricao.getId())) throw new RegraNegocioException("Inscrição duplicada.");
            if (inscricao.isAtiva() && !vinculos.add(inscricao.getEventoId() + ":" + inscricao.getParticipanteId()))
                throw new RegraNegocioException("Inscrição ativa repetida.");
        }
        for (Evento evento : dados.getEventos())
            if (totalAtivas(evento.getId()) > evento.getCapacidade())
                throw new RegraNegocioException("Capacidade ultrapassada no arquivo.");
    }

    public boolean isAlterado() { return alterado; }

    /** Salva um retrato da memória. Se falhar, os dados continuam na memória. */
    public void salvar() throws IOException {
        repositorio.salvar(dados);
        alterado = false;
    }

    public List<Evento> listarEventos() {
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : dados.getEventos()) resultado.add(copiarEvento(evento));
        resultado.sort(java.util.Comparator.comparing(Evento::getDataHora));
        return Collections.unmodifiableList(resultado);
    }

    public List<Participante> listarParticipantes() {
        List<Participante> resultado = new ArrayList<>();
        for (Participante participante : dados.getParticipantes()) resultado.add(copiarParticipante(participante));
        return Collections.unmodifiableList(resultado);
    }

    public List<Inscricao> listarInscricoes() {
        return Collections.unmodifiableList(new ArrayList<>(dados.getInscricoes()));
    }

    public Evento buscarEvento(int id) { return copiarEvento(eventoInterno(id)); }
    public Participante buscarParticipante(int id) { return copiarParticipante(participanteInterno(id)); }

    public Evento cadastrarEvento(String titulo, LocalDateTime data, int capacidade, String local, boolean online) {
        exigirDataFutura(data);
        int id = 1;
        for (Evento evento : dados.getEventos()) id = Math.max(id, evento.getId() + 1);
        Evento novo = online ? new EventoOnline(id, titulo, data, capacidade, local)
                : new Evento(id, titulo, data, capacidade, local);
        dados.getEventos().add(novo);
        alterado = true;
        return copiarEvento(novo);
    }

    public void editarEvento(int id, String titulo, LocalDateTime data, int capacidade, String local) {
        Evento anterior = eventoInterno(id);
        exigirDataFutura(data);
        if (capacidade < totalAtivas(id))
            throw new RegraNegocioException("Capacidade não pode ficar abaixo das inscrições ativas.");
        Evento novo = anterior instanceof EventoOnline
                ? new EventoOnline(id, titulo, data, capacidade, local)
                : new Evento(id, titulo, data, capacidade, local);
        dados.getEventos().set(dados.getEventos().indexOf(anterior), novo);
        alterado = true;
    }

    public Participante cadastrarParticipante(String nome, String email) {
        int id = 1;
        for (Participante participante : dados.getParticipantes()) id = Math.max(id, participante.getId() + 1);
        Participante novo = new Participante(id, nome, email);
        exigirEmailUnico(novo.getEmail(), -1);
        dados.getParticipantes().add(novo);
        alterado = true;
        return copiarParticipante(novo);
    }

    public void editarParticipante(int id, String nome, String email) {
        Participante anterior = participanteInterno(id);
        Participante novo = new Participante(id, nome, email);
        exigirEmailUnico(novo.getEmail(), id);
        dados.getParticipantes().set(dados.getParticipantes().indexOf(anterior), novo);
        alterado = true;
    }

    public Inscricao inscrever(int eventoId, int participanteId) {
        Evento evento = eventoInterno(eventoId);
        participanteInterno(participanteId);
        exigirDataFutura(evento.getDataHora());
        for (Inscricao inscricao : dados.getInscricoes())
            if (inscricao.isAtiva() && inscricao.getEventoId() == eventoId
                    && inscricao.getParticipanteId() == participanteId)
                throw new RegraNegocioException("Participante já tem inscrição ativa neste evento.");
        if (totalAtivas(eventoId) >= evento.getCapacidade())
            throw new RegraNegocioException("Evento lotado. Nenhuma inscrição foi criada.");
        int id = 1;
        for (Inscricao inscricao : dados.getInscricoes()) id = Math.max(id, inscricao.getId() + 1);
        Inscricao nova = new Inscricao(id, eventoId, participanteId, LocalDateTime.now(), true);
        dados.getInscricoes().add(nova);
        alterado = true;
        return nova;
    }

    public void cancelarInscricao(int id) {
        for (int indice = 0; indice < dados.getInscricoes().size(); indice++) {
            Inscricao inscricao = dados.getInscricoes().get(indice);
            if (inscricao.getId() == id) {
                if (!inscricao.isAtiva()) throw new RegraNegocioException("Inscrição já está cancelada.");
                dados.getInscricoes().set(indice, inscricao.cancelada());
                alterado = true;
                return;
            }
        }
        throw new RegraNegocioException("Inscrição não encontrada.");
    }

    public int totalAtivas(int eventoId) {
        eventoInterno(eventoId);
        int total = 0;
        for (Inscricao inscricao : dados.getInscricoes())
            if (inscricao.isAtiva() && inscricao.getEventoId() == eventoId) total++;
        return total;
    }

    public int vagasDisponiveis(int eventoId) {
        return eventoInterno(eventoId).getCapacidade() - totalAtivas(eventoId);
    }

    public void removerEvento(int id) {
        Evento evento = eventoInterno(id);
        for (Inscricao inscricao : dados.getInscricoes())
            if (inscricao.getEventoId() == id)
                throw new RegraNegocioException("Evento possui histórico de inscrições e deve ser preservado.");
        dados.getEventos().remove(evento);
        alterado = true;
    }

    public void removerParticipante(int id) {
        Participante participante = participanteInterno(id);
        for (Inscricao inscricao : dados.getInscricoes())
            if (inscricao.getParticipanteId() == id)
                throw new RegraNegocioException("Participante possui histórico de inscrições e deve ser preservado.");
        dados.getParticipantes().remove(participante);
        alterado = true;
    }

    private void exigirEmailUnico(String email, int ignorarId) {
        for (Participante participante : dados.getParticipantes())
            if (participante.getId() != ignorarId && participante.getEmail().equalsIgnoreCase(email))
                throw new RegraNegocioException("Este e-mail já está cadastrado.");
    }

    private void exigirDataFutura(LocalDateTime data) {
        if (data == null || !data.isAfter(LocalDateTime.now()))
            throw new RegraNegocioException("Data e hora devem estar no futuro.");
    }

    private Evento eventoInterno(int id) {
        for (Evento evento : dados.getEventos()) if (evento.getId() == id) return evento;
        throw new RegraNegocioException("Evento não encontrado.");
    }

    private Participante participanteInterno(int id) {
        for (Participante participante : dados.getParticipantes()) if (participante.getId() == id) return participante;
        throw new RegraNegocioException("Participante não encontrado.");
    }

    private Participante copiarParticipante(Participante participante) {
        return new Participante(participante.getId(), participante.getNome(), participante.getEmail());
    }

    private Evento copiarEvento(Evento evento) {
        if (evento instanceof EventoOnline)
            return new EventoOnline(evento.getId(), evento.getTitulo(), evento.getDataHora(),
                    evento.getCapacidade(), ((EventoOnline) evento).getLink());
        return new Evento(evento.getId(), evento.getTitulo(), evento.getDataHora(), evento.getCapacidade(), evento.getLocal());
    }

    @Override
    public String toString() { return "SistemaEventos (" + (alterado ? "alterações não salvas" : "salvo") + "): " + dados; }

    /** Serviços são sessões independentes, mesmo quando apontam para o mesmo arquivo. */
    @Override
    public boolean equals(Object outro) { return this == outro; }

    @Override
    public int hashCode() { return System.identityHashCode(this); }
}
