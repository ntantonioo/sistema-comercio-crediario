package repository;

import model.Cliente;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class ClienteDAO {

    // O link de conexão
    private static final String URL = "jdbc:sqlite:sistema.db";

    // Cria a tabela automaticamente se ela não existir no arquivo .db
    public static void criarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS clientes (" +
                "cpf TEXT PRIMARY KEY, " +
                "nome TEXT NOT NULL, " +
                "cidade TEXT NOT NULL" +
                ");";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println(" Erro ao criar tabela: " + e.getMessage());
        }
    }

    // Grava um novo cliente diretamente no banco (CREATE)
    public static void salvarNoBanco(Cliente cliente) {
        String sql = "INSERT INTO clientes (nome, cpf, cidade) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cliente.getNomeCliente());
            pstmt.setString(2, cliente.getCpf());
            pstmt.setString(3, cliente.getCidade()); // Seu novo atributo!

            pstmt.executeUpdate();
            System.out.println(" Cliente salvo com sucesso no SQLite!");

        } catch (SQLException e) {
            System.out.println("️ Erro ao salvar no banco: " + e.getMessage());
        }
    }

    // Busca todos os clientes salvos para iniciar o sistema (READ)
    public static ArrayList<Cliente> carregarDoBanco() {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nome = rs.getString("nome");
                String cpf = rs.getString("cpf");
                String cidade = rs.getString("cidade");

                // Reconstrói o objeto Cliente trazendo do banco
                lista.add(new Cliente(nome, cpf, cidade));
            }

        } catch (SQLException e) {
            System.out.println("️ Erro ao carregar dados do banco: " + e.getMessage());
        }
        return lista;
    }
    // Atualiza nome e cidade de um cliente existente pelo CPF (UPDATE)
    public static void atualizarNoBanco(Cliente cliente) {
        String sql = "UPDATE clientes SET nome = ?, cidade = ? WHERE cpf = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cliente.getNomeCliente());
            pstmt.setString(2, cliente.getCidade());
            pstmt.setString(3, cliente.getCpf()); // CPF é a chave, não muda

            pstmt.executeUpdate();
            System.out.println("Cliente atualizado com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar no banco: " + e.getMessage());
        }
    }
    // Remove o cliente permanentemente do banco por CPF (DELETE)
    public static void excluirDoBanco(String cpf) {
        String sql = "DELETE FROM clientes WHERE cpf = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cpf);
            pstmt.executeUpdate();
            System.out.println(" Cliente removido do banco de dados!");

        } catch (SQLException e) {
            System.out.println(" Erro ao excluir do banco: " + e.getMessage());
        }
    }
}