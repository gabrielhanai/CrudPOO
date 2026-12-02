package POO;

public class Tarefa {
    private String titulo;
    private String descricao;
    private String prioridade;
    private String dataLimite;
    private String status;

    public Tarefa(String titulo, String descricao, String prioridade, String dataLimite) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.dataLimite = dataLimite;
        this.status = "Pendente";
    }

    // Getters e Setters
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getPrioridade() { return prioridade; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }

    public String getDataLimite() { return dataLimite; }
    public void setDataLimite(String dataLimite) { this.dataLimite = dataLimite; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void exibirDetalhes(int indice) {
        System.out.println(indice + ". [" + status + "] " + titulo + " | Prioridade: " + prioridade + " | Data: " + dataLimite);
        if (descricao != null && !descricao.isEmpty()) {
            System.out.println("   Detalhes: " + descricao);
        }
    }
}
