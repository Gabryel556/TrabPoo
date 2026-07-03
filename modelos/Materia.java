package modelos;

import java.util.ArrayList;
import java.util.List;

public class Materia {
    private int id;
    private String nome;
    private List<Topico> topicos;

    /**
     * Serve para inicializar uma nova matéria.
     */
    public Materia(int id, String nome) {
        this.id = id;
        this.nome = nome;
        this.topicos = new ArrayList<>();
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

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty())
            throw new IllegalArgumentException("O nome da matéria não pode ser vazio.");
        this.nome = nome.trim();
    }

    public List<Topico> getTopicos() {
        return topicos;
    }

    /**
     * Serve para adicionar um tópico à matéria e utiliza o método add da lista.
     */
    public void adicionarTopico(Topico topico) {
        this.topicos.add(topico);
    }

    /**
     * Serve para buscar um tópico específico e utiliza o método getId do tópico.
     */
    public Topico getTopico(int idTopico) {
        for (Topico t : topicos) {
            if (t.getId() == idTopico)
                return t;
        }
        return null;
    }

    /**
     * Serve para remover um tópico da matéria e utiliza o método getId do tópico.
     */
    public boolean removerTopico(int idTopico) {
        return topicos.removeIf(t -> t.getId() == idTopico);
    }

    /**
     * Serve para calcular a média de rendimento geral da matéria e utiliza os métodos getTotalQuestoes e getRendimento do tópico.
     */
    public double getRendimentoGeral() {
        if (topicos.isEmpty())
            return 0.0;
        double soma = 0;
        int count = 0;
        for (Topico t : topicos) {
            if (t.getTotalQuestoes() > 0) {
                soma += t.getRendimento();
                count++;
            }
        }
        return count == 0 ? 0.0 : soma / count;
    }

    /**
     * Serve para calcular a soma de todas as questões da matéria e utiliza o método getTotalQuestoes do tópico.
     */
    public int getTotalQuestoesGeral() {
        int total = 0;
        for (Topico t : topicos)
            total += t.getTotalQuestoes();
        return total;
    }

    /**
     * Serve para calcular a soma de todos os acertos da matéria e utiliza o método getAcertos do tópico.
     */
    public int getTotalAcertosGeral() {
        int total = 0;
        for (Topico t : topicos)
            total += t.getAcertos();
        return total;
    }

    /**
     * Serve para formatar os dados da matéria em texto e utiliza o método getRendimentoGeral.
     */
    @Override
    public String toString() {
        return String.format("Materia{id=%d, nome='%s', topicos=%d, rendimento=%.1f%%}",
                id, nome, topicos.size(), getRendimentoGeral());
    }
}