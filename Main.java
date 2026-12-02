// PARTE 1 DO TRABALHO SEM INTERFACE E BANCO DE DADOS
// PARTE 1 DO TRABALHO SEM INTERFACE E BANCO DE DADOS
// PARTE 1 DO TRABALHO SEM INTERFACE E BANCO DE DADOS

package POO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Tarefa> tarefas = new ArrayList<>();

    // Formato estrito: rejeita datas que não existem, como 31/02/2026
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        boolean executando = true;

        while (executando) {
            exibirMenu();
            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1":
                    cadastrarTarefa();
                    break;
                case "2":
                    listarTarefas();
                    break;
                case "3":
                    editarTarefa();
                    break;
                case "4":
                    deletarTarefa();
                    break;
                case "5":
                    System.out.println("\nSaindo do TaskTracker. Até logo!");
                    executando = false;
                    break;
                default:
                    System.out.println("\nOpção inválida. Tente novamente.");
            }
        }
        scanner.close();
    }

    // ---------------------------------------------------------------
    // MENU
    // ---------------------------------------------------------------

    private static void exibirMenu() {
        System.out.println("\n--- Menu TaskTracker (Java POO) ---");
        System.out.println("1. Cadastrar nova tarefa");
        System.out.println("2. Visualizar tarefas cadastradas");
        System.out.println("3. Editar tarefa");
        System.out.println("4. Deletar tarefa");
        System.out.println("5. Sair da aplicação");
        System.out.print("Escolha uma opção: ");
    }

    // ---------------------------------------------------------------
    // OPERAÇÕES DO CRUD
    // ---------------------------------------------------------------

    private static void cadastrarTarefa() {
        System.out.println("\n--- Cadastrar Nova Tarefa ---");

        String titulo = lerTitulo();

        System.out.print("Descrição da tarefa (opcional): ");
        String descricao = scanner.nextLine().trim();

        String prioridade = lerPrioridade("Prioridade (Alta, Média ou Baixa): ", false);
        String dataLimite = lerData("Data limite (Ex: DD/MM/AAAA): ", false);

        tarefas.add(new Tarefa(titulo, descricao, prioridade, dataLimite));
        System.out.println("\nMensagem de confirmação: Tarefa cadastrada com sucesso!");
    }

    private static void listarTarefas() {
        System.out.println("\n--- Tarefas Cadastradas ---");

        if (tarefas.isEmpty()) {
            System.out.println("Aviso de lista vazia: Nenhuma tarefa foi cadastrada ainda.");
            return;
        }

        exibirLista();
    }

    private static void editarTarefa() {
        System.out.println("\n--- Editar Tarefa ---");

        int posicao = escolherTarefa("editar");
        if (posicao == -1) {
            return;
        }

        Tarefa tarefa = tarefas.get(posicao);

        System.out.println("\nEditando a tarefa: " + tarefa.getTitulo());
        System.out.println("Pressione ENTER para manter o valor atual.");

        System.out.print("Novo título [" + tarefa.getTitulo() + "]: ");
        String novoTitulo = scanner.nextLine().trim();
        if (!novoTitulo.isEmpty()) {
            tarefa.setTitulo(novoTitulo);
        }

        System.out.print("Nova descrição [" + tarefa.getDescricao() + "]: ");
        String novaDescricao = scanner.nextLine().trim();
        if (!novaDescricao.isEmpty()) {
            tarefa.setDescricao(novaDescricao);
        }

        String novaPrioridade = lerPrioridade(
                "Nova prioridade (Alta, Média, Baixa) [" + tarefa.getPrioridade() + "]: ", true);
        if (!novaPrioridade.isEmpty()) {
            tarefa.setPrioridade(novaPrioridade);
        }

        String novaData = lerData("Nova data limite [" + tarefa.getDataLimite() + "]: ", true);
        if (!novaData.isEmpty()) {
            tarefa.setDataLimite(novaData);
        }

        String novoStatus = lerStatus(
                "Novo status (Pendente / Concluída) [" + tarefa.getStatus() + "]: ", true);
        if (!novoStatus.isEmpty()) {
            tarefa.setStatus(novoStatus);
        }

        System.out.println("\nMensagem: Tarefa atualizada com sucesso!");
    }

    private static void deletarTarefa() {
        System.out.println("\n--- Deletar Tarefa ---");

        int posicao = escolherTarefa("deletar");
        if (posicao == -1) {
            return;
        }

        tarefas.remove(posicao);
        System.out.println("\nMensagem: Tarefa deletada com sucesso!");
    }

    // ---------------------------------------------------------------
    // FUNÇÕES AUXILIARES
    // ---------------------------------------------------------------

    private static void exibirLista() {
        for (int i = 0; i < tarefas.size(); i++) {
            tarefas.get(i).exibirDetalhes(i + 1);
        }
    }

    // Mostra a lista, pede o número e devolve a posição na lista (ou -1 se algo deu errado)
    private static int escolherTarefa(String acao) {
        if (tarefas.isEmpty()) {
            System.out.println("Aviso: Nenhuma tarefa cadastrada para " + acao + ".");
            return -1;
        }

        exibirLista();
        System.out.print("\nDigite o número da tarefa que deseja " + acao + ": ");

        try {
            int numero = Integer.parseInt(scanner.nextLine().trim());
            if (numero >= 1 && numero <= tarefas.size()) {
                return numero - 1;
            }
            System.out.println("Erro: Número de tarefa inválido.");
        } catch (NumberFormatException e) {
            System.out.println("Erro: Digite um número válido.");
        }
        return -1;
    }

    private static String lerTitulo() {
        while (true) {
            System.out.print("Título da tarefa: ");
            String titulo = scanner.nextLine().trim();
            if (!titulo.isEmpty()) {
                return titulo;
            }
            System.out.println("Erro: O título não pode estar vazio. Digite novamente.");
        }
    }

    // Se permitirVazio for true, ENTER devolve "" (manter valor atual na edição)
    private static String lerPrioridade(String mensagem, boolean permitirVazio) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();

            if (entrada.isEmpty() && permitirVazio) {
                return "";
            }

            String prioridade = normalizarPrioridade(entrada);
            if (prioridade != null) {
                return prioridade;
            }
            System.out.println("Erro: Prioridade inválida. Escolha entre Alta, Média ou Baixa.");
        }
    }

    private static String lerStatus(String mensagem, boolean permitirVazio) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();

            if (entrada.isEmpty() && permitirVazio) {
                return "";
            }

            String status = normalizarStatus(entrada);
            if (status != null) {
                return status;
            }
            System.out.println("Erro: Status inválido. Escolha entre Pendente ou Concluída.");
        }
    }

    private static String lerData(String mensagem, boolean permitirVazio) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();

            if (entrada.isEmpty() && permitirVazio) {
                return "";
            }

            if (dataValida(entrada)) {
                return entrada;
            }
            System.out.println("Erro: Data inválida. Use o formato DD/MM/AAAA (Ex: 15/11/2026).");
        }
    }

    // Devolve o texto padronizado ou null se não for uma prioridade válida
    private static String normalizarPrioridade(String texto) {
        String t = texto.toLowerCase();
        if (t.equals("alta")) {
            return "Alta";
        } else if (t.equals("média") || t.equals("media")) {
            return "Média";
        } else if (t.equals("baixa")) {
            return "Baixa";
        }
        return null;
    }

    private static String normalizarStatus(String texto) {
        String t = texto.toLowerCase();
        if (t.equals("pendente")) {
            return "Pendente";
        } else if (t.equals("concluída") || t.equals("concluida")) {
            return "Concluída";
        }
        return null;
    }

    private static boolean dataValida(String texto) {
        try {
            LocalDate.parse(texto, FORMATO_DATA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
