import modelos.Materia;
import modelos.Topico;
import servico.GerenciadorEstudos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestesMotor {

    private static int totalTestes = 0;
    private static int testesPassaram = 0;
    private static int testesFalharam = 0;

    public static void main(String[] args) {
        System.out.println("Testes Unitários");

        // --- Testes do Tópico ---
        System.out.println("--- Tópico ---");
        testarTopicoConstrutor();
        testarLogicaTopico();
        testarRegistrarQuestoesNegativos();
        testarRegistrarQuestoesAcertosMaiorQueTotal();
        testarResetarProgresso();
        testarToStringTopico();
        testarSetNomeTopico();

        // --- Testes da Matéria ---
        System.out.println("\n--- Matéria ---");
        testarMateriaConstrutorEGetters();
        testarAdicionarERemoverTopico();
        testarGetTopicoInexistente();
        testarRendimentoGeralMateria();
        testarRendimentoGeralSemTopicos();
        testarToStringMateria();

        // --- Testes do GerenciadorEstudos ---
        System.out.println("\n--- GerenciadorEstudos ---");
        testarTratamentoDeExcecoesMotor();
        testarAdicionarMateriaNull();
        testarAdicionarMateriaDuplicada();
        testarAdicionarTopicoMateriaInexistente();
        testarAdicionarTopicoNomeVazio();
        testarExcluirMateriaInexistente();
        testarExcluirTopicoInexistente();
        testarBuscarMateriaPorNome();
        testarResumoGeral();
        testarPersistenciaIOMotor();
        testarPersistenciaCicloCompleto();
        testarReorganizacaoDeIds();

        // --- Resultado Final ---
        System.out.println("\n====================================");
        System.out.printf("  Resultado: %d/%d testes passaram%n", testesPassaram, totalTestes);
        if (testesFalharam > 0) {
            System.out.printf(" %d teste(s) falharam!%n", testesFalharam);
        } else {
            System.out.println("  OK - Todos os testes passaram!");
        }
        System.out.println("====================================");

        if (testesFalharam > 0)
            System.exit(1);
    }

    // ========== Utilitário ==========

    private static void verificar(String nomeTeste, boolean condicao, String mensagemFalha) {
        totalTestes++;
        if (!condicao) {
            testesFalharam++;
            System.out.println("  FALHOU - " + nomeTeste + ": " + mensagemFalha);
        } else {
            testesPassaram++;
            System.out.println("  OK - " + nomeTeste);
        }
    }

    private static void verificarExcecao(String nomeTeste, Runnable acao, Class<? extends Exception> tipoEsperado) {
        totalTestes++;
        try {
            acao.run();
            testesFalharam++;
            System.out.println(
                    "  FALHOU - " + nomeTeste + ": Exceção " + tipoEsperado.getSimpleName() + " não foi lançada");
        } catch (Exception e) {
            if (tipoEsperado.isInstance(e)) {
                testesPassaram++;
                System.out.println("  OK - " + nomeTeste);
            } else {
                testesFalharam++;
                System.out.println("  FALHOU - " + nomeTeste + ": Esperava " + tipoEsperado.getSimpleName()
                        + ", mas recebeu " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    private static void limparArquivo(String caminho) {
        try {
            Files.deleteIfExists(Paths.get(caminho));
        } catch (IOException ignored) {
        }
    }

    // ========== Testes do Tópico ==========

    private static void testarTopicoConstrutor() {
        Topico t1 = new Topico(1, "Direito Administrativo");
        verificar("Construtor simples - id", t1.getId() == 1, "ID deveria ser 1");
        verificar("Construtor simples - nome", t1.getNome().equals("Direito Administrativo"), "Nome incorreto");
        verificar("Construtor simples - concluido", !t1.isConcluido(), "Não deveria estar concluído");
        verificar("Construtor simples - acertos", t1.getAcertos() == 0, "Acertos deveria ser 0");
        verificar("Construtor simples - totalQuestoes", t1.getTotalQuestoes() == 0, "Total deveria ser 0");

        Topico t2 = new Topico(5, "Constitucional", true, 15, 20);
        verificar("Construtor completo - id", t2.getId() == 5, "ID deveria ser 5");
        verificar("Construtor completo - concluido", t2.isConcluido(), "Deveria estar concluído");
        verificar("Construtor completo - acertos", t2.getAcertos() == 15, "Acertos deveria ser 15");
        verificar("Construtor completo - rendimento", t2.getRendimento() == 75.0, "Rendimento deveria ser 75.0%");
    }

    private static void testarLogicaTopico() {
        Topico t = new Topico(1, "Direito Administrativo");

        verificar("Rendimento inicial", t.getRendimento() == 0.0, "O rendimento inicial deve ser 0");

        t.registrarQuestoes(8, 10);
        verificar("Acertos após 1ª rodada", t.getAcertos() == 8, "Deveria ter 8 acertos");
        verificar("Total após 1ª rodada", t.getTotalQuestoes() == 10, "Deveria ter 10 questões no total");
        verificar("Rendimento após 1ª rodada", t.getRendimento() == 80.0, "Rendimento deve ser 80.0%");

        t.registrarQuestoes(2, 10);
        verificar("Acertos acumulados", t.getAcertos() == 10, "Deveria somar para 10 acertos");
        verificar("Total acumulado", t.getTotalQuestoes() == 20, "Deveria somar para 20 questões");
        verificar("Rendimento acumulado", t.getRendimento() == 50.0, "Rendimento final deve ser 50.0%");
    }

    private static void testarRegistrarQuestoesNegativos() {
        Topico t = new Topico(1, "Teste");
        verificarExcecao("Registrar acertos negativos", () -> t.registrarQuestoes(-1, 10),
                IllegalArgumentException.class);
        verificarExcecao("Registrar total negativo", () -> t.registrarQuestoes(5, -3), IllegalArgumentException.class);
    }

    private static void testarRegistrarQuestoesAcertosMaiorQueTotal() {
        Topico t = new Topico(1, "Teste");
        verificarExcecao("Acertos > total", () -> t.registrarQuestoes(11, 10), IllegalArgumentException.class);
    }

    private static void testarResetarProgresso() {
        Topico t = new Topico(1, "Teste");
        t.registrarQuestoes(8, 10);
        t.setConcluido(true);
        t.resetarProgresso();

        verificar("Reset - acertos", t.getAcertos() == 0, "Acertos deveria ser 0 após reset");
        verificar("Reset - total", t.getTotalQuestoes() == 0, "Total deveria ser 0 após reset");
        verificar("Reset - concluido", !t.isConcluido(), "Não deveria estar concluído após reset");
        verificar("Reset - rendimento", t.getRendimento() == 0.0, "Rendimento deveria ser 0 após reset");
    }

    private static void testarToStringTopico() {
        Topico t = new Topico(1, "Dir. Admin", false, 8, 10);
        String str = t.toString();
        verificar("toString contém nome", str.contains("Dir. Admin"), "toString deveria conter o nome");
        verificar("toString contém id", str.contains("1"), "toString deveria conter o id");
    }

    private static void testarSetNomeTopico() {
        Topico t = new Topico(1, "Antigo");
        t.setNome("Novo Nome");
        verificar("setNome altera o nome", t.getNome().equals("Novo Nome"), "Nome deveria ser 'Novo Nome'");

        verificarExcecao("setNome com vazio", () -> t.setNome(""), IllegalArgumentException.class);
        verificarExcecao("setNome com null", () -> t.setNome(null), IllegalArgumentException.class);
    }

    // ========== Testes da Matéria ==========

    private static void testarMateriaConstrutorEGetters() {
        Materia m = new Materia(1, "Matemática");
        verificar("Materia - id", m.getId() == 1, "ID deveria ser 1");
        verificar("Materia - nome", m.getNome().equals("Matemática"), "Nome deveria ser 'Matemática'");
        verificar("Materia - lista vazia", m.getTopicos().isEmpty(), "Lista de tópicos deveria estar vazia");
    }

    private static void testarAdicionarERemoverTopico() {
        Materia m = new Materia(1, "Português");
        Topico t1 = new Topico(1, "Gramática");
        Topico t2 = new Topico(2, "Interpretação");

        m.adicionarTopico(t1);
        m.adicionarTopico(t2);
        verificar("Adicionar tópicos - tamanho", m.getTopicos().size() == 2, "Deveria ter 2 tópicos");

        boolean removido = m.removerTopico(1);
        verificar("Remover tópico existente", removido, "Deveria retornar true");
        verificar("Tamanho após remoção", m.getTopicos().size() == 1, "Deveria ter 1 tópico");
        verificar("Tópico restante", m.getTopicos().get(0).getNome().equals("Interpretação"),
                "O tópico restante deveria ser 'Interpretação'");

        boolean removidoInexistente = m.removerTopico(99);
        verificar("Remover tópico inexistente", !removidoInexistente, "Deveria retornar false");
    }

    private static void testarGetTopicoInexistente() {
        Materia m = new Materia(1, "Ciências");
        verificar("getTopico inexistente retorna null", m.getTopico(999) == null, "Deveria retornar null");
    }

    private static void testarRendimentoGeralMateria() {
        Materia m = new Materia(1, "Exatas");
        Topico t1 = new Topico(1, "Cálculo", false, 8, 10);
        Topico t2 = new Topico(2, "Álgebra", false, 6, 10);
        m.adicionarTopico(t1);
        m.adicionarTopico(t2);

        double rendimento = m.getRendimentoGeral();
        verificar("Rendimento geral média", rendimento == 70.0, "Deveria ser 70.0%, foi " + rendimento);
        verificar("Total questões geral", m.getTotalQuestoesGeral() == 20, "Deveria ter 20 questões");
        verificar("Total acertos geral", m.getTotalAcertosGeral() == 14, "Deveria ter 14 acertos");
    }

    private static void testarRendimentoGeralSemTopicos() {
        Materia m = new Materia(1, "Vazia");
        verificar("Rendimento sem tópicos", m.getRendimentoGeral() == 0.0, "Deveria ser 0.0%");
        verificar("Total questões sem tópicos", m.getTotalQuestoesGeral() == 0, "Deveria ser 0");
    }

    private static void testarToStringMateria() {
        Materia m = new Materia(1, "Português");
        String str = m.toString();
        verificar("toString Materia contém nome", str.contains("Português"), "Deveria conter o nome");
    }

    // ========== Testes do GerenciadorEstudos ==========

    private static void testarTratamentoDeExcecoesMotor() {
        String arquivo = "temp_test_excecoes.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            verificarExcecao("Matéria com nome vazio", () -> g.adicionarMateria(""), IllegalArgumentException.class);
        } catch (IOException e) {
            verificar("I/O no teste de exceções", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarAdicionarMateriaNull() {
        String arquivo = "temp_test_null.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            verificarExcecao("Matéria com nome null", () -> g.adicionarMateria(null), IllegalArgumentException.class);
        } catch (IOException e) {
            verificar("I/O no teste null", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarAdicionarMateriaDuplicada() {
        String arquivo = "temp_test_dup.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            g.adicionarMateria("Direito");
            verificarExcecao("Matéria duplicada", () -> g.adicionarMateria("direito"), IllegalArgumentException.class);
            verificarExcecao("Matéria duplicada com espaços", () -> g.adicionarMateria("  Direito  "),
                    IllegalArgumentException.class);
        } catch (IOException e) {
            verificar("I/O no teste duplicata", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarAdicionarTopicoMateriaInexistente() {
        String arquivo = "temp_test_topmat.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            verificarExcecao("Tópico em matéria inexistente", () -> g.adicionarTopico(999, "Teste"),
                    IllegalArgumentException.class);
        } catch (IOException e) {
            verificar("I/O no teste tópico matéria inex.", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarAdicionarTopicoNomeVazio() {
        String arquivo = "temp_test_topvazio.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            g.adicionarMateria("Teste");
            verificarExcecao("Tópico com nome vazio", () -> g.adicionarTopico(1, ""), IllegalArgumentException.class);
            verificarExcecao("Tópico com nome null", () -> g.adicionarTopico(1, null), IllegalArgumentException.class);
        } catch (IOException e) {
            verificar("I/O no teste tópico vazio", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarExcluirMateriaInexistente() {
        String arquivo = "temp_test_exclmat.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            verificar("Excluir matéria inexistente", !g.excluirMateria(999), "Deveria retornar false");
        } catch (IOException e) {
            verificar("I/O no teste excluir matéria", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarExcluirTopicoInexistente() {
        String arquivo = "temp_test_excltop.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            g.adicionarMateria("Teste");
            verificar("Excluir tópico inexistente", !g.excluirTopico(1, 999), "Deveria retornar false");
            verificar("Excluir tópico de matéria inexistente", !g.excluirTopico(999, 1), "Deveria retornar false");
        } catch (IOException e) {
            verificar("I/O no teste excluir tópico", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarBuscarMateriaPorNome() {
        String arquivo = "temp_test_busca.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);
            g.adicionarMateria("Direito Constitucional");
            g.adicionarMateria("Matemática Financeira");

            Materia encontrada = g.buscarMateriaPorNome("direito");
            verificar("Busca case-insensitive", encontrada != null, "Deveria encontrar 'Direito Constitucional'");
            verificar("Busca - nome correto",
                    encontrada != null && encontrada.getNome().equals("Direito Constitucional"),
                    "Nome deveria ser 'Direito Constitucional'");

            Materia naoEncontrada = g.buscarMateriaPorNome("Biologia");
            verificar("Busca inexistente retorna null", naoEncontrada == null, "Deveria retornar null");

            verificar("Busca com null retorna null", g.buscarMateriaPorNome(null) == null,
                    "Deveria retornar null para null");
            verificar("Busca com vazio retorna null", g.buscarMateriaPorNome("") == null,
                    "Deveria retornar null para vazio");
        } catch (IOException e) {
            verificar("I/O no teste busca", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarResumoGeral() {
        String arquivo = "temp_test_resumo.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivo);

            String resumoVazio = g.getResumoGeral();
            verificar("Resumo sem matérias", resumoVazio.equals("Nenhuma matéria cadastrada."),
                    "Deveria informar que não há matérias");

            g.adicionarMateria("Português");
            g.adicionarTopico(1, "Gramática");
            g.getEdital().get(1).getTopico(1).registrarQuestoes(7, 10);

            String resumo = g.getResumoGeral();
            verificar("Resumo contém nome da matéria", resumo.contains("Português"), "Deveria conter 'Português'");
            verificar("Resumo contém total", resumo.contains("Total"), "Deveria conter 'Total'");
        } catch (IOException e) {
            verificar("I/O no teste resumo", false, "Falhou por erro de I/O: " + e.getMessage());
        } finally {
            limparArquivo(arquivo);
        }
    }

    private static void testarPersistenciaIOMotor() {
        String arquivoTeste = "teste_persistencia.txt";
        try {
            GerenciadorEstudos gerador = new GerenciadorEstudos(arquivoTeste);
            gerador.adicionarMateria("Matemática");
            gerador.getEdital().get(1).adicionarTopico(new Topico(1, "Equações Diferenciais", false, 15, 20));
            gerador.salvarDados();

            GerenciadorEstudos leitor = new GerenciadorEstudos(arquivoTeste);
            Materia mat = leitor.getEdital().get(1);

            verificar("Persistência - matéria carregada", mat != null, "A matéria deveria ter sido carregada");
            verificar("Persistência - quantidade de tópicos", mat != null && mat.getTopicos().size() == 1,
                    "Deveria ter 1 tópico carregado");

            if (mat != null && !mat.getTopicos().isEmpty()) {
                Topico topicoCarregado = mat.getTopicos().get(0);
                verificar("Persistência - nome do tópico", topicoCarregado.getNome().equals("Equações Diferenciais"),
                        "Nome do tópico divergente");
                verificar("Persistência - acertos", topicoCarregado.getAcertos() == 15,
                        "Número de acertos carregado incorreto");
                verificar("Persistência - rendimento", topicoCarregado.getRendimento() == 75.0,
                        "Cálculo de rendimento corrompido pós-leitura");
            }
        } catch (IOException e) {
            verificar("I/O durante persistência", false, "Erro: " + e.getMessage());
        } finally {
            limparArquivo(arquivoTeste);
        }
    }

    private static void testarPersistenciaCicloCompleto() {
        String arquivoTeste = "teste_ciclo_completo.txt";
        try {
            // Criar dados
            GerenciadorEstudos g1 = new GerenciadorEstudos(arquivoTeste);
            g1.adicionarMateria("Física");
            g1.adicionarMateria("Química");
            g1.adicionarTopico(1, "Mecânica");
            g1.adicionarTopico(1, "Termodinâmica");
            g1.adicionarTopico(2, "Orgânica");

            // Registrar questões
            g1.getEdital().get(1).getTopico(1).registrarQuestoes(9, 10);
            g1.getEdital().get(1).getTopico(2).registrarQuestoes(6, 10);
            g1.getEdital().get(2).getTopico(3).registrarQuestoes(5, 10);
            g1.salvarDados();

            // Fase 2: Carregar e verificar integridade
            GerenciadorEstudos g2 = new GerenciadorEstudos(arquivoTeste);

            verificar("Ciclo - 2 matérias carregadas", g2.getEdital().size() == 2,
                    "Deveria ter 2 matérias, tem " + g2.getEdital().size());

            Materia fisica = g2.getEdital().get(1);
            verificar("Ciclo - Física carregada", fisica != null && fisica.getNome().equals("Física"),
                    "Primeira matéria deveria ser 'Física'");
            verificar("Ciclo - Física com 2 tópicos", fisica != null && fisica.getTopicos().size() == 2,
                    "Física deveria ter 2 tópicos");

            Materia quimica = g2.getEdital().get(2);
            verificar("Ciclo - Química carregada", quimica != null && quimica.getNome().equals("Química"),
                    "Segunda matéria deveria ser 'Química'");

            if (fisica != null && fisica.getTopicos().size() == 2) {
                Topico mecanica = fisica.getTopico(1);
                verificar("Ciclo - Mecânica acertos", mecanica != null && mecanica.getAcertos() == 9,
                        "Mecânica deveria ter 9 acertos");
                verificar("Ciclo - Mecânica rendimento", mecanica != null && mecanica.getRendimento() == 90.0,
                        "Mecânica deveria ter 90% de rendimento");
            }

            // Modificar e salvar novamente
            g2.excluirMateria(2); // Remove Química
            g2.salvarDados();

            GerenciadorEstudos g3 = new GerenciadorEstudos(arquivoTeste);
            verificar("Ciclo - após exclusão, 1 matéria", g3.getEdital().size() == 1,
                    "Deveria ter 1 matéria após exclusão, tem " + g3.getEdital().size());

        } catch (IOException e) {
            verificar("I/O no ciclo completo", false, "Erro: " + e.getMessage());
        } finally {
            limparArquivo(arquivoTeste);
        }
    }

    private static void testarReorganizacaoDeIds() {
        String arquivoTeste = "teste_ids.txt";
        try {
            GerenciadorEstudos g = new GerenciadorEstudos(arquivoTeste);

            // Adiciona 3 matérias (IDs 1, 2 e 3)
            g.adicionarMateria("Matéria A");
            g.adicionarMateria("Matéria B");
            g.adicionarMateria("Matéria C");

            // Adiciona tópicos
            g.adicionarTopico(1, "Tópico A1"); // ID 1
            g.adicionarTopico(1, "Tópico A2"); // ID 2
            g.adicionarTopico(2, "Tópico B1"); // ID 3
            g.adicionarTopico(3, "Tópico C1"); // ID 4

            // Exclui a Matéria B (que continha o Tópico B1 de ID 3)
            g.excluirMateria(2);

            // Validações depois de excluir a Matéria
            Materia matC = g.getEdital().get(2);
            verificar("Reorg - Matéria C assumiu ID 2", matC != null, "Deveria existir matéria no ID 2");
            verificar("Reorg - Nome correto", matC != null && matC.getNome().equals("Matéria C"),
                    "Nome da matéria reindexada incorreto");
            verificar("Reorg - Tópico C1 ID 3", matC != null && matC.getTopicos().get(0).getId() == 3,
                    "O Tópico C1 deveria ter caído para o ID 3");

            // Exclui o Tópico A1 (ID 1) da Matéria A
            g.excluirTopico(1, 1);

            // Validações depois de excluir o Tópico
            Materia matA = g.getEdital().get(1);
            verificar("Reorg - Tópico A2 assumiu ID 1", matA.getTopicos().get(0).getId() == 1,
                    "O Tópico A2 deveria ter assumido o ID 1");
            verificar("Reorg - Nome tópico reindexado", matA.getTopicos().get(0).getNome().equals("Tópico A2"),
                    "Nome do tópico reindexado incorreto");
            verificar("Reorg - Tópico C1 caiu para ID 2", matC.getTopicos().get(0).getId() == 2,
                    "O Tópico C1 deveria ter caído para o ID 2");

            // Verifica contadores de próximo ID
            verificar("Reorg - proximoIdMateria", g.getProximoIdMateria() == 3,
                    "proximoIdMateria deveria ser 3, é " + g.getProximoIdMateria());
            verificar("Reorg - proximoIdTopico", g.getProximoIdTopico() == 3,
                    "proximoIdTopico deveria ser 3, é " + g.getProximoIdTopico());

        } catch (IOException e) {
            verificar("I/O no teste de reorganização", false, "Erro: " + e.getMessage());
        } finally {
            limparArquivo(arquivoTeste);
        }
    }
}