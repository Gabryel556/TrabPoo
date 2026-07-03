package modelos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Topico {
    private int id;
    private String nome;
    private boolean concluido;
    private int acertos;
    private int totalQuestoes;
    private List<RegistroQuestao> historico = new ArrayList<>();

    /**
     * Serve para inicializar um novo tópico.
     */
    public Topico(int id, String nome) {
        this.id = id;
        this.nome = nome;
        this.concluido = false;
        this.acertos = 0;
        this.totalQuestoes = 0;
    }

    /**
     * Serve para inicializar um tópico com todos os dados.
     */
    public Topico(int id, String nome, boolean concluido, int acertos, int totalQuestoes) {
        this.id = id;
        this.nome = nome;
        this.concluido = concluido;
        this.acertos = acertos;
        this.totalQuestoes = totalQuestoes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public void setConcluido(boolean concluido) {
        this.concluido = concluido;
    }

    public int getAcertos() {
        return acertos;
    }

    public int getTotalQuestoes() {
        return totalQuestoes;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty())
            throw new IllegalArgumentException("O nome do tópico não pode ser vazio.");
        this.nome = nome.trim();
    }

    public List<RegistroQuestao> getHistorico() {
        return historico;
    }

    /**
     * Serve para adicionar um registro ao histórico e utiliza o método add da lista.
     */
    public void adicionarHistorico(RegistroQuestao rq) {
        historico.add(rq);
    }

    /**
     * Serve para computar novas questões resolvidas no histórico e utiliza o método format de LocalDateTime.
     */
    public void registrarQuestoes(int acertos, int totalQuestoes) {
        if (acertos < 0 || totalQuestoes < 0)
            throw new IllegalArgumentException("Valores não podem ser negativos.");
        if (acertos > totalQuestoes)
            throw new IllegalArgumentException("Acertos não pode ser maior que o total de questões.");
        this.acertos += acertos;
        this.totalQuestoes += totalQuestoes;
        
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        this.historico.add(new RegistroQuestao(data, acertos, totalQuestoes));
    }

    /**
     * Serve para zerar o progresso do tópico e utiliza o método clear da lista.
     */
    public void resetarProgresso() {
        this.acertos = 0;
        this.totalQuestoes = 0;
        this.concluido = false;
        this.historico.clear();
    }

    /**
     * Serve para calcular a porcentagem de rendimento do tópico.
     */
    public double getRendimento() {
        if (totalQuestoes == 0)
            return 0.0;
        return ((double) acertos / totalQuestoes) * 100;
    }

    /**
     * Serve para formatar os dados do tópico em texto e utiliza o método getRendimento.
     */
    @Override
    public String toString() {
        return String.format("Topico{id=%d, nome='%s', acertos=%d, total=%d, rendimento=%.1f%%}",
                id, nome, acertos, totalQuestoes, getRendimento());
    }
}