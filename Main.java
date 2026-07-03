import modelos.Materia;
import modelos.Topico;
import servico.GerenciadorEstudos;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

class ItemVisual {
    int id;
    String texto;
    boolean ehMateria;
    int acertos;
    int total;

    public ItemVisual(int id, String texto, boolean ehMateria, int acertos, int total) {
        this.id = id;
        this.texto = texto;
        this.ehMateria = ehMateria;
        this.acertos = acertos;
        this.total = total;
    }
}

class ProgressoRenderer extends JPanel implements ListCellRenderer<ItemVisual> {
    private JLabel lblTexto;
    private JProgressBar barraProgresso;

    /**
     * Serve para inicializar o renderizador de listas.
     */
    public ProgressoRenderer() {
        setLayout(new BorderLayout(10, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        lblTexto = new JLabel();

        barraProgresso = new JProgressBar(0, 100);
        barraProgresso.setStringPainted(true);
        barraProgresso.setPreferredSize(new Dimension(150, 20));

        add(lblTexto, BorderLayout.CENTER);
        add(barraProgresso, BorderLayout.EAST);
    }

    /**
     * Serve para configurar a exibição de cada célula da lista.
     */
    @Override
    public Component getListCellRendererComponent(JList<? extends ItemVisual> list, ItemVisual value, int index,
            boolean isSelected, boolean cellHasFocus) {
        if (value.ehMateria) {
            lblTexto.setText(value.texto.trim().isEmpty() ? " " : "■ " + value.texto);
            lblTexto.setFont(new Font("SansSerif", Font.BOLD, 14));
            barraProgresso.setVisible(false);
            setBackground(new Color(240, 245, 250));
        } else {
            lblTexto.setText("    " + value.texto);
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));
            barraProgresso.setVisible(true);

            if (value.total > 0) {
                int pct = (int) ((value.acertos / (double) value.total) * 100);
                barraProgresso.setValue(pct);
                barraProgresso.setString(value.acertos + "/" + value.total + " (" + pct + "%)");

                if (pct >= 80)
                    barraProgresso.setForeground(new Color(46, 204, 113));
                else if (pct >= 50)
                    barraProgresso.setForeground(new Color(241, 196, 15));
                else
                    barraProgresso.setForeground(new Color(231, 76, 60));
            } else {
                barraProgresso.setValue(0);
                barraProgresso.setString("0/0 (0%)");
                barraProgresso.setForeground(Color.GRAY);
            }
            setBackground(isSelected ? new Color(220, 230, 240) : Color.WHITE);
        }
        return this;
    }
}

public class Main extends JFrame {
    private GerenciadorEstudos gerenciador;
    private DefaultListModel<ItemVisual> modeloLista;
    private JList<ItemVisual> listaProgresso;

    /**
     * Serve para inicializar a tela principal da aplicação e utiliza os métodos
     * atualizarLista, adicionarMateria, adicionarTopico, registrarQuestoes,
     * excluirItem e mostrarHistorico.
     */
    public Main() {
        try {
            gerenciador = new GerenciadorEstudos("progresso_editais.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro crítico de I/O: " + e.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("Gerenciador de Estudos");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        modeloLista = new DefaultListModel<>();
        listaProgresso = new JList<>(modeloLista);
        listaProgresso.setCellRenderer(new ProgressoRenderer());
        atualizarLista();

        JScrollPane scrollPane = new JScrollPane(listaProgresso);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        listaProgresso.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = listaProgresso.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        ItemVisual item = modeloLista.getElementAt(index);
                        if (!item.ehMateria && item.id != -1) {
                            mostrarHistorico(item.id);
                        }
                    }
                }
            }
        });

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnAdicionarMateria = new JButton("Nova Matéria");
        JButton btnAdicionarTopico = new JButton("Novo Tópico");
        JButton btnRegistrar = new JButton("Registrar Questões");
        JButton btnExcluir = new JButton("Excluir Item");
        btnExcluir.setForeground(Color.RED);

        painelBotoes.add(btnAdicionarMateria);
        painelBotoes.add(btnAdicionarTopico);
        painelBotoes.add(btnRegistrar);
        painelBotoes.add(btnExcluir);
        add(painelBotoes, BorderLayout.SOUTH);

        btnAdicionarMateria.addActionListener(e -> adicionarMateria());
        btnAdicionarTopico.addActionListener(e -> adicionarTopico());
        btnRegistrar.addActionListener(e -> registrarQuestoes());
        btnExcluir.addActionListener(e -> excluirItem());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                try {
                    gerenciador.salvarDados();
                } catch (IOException ex) {
                    System.err.println("Erro ao salvar: " + ex.getMessage());
                }
            }
        });
    }

    /**
     * Serve para recarregar a lista exibida na interface gráfica e utiliza os
     * métodos getEdital do gerenciador, getId, getNome e getTopicos da matéria,
     * getId, getNome, getAcertos e getTotalQuestoes do tópico.
     */
    private void atualizarLista() {
        modeloLista.clear();
        for (Materia materia : gerenciador.getEdital().values()) {
            modeloLista.addElement(
                    new ItemVisual(materia.getId(), String.format("[%d] %s", materia.getId(), materia.getNome()), true,
                            0, 0));
            for (Topico topico : materia.getTopicos()) {
                modeloLista.addElement(new ItemVisual(topico.getId(),
                        String.format("[%d] %s", topico.getId(), topico.getNome()), false,
                        topico.getAcertos(), topico.getTotalQuestoes()));
            }
            modeloLista.addElement(new ItemVisual(-1, " ", true, 0, 0));
        }
    }

    /**
     * Serve para solicitar o nome e criar uma nova matéria e utiliza os métodos
     * adicionarMateria do gerenciador e atualizarLista.
     */
    private void adicionarMateria() {
        String nome = JOptionPane.showInputDialog(this, "Nome da Matéria:");
        if (nome != null && !nome.trim().isEmpty()) {
            try {
                gerenciador.adicionarMateria(nome);
                atualizarLista();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    /**
     * Serve para solicitar os dados e criar um novo tópico e utiliza os métodos
     * getEdital, adicionarTopico do gerenciador e atualizarLista.
     */
    private void adicionarTopico() {
        try {
            String input = JOptionPane.showInputDialog(this, "ID da Matéria para inserir o tópico:");
            if (input == null)
                return;
            int idMateria = Integer.parseInt(input);

            if (!gerenciador.getEdital().containsKey(idMateria)) {
                JOptionPane.showMessageDialog(this, "Matéria não encontrada. Verifique o ID e tente novamente.");
                return;
            }

            String topico = JOptionPane.showInputDialog(this, "Nome do Tópico:");
            if (topico != null && !topico.trim().isEmpty()) {
                gerenciador.adicionarTopico(idMateria, topico);
                atualizarLista();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido. Digite apenas números.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /**
     * Serve para solicitar dados para contabilizar questões resolvidas e utiliza os
     * métodos getEdital do gerenciador, getTopico da matéria, registrarQuestoes do
     * tópico e atualizarLista.
     */
    private void registrarQuestoes() {
        try {
            String idMatStr = JOptionPane.showInputDialog(this, "ID da Matéria:");
            if (idMatStr == null)
                return;
            int idMat = Integer.parseInt(idMatStr);

            Materia mat = gerenciador.getEdital().get(idMat);
            if (mat == null) {
                JOptionPane.showMessageDialog(this, "Matéria não encontrada.");
                return;
            }

            String idTopStr = JOptionPane.showInputDialog(this, "ID do Tópico:");
            if (idTopStr == null)
                return;
            int idTop = Integer.parseInt(idTopStr);

            Topico topicoAlvo = mat.getTopico(idTop);
            if (topicoAlvo != null) {
                int total = Integer.parseInt(JOptionPane.showInputDialog(this, "Total de questões resolvidas agora:"));
                int acertos = Integer.parseInt(JOptionPane.showInputDialog(this, "Total de acertos:"));

                if (total < 0 || acertos < 0) {
                    JOptionPane.showMessageDialog(this, "Os valores não podem ser negativos.");
                    return;
                }
                if (acertos > total) {
                    JOptionPane.showMessageDialog(this,
                            "O número de acertos não pode ser maior que o total de questões.");
                    return;
                }

                topicoAlvo.registrarQuestoes(acertos, total);
                atualizarLista();
            } else {
                JOptionPane.showMessageDialog(this, "Tópico não encontrado.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, insira apenas números inteiros.");
        }
    }

    /**
     * Serve para perguntar e excluir uma matéria ou tópico e utiliza os métodos
     * getEdital, excluirMateria e excluirTopico do gerenciador e atualizarLista.
     */
    private void excluirItem() {
        String[] opcoes = { "Matéria", "Tópico" };
        int escolha = JOptionPane.showOptionDialog(this, "O que deseja excluir?", "Excluir",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opcoes, opcoes[0]);

        try {
            if (escolha == 0) { // Matéria
                String input = JOptionPane.showInputDialog(this, "ID da Matéria a excluir:");
                if (input != null) {
                    int idMat = Integer.parseInt(input);
                    Materia mat = gerenciador.getEdital().get(idMat);
                    if (mat == null) {
                        JOptionPane.showMessageDialog(this, "Matéria não encontrada.");
                        return;
                    }
                    int confirmacao = JOptionPane.showConfirmDialog(this,
                            String.format("Excluir '%s' e todos os seus %d tópicos?", mat.getNome(),
                                    mat.getTopicos().size()),
                            "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (confirmacao == JOptionPane.YES_OPTION) {
                        gerenciador.excluirMateria(idMat);
                        atualizarLista();
                    }
                }
            } else if (escolha == 1) { // Tópico
                String matStr = JOptionPane.showInputDialog(this, "ID da Matéria contendo o tópico:");
                if (matStr == null)
                    return;
                int idMat = Integer.parseInt(matStr);

                // Verifica a matéria antes de pedir o tópico
                if (!gerenciador.getEdital().containsKey(idMat)) {
                    JOptionPane.showMessageDialog(this, "Matéria não encontrada. Operação cancelada.");
                    return;
                }

                String topStr = JOptionPane.showInputDialog(this, "ID do Tópico a excluir:");
                if (topStr != null) {
                    if (gerenciador.excluirTopico(idMat, Integer.parseInt(topStr))) {
                        atualizarLista();
                    } else {
                        JOptionPane.showMessageDialog(this, "Tópico não encontrado.");
                    }
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido. Digite apenas números.");
        }
    }

    /**
     * Serve para exibir uma janela com o histórico de questões de um tópico e
     * utiliza os métodos getEdital do gerenciador, getTopico da matéria,
     * getHistorico e getNome do tópico e getRendimento do registro de questão.
     */
    private void mostrarHistorico(int idTopico) {
        Topico topico = null;
        for (Materia m : gerenciador.getEdital().values()) {
            topico = m.getTopico(idTopico);
            if (topico != null)
                break;
        }

        if (topico != null) {
            java.util.List<modelos.RegistroQuestao> historico = topico.getHistorico();
            if (historico == null || historico.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum histórico de questões para este tópico.", "Histórico",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            StringBuilder sb = new StringBuilder("Histórico de Desempenho:\n\n");
            double ultimoRendimento = -1;

            for (modelos.RegistroQuestao rq : historico) {
                double rendimentoAtual = rq.getRendimento();
                sb.append(rq.getData()).append(" - Acertos: ").append(rq.getAcertos())
                        .append("/").append(rq.getTotal())
                        .append(String.format(" (%.1f%%)", rendimentoAtual));

                if (ultimoRendimento != -1) {
                    if (rendimentoAtual > ultimoRendimento) {
                        sb.append(" (Melhorou!)");
                    } else if (rendimentoAtual < ultimoRendimento) {
                        sb.append(" (Piorou...)");
                    } else {
                        sb.append(" (Manteve)");
                    }
                }
                sb.append("\n");
                ultimoRendimento = rendimentoAtual;
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setOpaque(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scrollDialog = new JScrollPane(textArea);
            scrollDialog.setPreferredSize(new Dimension(350, 200));

            JOptionPane.showMessageDialog(this, scrollDialog, "Histórico: " + topico.getNome(),
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}