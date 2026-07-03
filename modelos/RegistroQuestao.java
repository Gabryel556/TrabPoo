package modelos;

public class RegistroQuestao {
    private String data;
    private int acertos;
    private int total;

    /**
     * Serve para inicializar um novo registro.
     */
    public RegistroQuestao(String data, int acertos, int total) {
        this.data = data;
        this.acertos = acertos;
        this.total = total;
    }

    public String getData() {
        return data;
    }

    public int getAcertos() {
        return acertos;
    }

    public int getTotal() {
        return total;
    }

    /**
     * Serve para calcular a porcentagem de acertos.
     */
    public double getRendimento() {
        if (total == 0)
            return 0.0;
        return ((double) acertos / total) * 100;
    }
}
