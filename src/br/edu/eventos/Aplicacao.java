package br.edu.eventos;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Scanner;
import br.edu.eventos.persistencia.RepositorioArquivo;
import br.edu.eventos.servico.SistemaEventos;
import br.edu.eventos.modelo.Evento;
import br.edu.eventos.modelo.Participante;
import br.edu.eventos.ui.MenuConsole;

/** Ponto de entrada: conecta persistência, serviço e interface; não contém o menu. */
public final class Aplicacao {
    private Aplicacao() { }

    public static void main(String[] args) {
        Path arquivo = Paths.get("dados", "eventos.dat").toAbsolutePath().normalize();
        boolean demonstracao = false;
        for (int indice = 0; indice < args.length; indice++) {
            if ("--dados".equals(args[indice]) && indice + 1 < args.length) arquivo = Paths.get(args[++indice]).toAbsolutePath().normalize();
            else if ("--demo".equals(args[indice])) demonstracao = true;
            else {
                System.out.println("Uso: java -jar sistema-eventos.jar [--dados arquivo.dat] [--demo]");
                System.out.println("--demo adiciona dados fictícios somente a uma base vazia.");
                if (!"--ajuda".equals(args[indice])) System.exit(2);
                return;
            }
        }
        try {
            Files.createDirectories(arquivo.getParent());
            // Duas sessões no mesmo arquivo poderiam sobrescrever o trabalho uma da outra.
            try (FileChannel canal = FileChannel.open(arquivo.resolveSibling(arquivo.getFileName() + ".lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                    FileLock trava = canal.tryLock()) {
                if (trava == null) throw new IOException("Este arquivo já está aberto por outra instância.");
                SistemaEventos sistema = new SistemaEventos(new RepositorioArquivo(arquivo));
                if (demonstracao) criarDemonstracao(sistema);
                System.out.println("Arquivo: " + arquivo);
                System.out.println("Dados carregados na memória. Use Salvar ou Salvar e sair para gravar.");
                Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
                new MenuConsole(sistema, entrada, System.out).executar();
            }
        } catch (IOException | RuntimeException erro) {
            System.err.println("Não foi possível continuar: " + erro.getMessage());
            System.err.println("Não apague o arquivo original. Confira permissões ou use --dados com outro caminho.");
            System.exit(1);
        }
    }

    /** Exemplo fictício e reproduzível. Não simula atividade real do grupo. */
    private static void criarDemonstracao(SistemaEventos sistema) throws IOException {
        if (!sistema.listarEventos().isEmpty() || !sistema.listarParticipantes().isEmpty()
                || !sistema.listarInscricoes().isEmpty())
            throw new IOException("--demo só pode ser usado com uma base vazia.");
        LocalDateTime data = LocalDateTime.now().plusDays(30).withHour(19).withMinute(0).withSecond(0).withNano(0);
        Evento evento = sistema.cadastrarEvento("Oficina de Java", data, 2, "Laboratório 2", false);
        sistema.cadastrarEvento("Palestra de tecnologia", data.plusDays(1), 30, "https://exemplo.com/sala", true);
        Participante ana = sistema.cadastrarParticipante("Ana Exemplo", "ana@example.com");
        sistema.cadastrarParticipante("Bruno Exemplo", "bruno@example.com");
        sistema.cadastrarParticipante("Carla Exemplo", "carla@example.com");
        sistema.inscrever(evento.getId(), ana.getId());
        sistema.salvar();
    }

    @Override
    public String toString() { return "Aplicacao de eventos e inscrições"; }

    @Override
    public boolean equals(Object outro) { return this == outro; }

    @Override
    public int hashCode() { return System.identityHashCode(this); }
}
