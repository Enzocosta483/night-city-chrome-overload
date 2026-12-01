import java.sql.*;

public class BancoDados {

    private static final String URL =
            "jdbc:mysql://localhost:3306/night_city_chrome_overload";

    private static final String USUARIO = "nightcity_app";

    // CONEXAO COM O MYSQL

    public static Connection conectar() throws SQLException {

        String senha = System.getenv("NIGHTCITY_DB_PASSWORD");

        if (senha == null || senha.isEmpty()) {
            throw new SQLException(
                    "A senha do MySQL nao foi configurada."
            );
        }

        return DriverManager.getConnection(
                URL, USUARIO, senha
        );
    }

    // CRIAR UMA NOVA PARTIDA

    public static void criarJogador(
            Jogador jogador) throws SQLException {

        String sql = """
                INSERT INTO jogador (
                    nome, vida, dinheiro, maxdocs,
                    capitulo, capri_sincronizada, status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conexao = conectar();
                PreparedStatement comando =
                        conexao.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            preencherDados(comando, jogador);

            comando.executeUpdate();

            try (ResultSet resultado =
                         comando.getGeneratedKeys()) {

                if (!resultado.next()) {
                    throw new SQLException(
                            "Nao foi possivel obter o ID."
                    );
                }

                jogador.definirId(resultado.getInt(1));
            }
        }
    }

    // PREENCHER OS DADOS DO JOGADOR

    private static void preencherDados(
            PreparedStatement comando,
            Jogador jogador) throws SQLException {

        comando.setString(1, jogador.getNome());
        comando.setInt(2, jogador.getVida());
        comando.setInt(3, jogador.getDinheiro());
        comando.setInt(4, jogador.getMaxDocs());
        comando.setInt(5, jogador.getCapitulo());

        comando.setBoolean(
                6, jogador.isCapriSincronizada()
        );

        comando.setString(
                7, jogador.getStatus().name()
        );
    }

    // SALVAR O PROGRESSO DA PARTIDA

    public static void salvarJogador(
            Jogador jogador) throws SQLException {

        String sql = """
                UPDATE jogador
                SET nome = ?,
                    vida = ?,
                    dinheiro = ?,
                    maxdocs = ?,
                    capitulo = ?,
                    capri_sincronizada = ?,
                    status = ?
                WHERE id = ?
                """;

        try (Connection conexao = conectar()) {

            conexao.setAutoCommit(false);

            try {

                try (PreparedStatement comando =
                             conexao.prepareStatement(sql)) {

                    preencherDados(comando, jogador);

                    comando.setInt(8, jogador.getId());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException(
                                "Partida nao encontrada."
                        );
                    }
                }

                salvarImplantes(conexao, jogador);

                conexao.commit();

            } catch (SQLException e) {

                conexao.rollback();
                throw e;
            }
        }

        System.out.println("Progresso salvo no MySQL!");
    }

    // SALVAR O INVENTARIO DE IMPLANTES

    private static void salvarImplantes(
            Connection conexao,
            Jogador jogador) throws SQLException {

        String excluir = """
                DELETE FROM jogador_implante
                WHERE jogador_id = ?
                """;

        try (PreparedStatement comando =
                     conexao.prepareStatement(excluir)) {

            comando.setInt(1, jogador.getId());

            comando.executeUpdate();
        }

        String inserir = """
                INSERT INTO jogador_implante (
                    jogador_id, codigo_implante, equipado
                )
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement comando =
                     conexao.prepareStatement(inserir)) {

            for (Implante implante :
                    jogador.getImplantesComprados()) {

                comando.setInt(1, jogador.getId());

                comando.setString(2, implante.name());

                comando.setBoolean(
                        3, jogador.estaEquipado(implante)
                );

                comando.addBatch();
            }

            comando.executeBatch();
        }
    }

    // LISTAR PARTIDAS DISPONIVEIS

    public static boolean listarPartidas()
            throws SQLException {

        String sql = """
                SELECT id, nome, vida, capitulo
                FROM jogador
                WHERE status = 'EM_ANDAMENTO'
                ORDER BY id
                """;

        boolean encontrou = false;

        try (
                Connection conexao = conectar();
                PreparedStatement comando =
                        conexao.prepareStatement(sql);
                ResultSet resultado =
                        comando.executeQuery()
        ) {

            System.out.println("\n=== PARTIDAS SALVAS ===");

            while (resultado.next()) {

                encontrou = true;

                System.out.println(
                        "ID " + resultado.getInt("id")
                                + " - " + resultado.getString("nome")
                                + " | Capitulo "
                                + resultado.getInt("capitulo")
                                + " | HP: "
                                + resultado.getInt("vida")
                );
            }
        }

        return encontrou;
    }

    // CARREGAR UMA PARTIDA

    public static Jogador carregarJogador(int id)
            throws SQLException {

        String sql = """
                SELECT * FROM jogador
                WHERE id = ?
                AND status = 'EM_ANDAMENTO'
                """;

        try (Connection conexao = conectar()) {

            Jogador jogador;

            try (PreparedStatement comando =
                         conexao.prepareStatement(sql)) {

                comando.setInt(1, id);

                try (ResultSet resultado =
                             comando.executeQuery()) {

                    if (!resultado.next()) {
                        return null;
                    }

                    jogador = new Jogador(
                            resultado.getString("nome")
                    );

                    jogador.restaurarDados(
                            resultado.getInt("id"),
                            resultado.getInt("vida"),
                            resultado.getInt("dinheiro"),
                            resultado.getInt("maxdocs"),
                            resultado.getInt("capitulo"),
                            resultado.getBoolean(
                                    "capri_sincronizada"
                            ),
                            Jogador.Status.valueOf(
                                    resultado.getString("status")
                            )
                    );
                }
            }

            carregarImplantes(conexao, jogador);

            return jogador;

        } catch (IllegalArgumentException e) {

            throw new SQLException(
                    "Dados da partida invalidos.", e
            );
        }
    }

    // CARREGAR OS IMPLANTES

    private static void carregarImplantes(
            Connection conexao,
            Jogador jogador) throws SQLException {

        String sql = """
                SELECT codigo_implante, equipado
                FROM jogador_implante
                WHERE jogador_id = ?
                ORDER BY codigo_implante
                """;

        try (PreparedStatement comando =
                     conexao.prepareStatement(sql)) {

            comando.setInt(1, jogador.getId());

            try (ResultSet resultado =
                         comando.executeQuery()) {

                while (resultado.next()) {

                    Implante implante = Implante.valueOf(
                            resultado.getString(
                                    "codigo_implante"
                            )
                    );

                    boolean equipado =
                            resultado.getBoolean("equipado");

                    jogador.restaurarImplante(
                            implante, equipado
                    );
                }
            }
        }
    }

    // REGISTRAR A SINCRONIZACAO DA CAPRI

    public static void registrarSincronizacao(
            Jogador jogador) throws SQLException {

        String sql = """
                UPDATE jogador
                SET capri_sincronizada = TRUE
                WHERE id = ?
                AND status = 'EM_ANDAMENTO'
                """;

        try (
                Connection conexao = conectar();
                PreparedStatement comando =
                        conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, jogador.getId());

            if (comando.executeUpdate() != 1) {
                throw new SQLException(
                        "Nao foi possivel salvar a sincronizacao."
                );
            }
        }
    }

    // TESTAR A CONEXAO

    public static void testarConexao() {

        String sql = "SELECT COUNT(*) FROM jogador";

        try (
                Connection conexao = conectar();
                PreparedStatement comando =
                        conexao.prepareStatement(sql);
                ResultSet resultado =
                        comando.executeQuery()
        ) {

            System.out.println(
                    "Conexao com o MySQL realizada com sucesso!"
            );

            if (resultado.next()) {

                System.out.println(
                        "Jogadores cadastrados: "
                                + resultado.getInt(1)
                );
            }

        } catch (SQLException e) {

            System.out.println("Erro ao conectar ao MySQL:");
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) {
        testarConexao();
    }
}