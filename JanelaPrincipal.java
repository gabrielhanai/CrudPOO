package POO;

import POO.persistencia.ArquivoTarefas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class JanelaPrincipal extends JFrame {

    // Formato estrito: rejeita datas que não existem, como 31/02/2026
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String[] PRIORIDADES = {"Alta", "Média", "Baixa"};
    private static final String STATUS_PENDENTE = "Pendente";
    private static final String STATUS_CONCLUIDA = "Concluída";

    // Arquivo onde as tarefas ficam salvas
    private final ArquivoTarefas arquivo = new ArquivoTarefas("tarefas.txt");

    // Lista de tarefas em memória (espelho do arquivo)
    private final List<Tarefa> tarefas = new ArrayList<>();

    // Widgets do formulário
    private final JTextField campoTitulo = new JTextField(30);
    private final JTextArea campoDescricao = new JTextArea(3, 30);
    private final JComboBox<String> comboPrioridade = new JComboBox<>(PRIORIDADES);
    private final JTextField campoData = new JTextField(10);
    private final JCheckBox checkConcluida = new JCheckBox("Concluída");

    // Botões
    private final JButton botaoAdicionar = new JButton("Adicionar");
    private final JButton botaoAtualizar = new JButton("Atualizar");
    private final JButton botaoRemover = new JButton("Remover");
    private final JButton botaoLimpar = new JButton("Limpar");

    // Tabela
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new String[]{"#", "Título", "Prioridade", "Data limite", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public JanelaPrincipal() {
        super("TaskTracker - Gerenciador de Tarefas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);

        configurarEventos();
        carregarTarefas();
        atualizarBotoes();

        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setMinimumSize(new Dimension(700, 550));
        pack();
        setLocationRelativeTo(null); // centraliza na tela
    }

    // ---------------------------------------------------------------
    // MONTAGEM DA TELA
    // ---------------------------------------------------------------

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados da tarefa"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(campoDescricao);

        // Linha 0: título
        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        painel.add(campoTitulo, gbc);

        // Linha 1: descrição
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        painel.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        painel.add(scrollDescricao, gbc);

        // Linha 2: prioridade
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        painel.add(new JLabel("Prioridade:"), gbc);
        gbc.gridx = 1;
        painel.add(comboPrioridade, gbc);

        // Linha 3: data limite
        gbc.gridx = 0; gbc.gridy = 3;
        painel.add(new JLabel("Data limite:"), gbc);
        gbc.gridx = 1;
        JPanel linhaData = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linhaData.add(campoData);
        linhaData.add(Box.createHorizontalStrut(8));
        linhaData.add(new JLabel("(DD/MM/AAAA)"));
        painel.add(linhaData, gbc);

        // Linha 4: status (checkbox)
        gbc.gridx = 0; gbc.gridy = 4;
        painel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        painel.add(checkConcluida, gbc);

        // Linha 5: botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        painelBotoes.add(botaoAdicionar);
        painelBotoes.add(botaoAtualizar);
        painelBotoes.add(botaoRemover);
        painelBotoes.add(botaoLimpar);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        painel.add(painelBotoes, gbc);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setMaxWidth(40);
        tabela.getColumnModel().getColumn(2).setMaxWidth(100);
        tabela.getColumnModel().getColumn(3).setMaxWidth(110);
        tabela.getColumnModel().getColumn(4).setMaxWidth(100);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder("Tarefas cadastradas"));
        scroll.setPreferredSize(new Dimension(700, 250));
        return scroll;
    }

    // ---------------------------------------------------------------
    // EVENTOS
    // ---------------------------------------------------------------

    private void configurarEventos() {
        botaoAdicionar.addActionListener(e -> adicionarTarefa());
        botaoAtualizar.addActionListener(e -> atualizarTarefa());
        botaoRemover.addActionListener(e -> removerTarefa());
        botaoLimpar.addActionListener(e -> limparFormulario());

        // Ao clicar numa linha da tabela, o formulário é preenchido com a tarefa
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int linha = tabela.getSelectedRow();
            if (linha >= 0) {
                preencherFormulario(tarefas.get(linha));
            }
            atualizarBotoes();
        });
    }

    // ---------------------------------------------------------------
    // OPERAÇÕES DO CRUD
    // ---------------------------------------------------------------

    private void adicionarTarefa() {
        if (!formularioValido()) {
            return;
        }

        Tarefa tarefa = new Tarefa(
                campoTitulo.getText().trim(),
                campoDescricao.getText().trim(),
                (String) comboPrioridade.getSelectedItem(),
                campoData.getText().trim());
        tarefa.setStatus(statusSelecionado());

        tarefas.add(tarefa);
        salvarTarefas();
        atualizarTabela();
        limparFormulario();
        mostrarInfo("Tarefa cadastrada com sucesso!\nArquivo: " + arquivo.getCaminhoAbsoluto());
    }

    private void atualizarTarefa() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione uma tarefa na tabela para atualizar.");
            return;
        }
        if (!formularioValido()) {
            return;
        }

        Tarefa tarefa = tarefas.get(linha);
        tarefa.setTitulo(campoTitulo.getText().trim());
        tarefa.setDescricao(campoDescricao.getText().trim());
        tarefa.setPrioridade((String) comboPrioridade.getSelectedItem());
        tarefa.setDataLimite(campoData.getText().trim());
        tarefa.setStatus(statusSelecionado());

        salvarTarefas();
        atualizarTabela();
        limparFormulario();
        mostrarInfo("Tarefa atualizada com sucesso!");
    }

    private void removerTarefa() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione uma tarefa na tabela para remover.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja realmente remover a tarefa \"" + tarefas.get(linha).getTitulo() + "\"?",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
            tarefas.remove(linha);
            salvarTarefas();
            atualizarTabela();
            limparFormulario();
        }
    }

    // ---------------------------------------------------------------
    // FUNÇÕES AUXILIARES
    // ---------------------------------------------------------------

    private boolean formularioValido() {
        if (campoTitulo.getText().trim().isEmpty()) {
            mostrarErro("O título não pode estar vazio.");
            campoTitulo.requestFocus();
            return false;
        }
        if (!dataValida(campoData.getText().trim())) {
            mostrarErro("Data inválida. Use o formato DD/MM/AAAA (Ex: 15/11/2026).");
            campoData.requestFocus();
            return false;
        }
        return true;
    }

    private boolean dataValida(String texto) {
        try {
            LocalDate.parse(texto, FORMATO_DATA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private String statusSelecionado() {
        return checkConcluida.isSelected() ? STATUS_CONCLUIDA : STATUS_PENDENTE;
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (int i = 0; i < tarefas.size(); i++) {
            Tarefa t = tarefas.get(i);
            modeloTabela.addRow(new Object[]{
                    i + 1, t.getTitulo(), t.getPrioridade(), t.getDataLimite(), t.getStatus()
            });
        }
        atualizarBotoes();
    }

    private void preencherFormulario(Tarefa t) {
        campoTitulo.setText(t.getTitulo());
        campoDescricao.setText(t.getDescricao());
        comboPrioridade.setSelectedItem(t.getPrioridade());
        campoData.setText(t.getDataLimite());
        checkConcluida.setSelected(STATUS_CONCLUIDA.equals(t.getStatus()));
    }

    private void limparFormulario() {
        campoTitulo.setText("");
        campoDescricao.setText("");
        comboPrioridade.setSelectedIndex(0);
        campoData.setText("");
        checkConcluida.setSelected(false);
        tabela.clearSelection();
        campoTitulo.requestFocus();
    }

    // Atualizar e Remover só ficam ativos quando há uma linha selecionada
    private void atualizarBotoes() {
        boolean temSelecao = tabela.getSelectedRow() >= 0;
        botaoAtualizar.setEnabled(temSelecao);
        botaoRemover.setEnabled(temSelecao);
        botaoAdicionar.setEnabled(!temSelecao);
    }

    // Lê as tarefas do arquivo ao abrir a janela
    private void carregarTarefas() {
        try {
            tarefas.addAll(arquivo.carregar());
            atualizarTabela();
        } catch (IOException e) {
            mostrarErro("Não foi possível ler o arquivo de tarefas: " + e.getMessage());
        }
    }

    // Grava todas as tarefas no arquivo (chamado após adicionar, atualizar ou remover)
    private void salvarTarefas() {
        try {
            arquivo.salvar(tarefas);
        } catch (IOException e) {
            mostrarErro("Não foi possível salvar o arquivo de tarefas: " + e.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}