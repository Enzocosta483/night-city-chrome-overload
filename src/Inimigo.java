public abstract class Inimigo extends Personagem {

    private final int recompensa;

    public Inimigo(String nome, int vida, int recompensa) {
        super(nome, vida);
        this.recompensa = recompensa;
    }

    public int getRecompensa() {
        return recompensa;
    }

    public int getDefesa() {
        return 0;
    }

    public int receberAtaque(int dano, int penetracao) {

        if (dano <= 0 || !estaVivo()) {
            return 0;
        }

        int defesaEfetiva = Math.max(
                0, getDefesa() - penetracao
        );

        int danoFinal = Math.max(
                1, dano - defesaEfetiva
        );

        int vidaAnterior = getVida();

        receberDano(danoFinal);

        return vidaAnterior - getVida();
    }
}