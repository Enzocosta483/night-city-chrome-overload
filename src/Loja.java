import java.util.ArrayList;
import java.util.Scanner;

public class Loja {

    public static boolean abrir(Jogador jogador, Scanner scanner) {

        while (true) {

            System.out.println("\n=== RIPPERDOC / LOJA ===");

            System.out.println(
                    "Saldo: E$" + jogador.getDinheiro()
            );

            System.out.println(
                    "HP: " + jogador.getVida()
            );

            System.out.println(
                    "MaxDocs: " + jogador.getMaxDocs()
            );

            System.out.println(
                    "Risco de ciberpsicose: "
                            + jogador.getChanceCiberpsicose() + "%"
            );

            System.out.println("1 - Comprar implante");
            System.out.println("2 - Equipar ou retirar implante");

            System.out.println(
                    "3 - Comprar MaxDoc (E$"
                            + Jogador.PRECO_MAXDOC + ")"
            );

            System.out.println("4 - Salvar e sair");
            System.out.println("0 - Continuar campanha");
            System.out.print("Escolha: ");

            switch (Main.lerOpcao(scanner)) {

                case 1:
                    comprarChrome(jogador, scanner);
                    break;

                case 2:
                    gerenciarChrome(jogador, scanner);
                    break;

                case 3:

                    if (jogador.comprarMaxDoc()) {
                        System.out.println("MaxDoc comprado!");
                    } else {
                        System.out.println("Saldo insuficiente.");
                    }

                    break;

                case 4:
                    return false;

                case 0:
                    return true;

                default:
                    System.out.println("Opcao invalida.");
            }
        }
    }

    // Menu de compra de implantes.
    private static void comprarChrome(
            Jogador jogador, Scanner scanner) {

        Implante[] catalogo = Implante.values();

        System.out.println("\n=== IMPLANTES ===");

        for (int i = 0; i < catalogo.length; i++) {

            Implante implante = catalogo[i];

            System.out.println(
                    (i + 1) + " - " + implante.getNome()
                            + " | E$" + implante.getPreco()
                            + " | risco: " + implante.getRisco() + "%"
                            + " | " + implante.getDescricao()
                            + (jogador.possuiImplante(implante)
                            ? " [COMPRADO]" : "")
            );
        }

        System.out.print("0 - Voltar\nEscolha: ");

        int opcao = Main.lerOpcao(scanner);

        if (opcao == 0) {
            return;
        }

        if (opcao < 1 || opcao > catalogo.length) {

            System.out.println("Opcao invalida.");
            return;
        }

        if (jogador.comprarImplante(catalogo[opcao - 1])) {

            System.out.println("Implante comprado e equipado!");

        } else {

            System.out.println(
                    "Saldo insuficiente ou implante ja comprado."
            );
        }
    }

    // Menu para instalar ou retirar implantes.
    private static void gerenciarChrome(
            Jogador jogador, Scanner scanner) {

        ArrayList<Implante> comprados =
                jogador.getImplantesComprados();

        if (comprados.isEmpty()) {

            System.out.println(
                    "Voce ainda nao possui implantes."
            );

            return;
        }

        System.out.println("\n=== SEUS IMPLANTES ===");

        for (int i = 0; i < comprados.size(); i++) {

            Implante implante = comprados.get(i);

            System.out.println(
                    (i + 1) + " - " + implante.getNome()
                            + (jogador.estaEquipado(implante)
                            ? " [EQUIPADO]" : " [GUARDADO]")
            );
        }

        System.out.print(
                "0 - Voltar\nEscolha qual implante alternar: "
        );

        int opcao = Main.lerOpcao(scanner);

        if (opcao == 0) {
            return;
        }

        if (opcao < 1 || opcao > comprados.size()) {

            System.out.println("Opcao invalida.");
            return;
        }

        Implante escolhido = comprados.get(opcao - 1);

        jogador.alternarImplante(escolhido);

        System.out.println(
                escolhido.getNome()
                        + (jogador.estaEquipado(escolhido)
                        ? " equipado." : " retirado.")
        );
    }
}