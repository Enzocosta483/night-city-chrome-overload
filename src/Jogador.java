import java.util.ArrayList;

public class Jogador extends Personagem {

    public enum Status {
        EM_ANDAMENTO,
        VITORIA,
        DERROTA_MORTE,
        DERROTA_CIBERPSICOSE,
        DERROTA_CAPRI
    }

    public static final int PRECO_MAXDOC = 50;

    private int dinheiro = 150;
    private int maxDocs = 2;
    private int capitulo = 1;
    private int id;

    private boolean capriSincronizada = false;

    private Status status = Status.EM_ANDAMENTO;

    private final ArrayList<Implante> implantesComprados =
            new ArrayList<>();

    private final ArrayList<Implante> implantesEquipados =
            new ArrayList<>();

    public Jogador(String nome) {
        super(nome, 100);
    }

    // Calcula o dano normal do jogador.
    @Override
    public int calcularDano() {
        return estaEquipado(Implante.GORILLA) ? 21 : 15;
    }

    // Considera a protecao da Pele Subdermica.
    @Override
    public void receberDano(int dano) {

        if (dano <= 0) {
            return;
        }

        if (estaEquipado(Implante.PELE_SUBDERMICA)) {
            dano = Math.max(0, dano - 4);
        }

        super.receberDano(dano);
    }

    // Getters

    public int getDinheiro() {
        return dinheiro;
    }

    public int getMaxDocs() {
        return maxDocs;
    }

    public int getCapitulo() {
        return capitulo;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isCapriSincronizada() {
        return capriSincronizada;
    }

    // Adiciona recompensas em dinheiro.
    public void ganharDinheiro(int valor) {

        if (valor > 0) {
            dinheiro += valor;
        }
    }

    // Recupera ate 30 pontos de vida.
    public boolean usarMaxDoc() {

        if (!estaVivo() || maxDocs <= 0
                || getVida() == getVidaMaxima()) {

            return false;
        }

        maxDocs--;

        recuperarVida(30);

        return true;
    }

    // Compra uma unidade de MaxDoc.
    public boolean comprarMaxDoc() {

        if (dinheiro < PRECO_MAXDOC) {
            return false;
        }

        dinheiro -= PRECO_MAXDOC;

        maxDocs++;

        return true;
    }

    // Verifica se o jogador possui o implante.
    public boolean possuiImplante(Implante implante) {
        return implantesComprados.contains(implante);
    }

    // Verifica se o implante esta instalado.
    public boolean estaEquipado(Implante implante) {
        return implantesEquipados.contains(implante);
    }

    // Compra e instala um implante.
    public boolean comprarImplante(Implante implante) {

        if (implante == null
                || possuiImplante(implante)
                || dinheiro < implante.getPreco()) {

            return false;
        }

        dinheiro -= implante.getPreco();

        implantesComprados.add(implante);
        implantesEquipados.add(implante);

        return true;
    }

    // Instala ou retira um implante ja comprado.
    public boolean alternarImplante(Implante implante) {

        if (!possuiImplante(implante)) {
            return false;
        }

        if (estaEquipado(implante)) {
            implantesEquipados.remove(implante);
        } else {
            implantesEquipados.add(implante);
        }

        return true;
    }

    // Retorna todos os implantes possuidos.
    public ArrayList<Implante> getImplantesComprados() {
        return new ArrayList<>(implantesComprados);
    }

    // Retorna os implantes instalados.
    public ArrayList<Implante> getImplantesEquipados() {
        return new ArrayList<>(implantesEquipados);
    }

    // Retorna somente habilidades ativas e equipadas.
    public ArrayList<Implante> getHabilidades() {

        ArrayList<Implante> habilidades = new ArrayList<>();

        for (Implante implante : implantesEquipados) {

            if (implante.temHabilidade()) {
                habilidades.add(implante);
            }
        }

        return habilidades;
    }

    // Calcula a chance total de ciberpsicose.
    public int getChanceCiberpsicose() {

        int chance = 0;

        for (Implante implante : implantesEquipados) {
            chance += implante.getRisco();
        }

        return Math.min(100, chance);
    }

    // Registra o controle permanente da Capri.
    public void sincronizarCapri() {
        capriSincronizada = true;
    }

    // Avanca para o proximo capitulo.
    public void avancarCapitulo() {

        if (capitulo < 3
                && status == Status.EM_ANDAMENTO) {

            capitulo++;
        }
    }

    // Registra o resultado final da partida.
    public void encerrarPartida(Status resultado) {

        if (status != Status.EM_ANDAMENTO
                || resultado == Status.EM_ANDAMENTO
                || resultado == null) {

            return;
        }

        status = resultado;

        if (resultado == Status.DERROTA_CAPRI) {
            super.receberDano(getVida());
        }
    }

    public int getId() {
        return id;
    }

    void definirId(int id) {
        this.id = id;
    }

    // Restaura os atributos armazenados no banco.
    void restaurarDados(
            int id,
            int vida,
            int dinheiro,
            int maxDocs,
            int capitulo,
            boolean capriSincronizada,
            Status status) {

        this.id = id;
        restaurarVida(vida);
        this.dinheiro = dinheiro;
        this.maxDocs = maxDocs;
        this.capitulo = capitulo;
        this.capriSincronizada = capriSincronizada;
        this.status = status;
    }

    // Restaura um implante sem cobrar novamente.
    void restaurarImplante(
            Implante implante, boolean equipado) {

        if (!implantesComprados.contains(implante)) {
            implantesComprados.add(implante);
        }

        if (equipado
                && !implantesEquipados.contains(implante)) {

            implantesEquipados.add(implante);
        }
    }
}