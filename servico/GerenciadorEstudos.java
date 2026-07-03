package servico;

import modelos.Materia;
import modelos.RegistroQuestao;
import modelos.Topico;

import java.io.*;
import java.nio.file.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class GerenciadorEstudos {
    private final Map<Integer, Materia> edital;
    private final Path arquivoDados;
    private int proximoIdMateria = 1;
    private int proximoIdTopico = 1;

    /**
     * Serve para inicializar o gerenciador e carregar dados e utiliza o método carregarDados.
     */
    public GerenciadorEstudos(String caminhoArquivo) throws IOException {
        this.arquivoDados = Paths.get(caminhoArquivo);
        this.edital = new LinkedHashMap<>();
        carregarDados();
    }

    public Map<Integer, Materia> getEdital() {
        return edital;
    }

    public int getProximoIdMateria() {
        return proximoIdMateria;
    }

    public int getProximoIdTopico() {
        return proximoIdTopico;
    }

    /**
     * Serve para adicionar uma nova matéria ao edital e utiliza o método getNome da matéria.
     */
    public void adicionarMateria(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da matéria não pode ser vazio.");
        }
        String nomeTrimmed = nome.trim();
        for (Materia m : edital.values()) {
            if (m.getNome().equalsIgnoreCase(nomeTrimmed)) {
                throw new IllegalArgumentException("Já existe uma matéria com o nome '" + nomeTrimmed + "'.");
            }
        }
        edital.put(proximoIdMateria, new Materia(proximoIdMateria, nomeTrimmed));
        proximoIdMateria++;
    }

    /**
     * Serve para adicionar um novo tópico a uma matéria e utiliza o método adicionarTopico da matéria.
     */
    public void adicionarTopico(int idMateria, String nomeTopico) {
        Materia mat = edital.get(idMateria);
        if (mat == null)
            throw new IllegalArgumentException("Matéria não encontrada.");
        if (nomeTopico == null || nomeTopico.trim().isEmpty())
            throw new IllegalArgumentException("Nome inválido.");

        mat.adicionarTopico(new Topico(proximoIdTopico, nomeTopico.trim()));
        proximoIdTopico++;
    }

    /**
     * Serve para excluir uma matéria do edital e utiliza o método reorganizarIds.
     */
    public boolean excluirMateria(int id) {
        if (edital.remove(id) != null) {
            reorganizarIds();
            return true;
        }
        return false;
    }

    /**
     * Serve para excluir um tópico de uma matéria e utiliza os métodos removerTopico da matéria e reorganizarIds.
     */
    public boolean excluirTopico(int idMateria, int idTopico) {
        Materia mat = edital.get(idMateria);
        if (mat != null && mat.removerTopico(idTopico)) {
            reorganizarIds();
            return true;
        }
        return false;
    }

    /**
     * Serve para buscar uma matéria pelo seu nome e utiliza o método getNome da matéria.
     */
    public Materia buscarMateriaPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty())
            return null;
        String busca = nome.trim().toLowerCase();
        for (Materia m : edital.values()) {
            if (m.getNome().toLowerCase().contains(busca))
                return m;
        }
        return null;
    }

    /**
     * Serve para gerar um texto com o resumo do desempenho e utiliza os métodos getRendimentoGeral, getTotalAcertosGeral e getTotalQuestoesGeral da matéria.
     */
    public String getResumoGeral() {
        if (edital.isEmpty())
            return "Nenhuma matéria cadastrada.";

        StringBuilder sb = new StringBuilder();
        sb.append("=== Resumo Geral ===").append(System.lineSeparator());
        int totalQuestoes = 0;
        int totalAcertos = 0;

        for (Materia mat : edital.values()) {
            sb.append(String.format("[%d] %s — Rendimento: %.1f%% (%d/%d questões)",
                    mat.getId(), mat.getNome(), mat.getRendimentoGeral(),
                    mat.getTotalAcertosGeral(), mat.getTotalQuestoesGeral()));
            sb.append(System.lineSeparator());
            totalQuestoes += mat.getTotalQuestoesGeral();
            totalAcertos += mat.getTotalAcertosGeral();
        }

        double rendimentoTotal = totalQuestoes == 0 ? 0.0 : ((double) totalAcertos / totalQuestoes) * 100;
        sb.append(String.format("--- Total: %.1f%% (%d/%d questões) ---",
                rendimentoTotal, totalAcertos, totalQuestoes));
        return sb.toString();
    }

    /**
     * Serve para reorganizar sequencialmente os IDs das matérias e tópicos e utiliza os métodos setId e getTopicos da matéria.
     */
    private void reorganizarIds() {
        int novoIdMat = 1;
        int novoIdTop = 1;
        Map<Integer, Materia> novoEdital = new LinkedHashMap<>();

        for (Materia mat : edital.values()) {
            mat.setId(novoIdMat);
            novoEdital.put(novoIdMat, mat);
            novoIdMat++;

            for (Topico top : mat.getTopicos()) {
                top.setId(novoIdTop);
                novoIdTop++;
            }
        }

        edital.clear();
        edital.putAll(novoEdital);
        proximoIdMateria = novoIdMat;
        proximoIdTopico = novoIdTop;
    }

    /**
     * Serve para salvar os dados do edital em um arquivo texto e utiliza os métodos getId, getNome e getTopicos da matéria.
     */
    public void salvarDados() throws IOException {
        Path arquivoTmp = arquivoDados.resolveSibling(arquivoDados.getFileName() + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(arquivoTmp)) {
            for (Materia materia : edital.values()) {
                writer.write("[" + materia.getId() + "|" + materia.getNome() + "]\n");
                for (Topico topico : materia.getTopicos()) {
                    StringBuilder histStr = new StringBuilder();
                    for (RegistroQuestao rq : topico.getHistorico()) {
                        if (histStr.length() > 0) histStr.append("|");
                        histStr.append(rq.getData()).append(",").append(rq.getAcertos()).append(",").append(rq.getTotal());
                    }
                    writer.write(String.format("%d;%s;%b;%d;%d;%s\n",
                            topico.getId(),
                            topico.getNome(),
                            topico.isConcluido(),
                            topico.getAcertos(),
                            topico.getTotalQuestoes(),
                            histStr.toString()));
                }
                writer.write("\n");
            }
        }
        Files.move(arquivoTmp, arquivoDados, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Serve para carregar os dados do arquivo texto para a memória e utiliza os métodos adicionarTopico da matéria e reorganizarIds.
     */
    private void carregarDados() throws IOException {
        if (!Files.exists(arquivoDados))
            return;

        try (BufferedReader reader = Files.newBufferedReader(arquivoDados)) {
            String linha;
            Materia materiaAtual = null;

            while ((linha = reader.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty())
                    continue;

                try {
                    if (linha.startsWith("[") && linha.endsWith("]")) {
                        String conteudo = linha.substring(1, linha.length() - 1);
                        String[] partes = conteudo.split("\\|", 2);
                        if (partes.length < 2)
                            continue;

                        int id = Integer.parseInt(partes[0]);
                        materiaAtual = new Materia(id, partes[1]);
                        edital.put(id, materiaAtual);

                        if (id >= proximoIdMateria)
                            proximoIdMateria = id + 1;

                    } else if (materiaAtual != null) {
                        String[] tokens = linha.split(";");
                        if (tokens.length >= 5) {
                            int id = Integer.parseInt(tokens[0]);
                            String nome = tokens[1];
                            boolean concluido = Boolean.parseBoolean(tokens[2]);
                            int acertos = Integer.parseInt(tokens[3]);
                            int total = Integer.parseInt(tokens[4]);

                            Topico novoTopico = new Topico(id, nome, concluido, acertos, total);
                            
                            if (tokens.length >= 6 && !tokens[5].trim().isEmpty()) {
                                String[] registros = tokens[5].split("\\|");
                                for (String reg : registros) {
                                    String[] parts = reg.split(",");
                                    if (parts.length == 3) {
                                        novoTopico.adicionarHistorico(new RegistroQuestao(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
                                    }
                                }
                            }

                            materiaAtual.adicionarTopico(novoTopico);
                            if (id >= proximoIdTopico)
                                proximoIdTopico = id + 1;
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Aviso: Linha mal formatada ignorada: " + linha);
                }
            }
        }
        reorganizarIds();
    }
}