package repository;

import model.Produto;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ProdutoDAO {

    private static final String URL = "jdbc:sqlite:sistema.db";

    //Criação automatica da tabela (caso nao exista)
    public static void criarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS produtos (" +
                "id TEXT PRIMARY KEY, " +
                "nome TEXT NOT NULL, " +
                "preco REAL NOT NULL" +
                ");";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Erro ao criar tabela de produtos: " + e.getMessage());
        }
    }

    // Gravação de um novo produto no banco (CREATE)
    public static void salvarNoBanco(Produto produto) {
        String sql = "INSERT INTO produtos (id, nome, preco) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, produto.getId());
            pstmt.setString(2, produto.getNomeProduto());
            pstmt.setDouble(3, produto.getPrecoProduto());

            pstmt.executeUpdate();
            System.out.println("Produto salvo com sucesso no banco!");

        } catch (SQLException e) {
            System.out.println("Erro ao salvar produto: " + e.getMessage());
        }
    }

    // Busca de todos os produtos salvos para iniciar o sistema (READ)
    public static ArrayList<Produto> carregarDoBanco() {
        ArrayList<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id");
                String nome = rs.getString("nome");
                double preco = rs.getDouble("preco");

                lista.add(new Produto(id, nome, preco));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao carregar produtos do banco: " + e.getMessage());
        }
        return lista;
    }

    // Remoção de um produto permanentemente do banco pelo ID (DELETE)
    public static void excluirDoBanco(String id) {
        String sql = "DELETE FROM produtos WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.executeUpdate();
            System.out.println("Produto removido do banco!");

        } catch (SQLException e) {
            System.out.println("Erro ao excluir produto: " + e.getMessage());
        }
    }
}