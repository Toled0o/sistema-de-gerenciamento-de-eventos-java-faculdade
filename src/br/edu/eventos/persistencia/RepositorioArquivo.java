package br.edu.eventos.persistencia;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Objects;
import br.edu.eventos.modelo.DadosSistema;

/** Única classe que lê/grava os objetos. Nenhuma regra de negócio consulta o arquivo. */
public class RepositorioArquivo implements RepositorioDados {
    private final Path caminho;

    public RepositorioArquivo(Path caminho) {
        this.caminho = Objects.requireNonNull(caminho).toAbsolutePath().normalize();
    }

    public Path getCaminho() { return caminho; }

    @Override
    public DadosSistema carregar() throws IOException {
        if (!Files.exists(caminho)) return new DadosSistema();
        if (Files.size(caminho) > 16 * 1024 * 1024)
            throw new IOException("Arquivo maior que o limite de 16 MB.");
        try (java.io.InputStream arquivoEntrada = Files.newInputStream(caminho);
                ObjectInputStream entrada = new ObjectInputStream(arquivoEntrada)) {
            // Bônus: só aceitamos tipos usados pelo projeto e limitamos o tamanho do grafo.
            entrada.setObjectInputFilter(info -> {
                if (info.depth() > 20 || info.references() > 100000 || info.arrayLength() > 100000)
                    return ObjectInputFilter.Status.REJECTED;
                Class<?> tipo = info.serialClass();
                if (tipo == null) return ObjectInputFilter.Status.UNDECIDED;
                while (tipo.isArray()) tipo = tipo.getComponentType();
                if (tipo.isPrimitive() || tipo == Object.class || tipo == String.class
                        || tipo == ArrayList.class || tipo.getName().startsWith("br.edu.eventos.modelo.")
                        || tipo.getName().equals("java.time.Ser")
                        || tipo.getName().equals("java.time.LocalDateTime"))
                    return ObjectInputFilter.Status.ALLOWED;
                return ObjectInputFilter.Status.REJECTED;
            });
            Object objeto = entrada.readObject();
            if (!(objeto instanceof DadosSistema))
                throw new IOException("O arquivo não contém dados deste sistema.");
            return (DadosSistema) objeto;
        } catch (ClassNotFoundException | RuntimeException erro) {
            throw new IOException("Não foi possível interpretar o arquivo de dados.", erro);
        }
    }

    @Override
    public void salvar(DadosSistema dados) throws IOException {
        Files.createDirectories(caminho.getParent());
        Path temporario = Files.createTempFile(caminho.getParent(), "eventos-", ".tmp");
        try {
            try (java.io.OutputStream arquivoSaida = Files.newOutputStream(temporario);
                    ObjectOutputStream saida = new ObjectOutputStream(arquivoSaida)) {
                saida.writeObject(dados);
            }
            // Primeiro finaliza a gravação; depois substitui o arquivo anterior.
            try {
                Files.move(temporario, caminho, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erro) {
                Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    @Override
    public String toString() { return "RepositorioArquivo: " + caminho; }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof RepositorioArquivo && caminho.equals(((RepositorioArquivo) outro).caminho);
    }

    @Override
    public int hashCode() { return caminho.hashCode(); }
}
