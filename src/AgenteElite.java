public class AgenteElite extends Inimigo {

    private int ataquesRealizados;

    public AgenteElite() {
        super("Agente de Elite da Arasaka", 90, 250);
    }

    @Override
    public int getDefesa() {
        return 4;
    }

    @Override
    public int calcularDano() {

        ataquesRealizados++;

        if (ataquesRealizados % 3 == 0) {
            return 22;
        }

        return 14;
    }
}