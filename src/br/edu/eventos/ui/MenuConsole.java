package br.edu.eventos.ui;

import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.NoSuchElementException;
import java.util.Scanner;
import br.edu.eventos.modelo.*;
import br.edu.eventos.servico.*;

/** Interface de terminal: lê entradas, mostra mensagens e chama o serviço. Não abre arquivos. */
public class MenuConsole {
    private final SistemaEventos sistema;
    private final Scanner entrada;
    private final PrintStream saida;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    public MenuConsole(SistemaEventos sistema, Scanner entrada, PrintStream saida) {
        this.sistema = sistema;
        this.entrada = entrada;
        this.saida = saida;
    }

    public void executar() throws IOException {
        boolean continuar = true;
        try {
            while (continuar) {
                saida.println("\n=== SISTEMA DE EVENTOS E INSCRIÇÕES ===");
                saida.println("1 - Eventos\n2 - Participantes\n3 - Inscrições e relatório\n4 - Salvar\n0 - Salvar e sair");
                saida.println(sistema.isAlterado() ? "[Há alterações apenas na memória]" : "[Dados salvos]");
                try {
                    switch (inteiro("Opção: ", 0, 4)) {
                        case 1: menuEventos(); break;
                        case 2: menuParticipantes(); break;
                        case 3: menuInscricoes(); break;
                        case 4: salvar(); break;
                        case 0: salvar(); continuar = false; break;
                        default: break;
                    }
                } catch (RegraNegocioException erro) {
                    saida.println("Não foi possível: " + erro.getMessage());
                } catch (IOException erro) {
                    saida.println("Falha ao salvar: " + erro.getMessage());
                    saida.println("Os dados continuam na memória. Corrija o problema e tente salvar novamente.");
                }
            }
        } catch (NoSuchElementException fimEntrada) {
            // Ctrl+Z/EOF: tenta salvar; uma falha é propagada, nunca anunciada como sucesso.
            sistema.salvar();
            saida.println("\nEntrada encerrada. Dados salvos.");
        }
    }

    private void menuEventos() {
        saida.println("\nEVENTOS: 1 Listar | 2 Cadastrar | 3 Editar | 4 Remover | 5 Buscar | 0 Voltar");
        int opcao = inteiro("Opção: ", 0, 5);
        if (opcao == 1) {
            if (sistema.listarEventos().isEmpty()) saida.println("Nenhum evento cadastrado.");
            for (Evento evento : sistema.listarEventos())
                saida.println(evento + " | vagas: " + sistema.vagasDisponiveis(evento.getId()));
        } else if (opcao == 2 || opcao == 3) {
            int id = 0;
            boolean online;
            if (opcao == 2) online = inteiro("Tipo: 1 Presencial | 2 Online: ", 1, 2) == 2;
            else {
                id = inteiro("Id do evento: ", 1, Integer.MAX_VALUE);
                online = sistema.buscarEvento(id) instanceof EventoOnline;
            }
            String titulo = texto("Título: ");
            LocalDateTime data = dataHora();
            int capacidade = inteiro("Capacidade (1 a 10000): ", 1, 10000);
            String local = texto(online ? "Link HTTPS: " : "Local: ");
            if (opcao == 2) saida.println("Criado na memória: " + sistema.cadastrarEvento(titulo, data, capacidade, local, online));
            else {
                sistema.editarEvento(id, titulo, data, capacidade, local);
                saida.println("Evento atualizado na memória.");
            }
        } else if (opcao == 4) {
            int id = inteiro("Id do evento: ", 1, Integer.MAX_VALUE);
            saida.println(sistema.buscarEvento(id));
            if (confirmar()) { sistema.removerEvento(id); saida.println("Evento removido da memória."); }
        } else if (opcao == 5) {
            String busca = texto("Parte do título: ").toLowerCase(java.util.Locale.ROOT);
            int encontrados = 0;
            for (Evento evento : sistema.listarEventos())
                if (evento.getTitulo().toLowerCase(java.util.Locale.ROOT).contains(busca)) {
                    saida.println(evento);
                    encontrados++;
                }
            saida.println(encontrados + " evento(s) encontrado(s).");
        }
    }

    private void menuParticipantes() {
        saida.println("\nPARTICIPANTES: 1 Listar | 2 Cadastrar | 3 Editar | 4 Remover | 0 Voltar");
        int opcao = inteiro("Opção: ", 0, 4);
        if (opcao == 1) {
            if (sistema.listarParticipantes().isEmpty()) saida.println("Nenhum participante cadastrado.");
            for (Participante participante : sistema.listarParticipantes()) saida.println(participante);
        } else if (opcao == 2) {
            String nome = texto("Nome: ");
            String email = texto("E-mail: ");
            saida.println("Criado na memória: " + sistema.cadastrarParticipante(nome, email));
        } else if (opcao == 3) {
            int id = inteiro("Id do participante: ", 1, Integer.MAX_VALUE);
            saida.println(sistema.buscarParticipante(id));
            String nome = texto("Novo nome: ");
            String email = texto("Novo e-mail: ");
            sistema.editarParticipante(id, nome, email);
            saida.println("Participante atualizado na memória.");
        } else if (opcao == 4) {
            int id = inteiro("Id do participante: ", 1, Integer.MAX_VALUE);
            saida.println(sistema.buscarParticipante(id));
            if (confirmar()) { sistema.removerParticipante(id); saida.println("Participante removido da memória."); }
        }
    }

    private void menuInscricoes() {
        saida.println("\nINSCRIÇÕES: 1 Inscrever | 2 Listar histórico | 3 Cancelar | 4 Relatório do evento | 0 Voltar");
        int opcao = inteiro("Opção: ", 0, 4);
        if (opcao == 1) {
            int eventoId = inteiro("Id do evento: ", 1, Integer.MAX_VALUE);
            int participanteId = inteiro("Id do participante: ", 1, Integer.MAX_VALUE);
            saida.println("Criada na memória: " + sistema.inscrever(eventoId, participanteId));
        } else if (opcao == 2) {
            if (sistema.listarInscricoes().isEmpty()) saida.println("Nenhuma inscrição.");
            for (Inscricao inscricao : sistema.listarInscricoes())
                saida.println(inscricao + " | " + sistema.buscarEvento(inscricao.getEventoId()).getTitulo()
                        + " | " + sistema.buscarParticipante(inscricao.getParticipanteId()).getNome());
        } else if (opcao == 3) {
            int id = inteiro("Id da inscrição: ", 1, Integer.MAX_VALUE);
            if (confirmar()) { sistema.cancelarInscricao(id); saida.println("Cancelada. A vaga foi liberada na memória."); }
        } else if (opcao == 4) {
            int id = inteiro("Id do evento: ", 1, Integer.MAX_VALUE);
            Evento evento = sistema.buscarEvento(id);
            saida.println("\nRELATÓRIO: " + evento);
            saida.println("Ativas: " + sistema.totalAtivas(id) + " | Vagas: " + sistema.vagasDisponiveis(id));
            for (Inscricao inscricao : sistema.listarInscricoes())
                if (inscricao.getEventoId() == id && inscricao.isAtiva())
                    saida.println(" - " + sistema.buscarParticipante(inscricao.getParticipanteId()));
        }
    }

    private void salvar() throws IOException {
        sistema.salvar();
        saida.println("Dados salvos em arquivo. Até a próxima alteração, memória e arquivo estão sincronizados.");
    }

    private String texto(String mensagem) {
        while (true) {
            saida.print(mensagem);
            String valor = entrada.nextLine().trim();
            if (!valor.isEmpty()) return valor;
            saida.println("Este campo não pode ficar vazio.");
        }
    }

    private int inteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            String valor = texto(mensagem);
            try {
                int numero = Integer.parseInt(valor);
                if (numero >= minimo && numero <= maximo) return numero;
            } catch (NumberFormatException erro) {
                // A mensagem abaixo atende tanto formato inválido quanto número fora do intervalo.
            }
            saida.println("Digite um inteiro entre " + minimo + " e " + maximo + ".");
        }
    }

    private LocalDateTime dataHora() {
        while (true) {
            try { return LocalDateTime.parse(texto("Data e hora (dd/MM/aaaa HH:mm): "), FORMATO); }
            catch (DateTimeParseException erro) { saida.println("Data inválida. Exemplo: 30/11/2030 19:00."); }
        }
    }

    private boolean confirmar() { return "S".equalsIgnoreCase(texto("Confirma? Digite S para confirmar: ")); }

    @Override
    public String toString() { return "MenuConsole do " + sistema; }

    @Override
    public boolean equals(Object outro) { return this == outro; }

    @Override
    public int hashCode() { return System.identityHashCode(this); }
}
