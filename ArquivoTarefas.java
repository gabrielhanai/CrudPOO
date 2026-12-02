package POO.persistencia;

import POO.Tarefa;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Salva e carrega as tarefas em um arquivo .txt.
 *
 * Formato: uma tarefa por linha, com os campos separados por "|":
 *   titulo|descricao|prioridade|dataLimite|status
 *
 * Caracteres especiais dentro dos textos são "escapados" para não quebrar o formato:
 *   "|" vira "\|", "\" vira "\\" e quebra de linha vira "\n".
 */
public class ArquivoTarefas {

    private static final char SEPARADOR = '|';

    private final Path caminho;

    public ArquivoTarefas(String nomeArquivo) {
        this.caminho = Paths.get(nomeArquivo);
    }

        // Caminho completo do arquivo (útil para saber onde ele está sendo gravado)
    public String getCaminhoAbsoluto() {
        return caminho.toAbsolutePath().toString();
    }
    // Lê o arquivo e devolve a lista de tarefas (lista vazia se o arquivo ainda não existe)
    public List<Tarefa> carregar() throws IOException {
        List<Tarefa> tarefas = new ArrayList<>();

        if (!Files.exists(caminho)) {
            return tarefas;
        }

        for (String linha : Files.readAllLines(caminho, StandardCharsets.UTF_8)) {
            linha = linha.replace("\uFEFF", ""); // remove BOM, caso o arquivo tenha sido editado no Bloco de Notas
            if (linha.trim().isEmpty()) {
                continue;
            }

            List<String> campos = separarCampos(linha);
            if (campos.size() != 5) {
                continue; // linha inválida: ignora
            }

            Tarefa tarefa = new Tarefa(campos.get(0), campos.get(1), campos.get(2), campos.get(3));
            tarefa.setStatus(campos.get(4));
            tarefas.add(tarefa);
        }
        return tarefas;
    }

    // Grava a lista completa de tarefas no arquivo (sobrescreve o conteúdo anterior)
    public void salvar(List<Tarefa> tarefas) throws IOException {
        List<String> linhas = new ArrayList<>();

        for (Tarefa t : tarefas) {
            linhas.add(escapar(t.getTitulo()) + SEPARADOR
                    + escapar(t.getDescricao()) + SEPARADOR
                    + escapar(t.getPrioridade()) + SEPARADOR
                    + escapar(t.getDataLimite()) + SEPARADOR
                    + escapar(t.getStatus()));
        }

        Files.write(caminho, linhas, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------
    // FUNÇÕES AUXILIARES
    // ---------------------------------------------------------------

    private String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            if (c == '\\') {
                sb.append("\\\\");
            } else if (c == SEPARADOR) {
                sb.append("\\|");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c != '\r') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // Divide a linha nos "|" que não foram escapados e desfaz o escape dos textos
    private List<String> separarCampos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();

        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);

            if (c == '\\' && i + 1 < linha.length()) {
                i++;
                char proximo = linha.charAt(i);
                atual.append(proximo == 'n' ? '\n' : proximo);
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual = new StringBuilder();
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        return campos;
    }
}