# CrudPOO

GRUPO: Gabriel Almeida Hanai, Matheus Monteiro

NOME DA APLICAÇÃO
TaskTracker - Gerenciador de Tarefas (Java POO + GUI)


DESCRIÇÃO DAS FUNCIONALIDADES
Sistema CRUD de tarefas com interface gráfica (Java Swing) e
dados salvos em arquivo de texto.

Cada tarefa tem: título (obrigatório), descrição, prioridade
(dropdown: Alta, Média, Baixa), data limite (DD/MM/AAAA) e
status (checkbox: Concluída).

- Adicionar: cadastra uma nova tarefa.
- Listar: todas as tarefas aparecem na tabela.
- Atualizar: clique em uma tarefa da tabela, edite os dados no
  formulário e clique em "Atualizar".
- Remover: selecione uma tarefa e clique em "Remover" (pede
  confirmação).
- Limpar: esvazia o formulário.
- Validação: título não pode ser vazio e a data deve existir
  (ex.: 31/02/2026 é rejeitada).
- Persistência: as tarefas são salvas automaticamente em
  "tarefas.txt" (uma por linha, campos separados por "|") e
  carregadas ao abrir o programa.


COMO EXECUTAR O PROJETO
Requisito: JDK 17 ou superior (confira com: javac -version).
Os arquivos devem estar assim:
  src/POO/ Main.java, MainGUI.java, JanelaPrincipal.java,
           Tarefa.java
  src/POO/persistencia/ ArquivoTarefas.java

No VS Code:
  1. Abra a pasta do projeto (File > Open Folder).
  2. Abra o arquivo MainGUI.java.
  3. Clique em "Run" (acima do main) ou aperte F5.

Pelo terminal (dentro da pasta "src"):
  1. javac POO/*.java POO/persistencia/*.java
  2. java POO.MainGUI

(Main.java é a versão de console da Parte 1: java POO.Main)
