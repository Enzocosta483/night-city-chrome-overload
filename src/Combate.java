import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.sql.SQLException;

public class Combate {

    public static boolean iniciar(
            Jogador jogador,
            Inimigo inimigo,
            Scanner scanner) throws SQLException {

        return iniciar(
                jogador, inimigo, scanner, new Random()
        );
    }

    // Permite utilizar sorteios controlados nos testes.
    static boolean iniciar(
            Jogador jogador,
            Inimigo inimigo,
            Scanner scanner,
            Random random) throws SQLException {

        if (jogador.getStatus() != Jogador.Status.EM_ANDAMENTO
                || !inimigo.estaVivo()) {

            return false;
        }

        System.out.println(
                "\nInimigo encontrado: " + inimigo.getNome()
        );

        while (jogador.estaVivo() && inimigo.estaVivo()) {

            System.out.println("\n=== COMBATE ===");

            System.out.println(
                    "Seu HP: " + jogador.getVida()
                            + "/" + jogador.getVidaMaxima()
            );

            System.out.println(
                    "HP inimigo: " + inimigo.getVida()
            );

            System.out.println(
                    "MaxDocs: " + jogador.getMaxDocs()
            );

            System.out.println(
                    "Risco de ciberpsicose: "
                            + jogador.getChanceCiberpsicose() + "%"
            );

            System.out.println("1 - Atacar");
            System.out.println("2 - Usar MaxDoc");
            System.out.println("3 - Usar habilidade especial");

            System.out.print("Escolha: ");

            int opcao = Main.lerOpcao(scanner);

            // ATAQUE NORMAL

            if (opcao == 1) {

                int dano = inimigo.receberAtaque(
                        jogador.calcularDano(), 0
                );

                System.out.println(
                        "Voce causou " + dano + " de dano!"
                );

                // UTILIZAR MAXDOC

            } else if (opcao == 2) {

                if (!jogador.usarMaxDoc()) {

                    System.out.println(
                            "Nao foi possivel usar MaxDoc."
                    );

                    continue;
                }

                System.out.println("MaxDoc utilizado!");

                // HABILIDADE ESPECIAL

            } else if (opcao == 3) {

                Implante escolhido = escolherHabilidade(
                        jogador, scanner
                );

                if (escolhido == null) {
                    continue;
                }

                if (!usarHabilidade(
                        jogador, inimigo, escolhido, random)) {

                    return false;
                }

            } else {

                System.out.println("Opcao invalida.");
                continue;
            }

            // Inimigos derrotados nao podem atacar.
            if (!inimigo.estaVivo()) {
                break;
            }

            // TURNO DO INIMIGO

            int vidaAnterior = jogador.getVida();

            jogador.receberDano(inimigo.calcularDano());

            System.out.println(
                    inimigo.getNome() + " causou "
                            + (vidaAnterior - jogador.getVida())
                            + " de dano!"
            );
        }

        // VITORIA NO COMBATE

        if (jogador.estaVivo() && !inimigo.estaVivo()) {

            jogador.ganharDinheiro(inimigo.getRecompensa());

            System.out.println(
                    "Inimigo derrotado! Recompensa: E$"
                            + inimigo.getRecompensa()
            );

            return true;
        }

        // DERROTA POR MORTE

        jogador.encerrarPartida(
                Jogador.Status.DERROTA_MORTE
        );

        System.out.println("VOCE MORREU!");

        return false;
    }

    // Exibe as habilidades disponiveis.
    private static Implante escolherHabilidade(
            Jogador jogador, Scanner scanner) {

        ArrayList<Implante> habilidades =
                jogador.getHabilidades();

        if (habilidades.isEmpty()) {

            System.out.println(
                    "Nenhuma habilidade equipada."
            );

            return null;
        }

        System.out.println("\n=== HABILIDADES ===");

        for (int i = 0; i < habilidades.size(); i++) {

            Implante implante = habilidades.get(i);

            String aviso;

            if (implante == Implante.CAPRI) {

                aviso = jogador.isCapriSincronizada()
                        ? "Controle total"
                        : "90% de chance de morte";

            } else {

                aviso = jogador.getChanceCiberpsicose()
                        + "% de ciberpsicose";
            }

            System.out.println(
                    (i + 1) + " - " + implante.getNome()
                            + " | " + aviso
            );
        }

        System.out.print("0 - Voltar\nEscolha: ");

        int opcao = Main.lerOpcao(scanner);

        if (opcao == 0) {
            return null;
        }

        if (opcao < 1 || opcao > habilidades.size()) {

            System.out.println("Opcao invalida.");

            return null;
        }

        return habilidades.get(opcao - 1);
    }

    // Executa a habilidade escolhida.
    static boolean usarHabilidade(
            Jogador jogador,
            Inimigo inimigo,
            Implante implante,
            Random random) throws SQLException {

        // Verifica se a habilidade pode ser utilizada.

        if (implante == null
                || !jogador.estaEquipado(implante)
                || !implante.temHabilidade()
                || jogador.getStatus() != Jogador.Status.EM_ANDAMENTO
                || !jogador.estaVivo()
                || !inimigo.estaVivo()) {

            return false;
        }

        // SISTEMA EXCLUSIVO DA CAPRI

        if (implante == Implante.CAPRI) {

            // Realiza o sorteio somente no primeiro uso.

            if (!jogador.isCapriSincronizada()) {

                if (random.nextInt(100) < 90) {

                    jogador.encerrarPartida(
                            Jogador.Status.DERROTA_CAPRI
                    );

                    System.out.println(
                            "A Capri rejeitou seu corpo. "
                                    + "FIM DE JOGO!"
                    );

                    return false;
                }

                // O jogador sobreviveu.
                jogador.sincronizarCapri();

                if (jogador.getId() > 0) {
                    BancoDados.registrarSincronizacao(jogador);
                }

                System.out.println(
                        "SINCRONIZACAO CONCLUIDA! "
                                + "Voce controla a Capri."
                );
            }

            // CIBERPSICOSE DOS IMPLANTES CONVENCIONAIS

        } else if (random.nextInt(100)
                < jogador.getChanceCiberpsicose()) {

            jogador.encerrarPartida(
                    Jogador.Status.DERROTA_CIBERPSICOSE
            );

            System.out.println(
                    "CIBERPSICOSE! FIM DE JOGO!"
            );

            return false;
        }

        // Mantis Blades ignoram quatro pontos de defesa.

        int penetracao = implante == Implante.MANTIS
                ? 4 : 0;

        // Aplica o dano da habilidade.

        int dano = inimigo.receberAtaque(
                implante.getDanoEspecial(), penetracao
        );

        System.out.println(
                implante.getNome() + " causou "
                        + dano + " de dano!"
        );

        return true;
    }
}