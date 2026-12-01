import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            // MENU PRINCIPAL

            while (true) {

                System.out.println("\n================================");
                System.out.println("   NIGHT CITY: CHROME OVERLOAD");
                System.out.println("================================");

                System.out.println("1 - Novo jogo");
                System.out.println("0 - Sair");

                System.out.print("Escolha: ");

                int opcao = lerOpcao(scanner);

                if (opcao == 0) {

                    break;

                } else if (opcao == 1) {

                    jogar(scanner);

                } else {

                    System.out.println("Opcao invalida.");
                }
            }

        } catch (NoSuchElementException e) {

            System.out.println("\nEntrada encerrada.");
        }

        System.out.println("Encerrando o jogo.");
    }

    // Inicia uma nova campanha.
    private static void jogar(Scanner scanner) {

        System.out.print("Digite seu nome: ");

        String nome = scanner.nextLine().trim();

        if (nome.isBlank()) {
            nome = "Edgerunner";
        }

        Jogador jogador = new Jogador(nome);

        // COLECAO DE INIMIGOS

        ArrayList<Inimigo> inimigos = new ArrayList<>();

        inimigos.add(new Mercenario());
        inimigos.add(new SoldadoCorporativo());
        inimigos.add(new AgenteElite());

        // CAPITULOS

        String[] capitulos = {
                "O Roubo",
                "Cacada Corporativa",
                "Ultima Fuga"
        };

        // GAME LOOP DA CAMPANHA

        while (!inimigos.isEmpty()
                && jogador.getStatus()
                == Jogador.Status.EM_ANDAMENTO) {

            System.out.println(
                    "\nCAPITULO " + jogador.getCapitulo()
                            + " - "
                            + capitulos[jogador.getCapitulo() - 1]
            );

            Inimigo inimigoAtual = inimigos.get(0);

            boolean venceu = Combate.iniciar(
                    jogador, inimigoAtual, scanner
            );

            // Verifica se o jogador perdeu.
            if (!venceu) {
                break;
            }

            // Remove o inimigo derrotado.
            inimigos.remove(0);

            System.out.println(
                    "Saldo atual: E$" + jogador.getDinheiro()
            );

            // Abre a loja entre os capitulos.
            if (!inimigos.isEmpty()) {

                jogador.avancarCapitulo();

                Loja.abrir(jogador, scanner);
            }
        }

        // RESULTADO FINAL

        if (inimigos.isEmpty()
                && jogador.estaVivo()
                && jogador.getStatus()
                == Jogador.Status.EM_ANDAMENTO) {

            jogador.encerrarPartida(
                    Jogador.Status.VITORIA
            );

            System.out.println(
                    "VITORIA! Voce escapou de Night City!"
            );

        } else {

            System.out.println("Fim de jogo.");
        }

        System.out.println(
                "Resultado: " + jogador.getStatus()
        );
    }

    // Le as opcoes numericas dos menus.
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