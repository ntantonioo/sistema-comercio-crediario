package repository;

import model.Vendedor;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class VendedorDAO {

    private static final String URL = "jdbc:sqlite:sistema.db";

    // Cria a tabela automaticamente se ela não existir
    public static void criarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS vendedores (" +
                "id_vendedor TEXT PRIMARY KEY, " +
                "nome TEXT NOT NULL" +
                ");";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Erro ao criar tabela de vendedores: " + e.getMessage());
        }
    }

    // Grava um novo vendedor no banco (CREATE)
    public static void salvarNoBanco(Vendedor vendedor) {
        String sql = "INSERT INTO vendedores (id_vendedor, nome) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vendedor.getIdVendedor());
            pstmt.setString(2, vendedor.getNomeVendedor());
            pstmt.executeUpdate();
            System.out.println("Vendedor salvo com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro ao salvar vendedor: " + e.getMessage());
        }
    }

    // Busca todos os vendedores do banco (READ)
    public static ArrayList<Vendedor> carregarDoBanco() {
        ArrayList<Vendedor> lista = new ArrayList<>();
        String sql = "SELECT * FROM vendedores";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id = rs.getString("id_vendedor");
                String nome = rs.getString("nome");
                lista.add(new Vendedor(id, nome));
            }

        } catch (SQLException e) {
            System.out.println("Erro ao carregar vendedores: " + e.getMessage());
        }
        return lista;
    }

    // Remove um vendedor pelo ID (DELETE)
    public static void excluirDoBanco(String idVendedor) {
        String sql = "DELETE FROM vendedores WHERE id_vendedor = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, idVendedor);
            pstmt.executeUpdate();
            System.out.println("Vendedor removido do banco!");

        } catch (SQLException e) {
            System.out.println("Erro ao excluir vendedor: " + e.getMessage());
        }
    }
}