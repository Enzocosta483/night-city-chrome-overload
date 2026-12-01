import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.println(
                        "\n================================"
                );

                System.out.println(
                        "   NIGHT CITY: CHROME OVERLOAD"
                );

                System.out.println(
                        "================================"
                );

                System.out.println("1 - Novo jogo");
                System.out.println("2 - Continuar partida");
                System.out.println("0 - Sair");

                System.out.print("Escolha: ");

                int opcao = lerOpcao(scanner);

                if (opcao == 0) {

                    break;

                } else if (opcao == 1) {

                    novoJogo(scanner);

                } else if (opcao == 2) {

                    continuarJogo(scanner);

                } else {

                    System.out.println("Opcao invalida.");
                }
            }

        } catch (SQLException e) {

            System.out.println("\nErro no banco de dados:");
            System.out.println(e.getMessage());

            System.out.println(
                    "O jogo foi encerrado. "
                            + "Verifique a conexao com o MySQL."
            );

        } catch (NoSuchElementException e) {

            System.out.println("\nEntrada encerrada.");
        }

        System.out.println("Encerrando o jogo.");
    }

    // CRIAR UMA NOVA PARTIDA

    private static void novoJogo(Scanner scanner)
            throws SQLException {

        System.out.print("Digite seu nome: ");

        String nome = scanner.nextLine().trim();

        if (nome.isBlank()) {
            nome = "Edgerunner";
        }

        if (nome.length() > 100) {

            System.out.println(
                    "O nome deve possuir ate 100 caracteres."
            );

            return;
        }

        Jogador jogador = new Jogador(nome);

        // Cadastra o jogador no MySQL.
        BancoDados.criarJogador(jogador);

        System.out.println(
                "Nova partida criada! ID: " + jogador.getId()
        );

        jogar(jogador, scanner);
    }

    // CARREGAR UMA PARTIDA EXISTENTE

    private static void continuarJogo(Scanner scanner)
            throws SQLException {

        if (!BancoDados.listarPartidas()) {

            System.out.println(
                    "Nenhuma partida disponivel."
            );

            return;
        }

        System.out.println("0 - Voltar");

        System.out.print("Digite o ID da partida: ");

        int id = lerOpcao(scanner);

        if (id == 0) {
            return;
        }

        if (id < 1) {

            System.out.println("ID invalido.");
            return;
        }

        Jogador jogador = BancoDados.carregarJogador(id);

        if (jogador == null) {

            System.out.println(
                    "Partida inexistente ou encerrada."
            );

            return;
        }

        if (jogador.getCapitulo() < 1
                || jogador.getCapitulo() > 3
                || !jogador.estaVivo()) {

            System.out.println("Dados da partida invalidos.");
            return;
        }

        System.out.println(
                "Partida carregada com sucesso!"
        );

        System.out.println(
                "Bem-vindo de volta, " + jogador.getNome()
        );

        System.out.println(
                "HP: " + jogador.getVida()
        );

        System.out.println(
                "Saldo: E$" + jogador.getDinheiro()
        );

        System.out.println(
                "MaxDocs: " + jogador.getMaxDocs()
        );

        jogar(jogador, scanner);
    }

    // CAMPANHA PRINCIPAL

    private static void jogar(
            Jogador jogador,
            Scanner scanner) throws SQLException {

        ArrayList<Inimigo> inimigos = new ArrayList<>();

        inimigos.add(new Mercenario());
        inimigos.add(new SoldadoCorporativo());
        inimigos.add(new AgenteElite());

        String[] capitulos = {
                "O Roubo",
                "Cacada Corporativa",
                "Ultima Fuga"
        };

        // Remove os inimigos dos capitulos anteriores.
        for (int i = 1; i < jogador.getCapitulo(); i++) {

            inimigos.remove(0);
        }

        // GAME LOOP

        while (!inimigos.isEmpty()
                && jogador.getStatus()
                == Jogador.Status.EM_ANDAMENTO) {

            // A loja aparece antes dos capitulos 2 e 3.
            if (jogador.getCapitulo() > 1) {

                boolean continuar =
                        Loja.abrir(jogador, scanner);

                // Salva as compras e os equipamentos.
                BancoDados.salvarJogador(jogador);

                if (!continuar) {

                    System.out.println(
                            "Retornando ao menu principal."
                    );

                    return;
                }
            }

            System.out.println(
                    "\nCAPITULO " + jogador.getCapitulo()
                            + " - "
                            + capitulos[jogador.getCapitulo() - 1]
            );

            Inimigo inimigoAtual = inimigos.get(0);

            boolean venceu = Combate.iniciar(
                    jogador, inimigoAtual, scanner
            );

            // DERROTA

            if (!venceu) {

                BancoDados.salvarJogador(jogador);

                System.out.println("Fim de jogo.");

                System.out.println(
                        "Resultado: " + jogador.getStatus()
                );

                return;
            }

            // INIMIGO DERROTADO

            inimigos.remove(0);

            System.out.println(
                    "Saldo atual: E$" + jogador.getDinheiro()
            );

            // VITORIA FINAL

            if (inimigos.isEmpty()) {

                jogador.encerrarPartida(
                        Jogador.Status.VITORIA
                );

                BancoDados.salvarJogador(jogador);

                System.out.println(
                        "VITORIA! Voce escapou de Night City!"
                );

                System.out.println(
                        "Resultado: " + jogador.getStatus()
                );

                return;
            }

            // AVANCAR PARA O PROXIMO CAPITULO

            jogador.avancarCapitulo();

            // Salvamento automatico entre capitulos.
            BancoDados.salvarJogador(jogador);
        }
    }

    // LEITURA DAS OPCOES

    static int lerOpcao(Scanner scanner) {

        try {

            return Integer.parseInt(
                    scanner.nextLine().trim()
            );

        } catch (NumberFormatException e) {

            return -1;
        }
    }
}