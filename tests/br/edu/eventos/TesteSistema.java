package br.edu.eventos;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Scanner;
import br.edu.eventos.modelo.*;
import br.edu.eventos.persistencia.*;
import br.edu.eventos.servico.*;
import br.edu.eventos.ui.MenuConsole;

/** Testes sem dependências: usam só dados fictícios, memória e uma pasta temporária. */
public final class TesteSistema {
    private static int verificacoes;
    private TesteSistema() { }

    public static void main(String[] args) throws Exception {
        testarRegrasEMemoria();
        testarPersistencia();
        testarMenu();
        System.out.println("SUCESSO: " + verificacoes + " verificações.");
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
        System.out.println("OK - " + descricao);
    }

    private static void esperarRegra(Runnable operacao, String descricao) {
        try { operacao.run(); }
        catch (RegraNegocioException esperado) { verificar(true, descricao); return; }
        throw new AssertionError("Faltou rejeitar: " + descricao);
    }

    private static void testarRegrasEMemoria() throws IOException {
        RepositorioEspiao repositorio = new RepositorioEspiao();
        SistemaEventos sistema = new SistemaEventos(repositorio);
        LocalDateTime futura = LocalDateTime.now().plusDays(10);
        verificar(repositorio.cargas == 1, "arquivo carregado uma única vez na abertura");
        Participante ana = sistema.cadastrarParticipante("Ana Exemplo", " ANA@EXAMPLE.COM ");
        Participante bruno = sistema.cadastrarParticipante("Bruno Exemplo", "bruno@example.com");
        verificar(ana.getEmail().equals("ana@example.com"), "e-mail normalizado");
        esperarRegra(() -> sistema.cadastrarParticipante("Outra Ana", "ana@example.com"), "e-mail duplicado");
        esperarRegra(() -> sistema.cadastrarParticipante("A", "invalido"), "nome inválido");
        esperarRegra(() -> sistema.cadastrarParticipante("Nome Válido", "sem-arroba"), "e-mail inválido");
        esperarRegra(() -> sistema.cadastrarEvento("Java", futura, 0, "Sala 1", false), "capacidade zero");
        esperarRegra(() -> sistema.cadastrarEvento("Java", futura.minusYears(1), 2, "Sala 1", false), "data passada");
        esperarRegra(() -> sistema.cadastrarEvento("Java", futura, 2, "http://exemplo.com", true), "link sem HTTPS");

        Evento presencial = sistema.cadastrarEvento("Oficina Java", futura, 1, "Sala 1", false);
        Evento online = sistema.cadastrarEvento("Palestra online", futura.plusDays(1), 10, "https://exemplo.com/sala", true);
        verificar(online instanceof EventoOnline, "herança preservada no retorno");
        verificar(online.getDescricaoLocal().startsWith("Online:"), "polimorfismo usando referência Evento");
        verificar(presencial.equals(new EventoOnline(presencial.getId(), "Outro", futura, 1, "https://exemplo.com")), "igualdade de evento pelo id");
        verificar(ana.equals(new Participante(ana.getId(), "Nome Alterado", "alterado@example.com")), "igualdade de participante pelo id");
        verificar(ana.hashCode() == new Participante(ana.getId(), "Outro Nome", "outro@example.com").hashCode(), "hashCode acompanha equals");
        Inscricao primeira = sistema.inscrever(presencial.getId(), ana.getId());
        verificar(sistema.vagasDisponiveis(presencial.getId()) == 0, "inscrição ocupa vaga");
        esperarRegra(() -> sistema.inscrever(presencial.getId(), ana.getId()), "inscrição ativa duplicada");
        esperarRegra(() -> sistema.inscrever(presencial.getId(), bruno.getId()), "evento lotado");
        esperarRegra(() -> sistema.inscrever(999, ana.getId()), "evento inexistente");
        esperarRegra(() -> sistema.inscrever(presencial.getId(), 999), "participante inexistente");
        sistema.cancelarInscricao(primeira.getId());
        verificar(sistema.vagasDisponiveis(presencial.getId()) == 1, "cancelamento libera vaga");
        verificar(sistema.listarInscricoes().size() == 1 && !sistema.listarInscricoes().get(0).isAtiva(), "cancelamento preserva histórico");
        esperarRegra(() -> sistema.cancelarInscricao(primeira.getId()), "cancelamento repetido");
        Inscricao segunda = sistema.inscrever(presencial.getId(), ana.getId());
        verificar(segunda.getId() != primeira.getId(), "reinscrição cria outro registro");

        sistema.editarEvento(presencial.getId(), "Oficina ampliada", futura, 2, "Sala 2");
        sistema.inscrever(presencial.getId(), bruno.getId());
        esperarRegra(() -> sistema.editarEvento(presencial.getId(), "Menor", futura, 1, "Sala 2"), "capacidade abaixo dos inscritos");
        verificar(sistema.buscarEvento(presencial.getId()).getCapacidade() == 2, "edição inválida não altera o objeto");
        esperarRegra(() -> sistema.removerEvento(presencial.getId()), "proteção do histórico do evento");
        esperarRegra(() -> sistema.removerParticipante(ana.getId()), "proteção do histórico do participante");
        sistema.editarParticipante(bruno.getId(), "Bruno Atualizado", "bruno2@example.com");
        verificar(sistema.buscarParticipante(bruno.getId()).getNome().equals("Bruno Atualizado"), "edição de participante");
        esperarRegra(() -> sistema.editarParticipante(bruno.getId(), "Bruno", ana.getEmail()), "edição com e-mail duplicado");
        online.setCapacidade(999);
        verificar(sistema.buscarEvento(online.getId()).getCapacidade() == 10, "cópia de consulta não modifica o estado interno");
        sistema.removerEvento(online.getId());
        Participante temporario = sistema.cadastrarParticipante("Sem Inscrição", "sem@example.com");
        sistema.removerParticipante(temporario.getId());
        verificar(sistema.listarEventos().size() == 1, "remoção de evento sem histórico");
        verificar(sistema.listarParticipantes().size() == 2, "remoção de participante sem histórico");

        verificar(repositorio.cargas == 1 && repositorio.gravacoes == 0, "TODAS as operações acima trabalharam só na memória");
        verificar(sistema.isAlterado(), "alterações pendentes são indicadas");
        repositorio.falhar = true;
        try { sistema.salvar(); throw new AssertionError("Deveria falhar ao salvar"); }
        catch (IOException esperado) { verificar(sistema.isAlterado() && sistema.totalAtivas(presencial.getId()) == 2, "falha de gravação preserva memória"); }
        repositorio.falhar = false;
        sistema.salvar();
        verificar(repositorio.gravacoes == 1 && !sistema.isAlterado(), "salvamento explícito grava uma vez");
    }

    private static void testarPersistencia() throws IOException {
        Path pasta = Files.createTempDirectory("eventos-teste-");
        Path arquivo = pasta.resolve("teste.dat");
        Path corrompido = pasta.resolve("corrompido.dat");
        try {
            RepositorioArquivo repositorio = new RepositorioArquivo(arquivo);
            verificar(repositorio.carregar().getEventos().isEmpty(), "primeira execução aceita arquivo inexistente");
            SistemaEventos sistema = new SistemaEventos(repositorio);
            Participante p = sistema.cadastrarParticipante("Pessoa Fictícia", "teste@example.com");
            Evento e = sistema.cadastrarEvento("Reunião online", LocalDateTime.now().plusDays(5), 2, "https://exemplo.com/aula", true);
            sistema.inscrever(e.getId(), p.getId());
            verificar(!Files.exists(arquivo), "cadastros ainda não tocaram no arquivo");
            sistema.salvar();
            verificar(Files.size(arquivo) > 0, "objetos gravados em arquivo");
            SistemaEventos reaberto = new SistemaEventos(new RepositorioArquivo(arquivo));
            verificar(reaberto.listarParticipantes().get(0).getNome().equals("Pessoa Fictícia"), "participante recuperado após reabrir");
            verificar(reaberto.buscarEvento(e.getId()) instanceof EventoOnline, "subclasse recuperada após reabrir");
            verificar(((EventoOnline) reaberto.buscarEvento(e.getId())).getLink().equals("https://exemplo.com/aula"), "link recuperado");
            verificar(reaberto.totalAtivas(e.getId()) == 1, "inscrição recuperada após reabrir");
            reaberto.cancelarInscricao(1);
            reaberto.salvar();
            verificar(!new SistemaEventos(repositorio).listarInscricoes().get(0).isAtiva(), "cancelamento persistido");
            Files.write(corrompido, new byte[] {1, 2, 3, 4});
            byte[] antes = Files.readAllBytes(corrompido);
            try { new SistemaEventos(new RepositorioArquivo(corrompido)); throw new AssertionError("Arquivo inválido aceito"); }
            catch (IOException esperado) { verificar(java.util.Arrays.equals(antes, Files.readAllBytes(corrompido)), "arquivo corrompido é rejeitado e preservado"); }

            DadosSistema inconsistente = new DadosSistema();
            inconsistente.getInscricoes().add(new Inscricao(1, 999, 999, LocalDateTime.now(), true));
            new RepositorioArquivo(corrompido).salvar(inconsistente);
            try { new SistemaEventos(new RepositorioArquivo(corrompido)); throw new AssertionError("Vínculo inválido aceito"); }
            catch (IOException esperado) { verificar(true, "carga rejeita inscrição sem evento/participante"); }
        } finally {
            Files.deleteIfExists(arquivo);
            Files.deleteIfExists(corrompido);
            Files.deleteIfExists(pasta);
        }
    }

    private static void testarMenu() throws IOException {
        RepositorioEspiao repositorio = new RepositorioEspiao();
        SistemaEventos sistema = new SistemaEventos(repositorio);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new MenuConsole(sistema, new Scanner("texto\n99\n0\n"), saida).executar();
        verificar(buffer.toString(StandardCharsets.UTF_8).contains("Digite um inteiro"), "menu rejeita texto e opção fora do intervalo");
        verificar(repositorio.gravacoes == 1, "sair pelo menu salva");
        RepositorioEspiao repoEof = new RepositorioEspiao();
        new MenuConsole(new SistemaEventos(repoEof), new Scanner(""), saida).executar();
        verificar(repoEof.gravacoes == 1, "fim de entrada tenta salvar");
        RepositorioEspiao repoData = new RepositorioEspiao();
        SistemaEventos dataSistema = new SistemaEventos(repoData);
        String entradas = "1\n2\n1\nOficina Java\n31/02/2030 19:00\n01/12/2035 19:00\n2\nSala 2\n0\n";
        new MenuConsole(dataSistema, new Scanner(entradas), saida).executar();
        verificar(dataSistema.listarEventos().size() == 1, "menu rejeita data impossível e aceita data válida");
    }

    /** Espião: conta acessos para provar que a regra do professor está sendo seguida. */
    private static final class RepositorioEspiao implements RepositorioDados {
        private int cargas;
        private int gravacoes;
        private boolean falhar;
        @Override public DadosSistema carregar() { cargas++; return new DadosSistema(); }
        @Override public void salvar(DadosSistema dados) throws IOException {
            if (falhar) throw new IOException("Falha fictícia");
            gravacoes++;
        }
        @Override public String toString() { return "Espião: cargas=" + cargas + ", gravações=" + gravacoes; }
        @Override public boolean equals(Object outro) { return this == outro; }
        @Override public int hashCode() { return System.identityHashCode(this); }
    }

    @Override public String toString() { return "TesteSistema: " + verificacoes + " verificações"; }
    @Override public boolean equals(Object outro) { return this == outro; }
    @Override public int hashCode() { return System.identityHashCode(this); }
}
