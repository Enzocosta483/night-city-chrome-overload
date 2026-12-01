import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BancoDados {

    private static final String URL =
            "jdbc:mysql://localhost:3306/night_city_chrome_overload";

    private static final String USUARIO = "nightcity_app";

    // Estabelece a conexao com o MySQL.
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

    // Testa a comunicacao com o banco.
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

            System.out.println(
                    "Erro ao conectar ao MySQL:"
            );

            System.out.println(e.getMessage());
        }
    }

    // Executa um teste independente do jogo.
    public static void main(String[] args) {

        testarConexao();
    }
}