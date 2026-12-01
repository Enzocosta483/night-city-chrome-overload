public enum Implante {

    GORILLA(
            "Bracos Gorilla", 100, 8, 0,
            "+6 de dano normal"
    ),

    PELE_SUBDERMICA(
            "Pele Subdermica", 120, 12, 0,
            "Reduz dano recebido em 4"
    ),

    SANDEVISTAN(
            "Sandevistan", 180, 20, 35,
            "Ataque especial de 35"
    ),

    MANTIS(
            "Mantis Blades", 220, 15, 28,
            "Ataque de 28, ignora 4 de defesa"
    ),

    CAPRI(
            "Capricorn (Capri)", 300, 0, 60,
            "90% de morte no primeiro uso; depois controle total"
    );

    private final String nome;
    private final int preco;
    private final int risco;
    private final int danoEspecial;
    private final String descricao;

    Implante(String nome, int preco, int risco,
             int danoEspecial, String descricao) {

        this.nome = nome;
        this.preco = preco;
        this.risco = risco;
        this.danoEspecial = danoEspecial;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public int getPreco() {
        return preco;
    }

    public int getRisco() {
        return risco;
    }

    public int getDanoEspecial() {
        return danoEspecial;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean temHabilidade() {
        return danoEspecial > 0;
    }
}