package repository;

import model.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;

public class VendaDAO {

    private static final String URL = "jdbc:sqlite:sistema.db";

    // Criação das 3 tabelas necessárias para salvar uma venda completa
    public static void criarTabelas() {
        String sqlVendas =
                "CREATE TABLE IF NOT EXISTS vendas (" +
                        "id_venda TEXT PRIMARY KEY, " +
                        "cpf_cliente TEXT NOT NULL, " +
                        "id_vendedor TEXT NOT NULL, " +
                        "data_venda TEXT NOT NULL" +
                        ");";

        String sqlProdutos =
                "CREATE TABLE IF NOT EXISTS vendas_produtos (" +
                        "id_venda TEXT NOT NULL, " +
                        "id_produto TEXT NOT NULL" +
                        ");";

        String sqlParcelas =
                "CREATE TABLE IF NOT EXISTS vendas_parcelas (" +
                        "id_venda TEXT NOT NULL, " +
                        "numero INTEGER NOT NULL, " +
                        "valor REAL NOT NULL, " +
                        "vencimento TEXT NOT NULL, " +
                        "paga INTEGER NOT NULL" +
                        ");";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlVendas);
            stmt.execute(sqlProdutos);
            stmt.execute(sqlParcelas);
            System.out.println("Tabelas de venda criadas com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao criar tabelas de venda: " + e.getMessage());
        }
    }

    // Salva a venda completa no banco (venda + produtos + parcelas)
    public static void salvarNoBanco(Venda venda) {
        // Salva os dados gerais da venda
        String sqlVenda = "INSERT INTO vendas (id_venda, cpf_cliente, data_venda) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sqlVenda)) {

            pstmt.setString(1, venda.getIdVenda());
            pstmt.setString(2, venda.getCliente().getCpf());
            pstmt.setString(3, venda.getVendedor().getIdVendedor());
            pstmt.setString(3, venda.getDataDeVenda().toString());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao salvar venda: " + e.getMessage());
            return; // Se falhar aqui, não tenta salvar o resto
        }

        //Salva os produtos da venda
        String sqlProduto = "INSERT INTO vendas_produtos (id_venda, id_produto) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sqlProduto)) {

            for (Produto p : venda.getListaDeProdutos()) {
                pstmt.setString(1, venda.getIdVenda());
                pstmt.setString(2, p.getId());
                pstmt.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Erro ao salvar produtos da venda: " + e.getMessage());
        }

        //Salva as parcelas da venda
        String sqlParcela = "INSERT INTO vendas_parcelas (id_venda, numero, valor, vencimento, paga) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sqlParcela)) {

            for (Parcela p : venda.getListaDeParcelas()) {
                pstmt.setString(1, venda.getIdVenda());
                pstmt.setInt(2, p.getNumeroDeParcela());
                pstmt.setDouble(3, p.getValor());
                pstmt.setString(4, p.getDataDeVencimento().toString());
                pstmt.setInt(5, p.isPaga() ? 1 : 0);
                pstmt.executeUpdate();
            }

        } catch (SQLException e) {
            System.out.println("Erro ao salvar parcelas da venda: " + e.getMessage());
        }

        System.out.println("Venda " + venda.getIdVenda() + " salva com sucesso!");
    }

    // Carrega todas as vendas do banco reconstruindo os objetos completos
    public static ArrayList<Venda> carregarDoBanco(ArrayList<Cliente> clientes, ArrayList<Produto> produtos, ArrayList<Vendedor> vendedores) {
        ArrayList<Venda> lista = new ArrayList<>();
        String sql = "SELECT * FROM vendas";

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String idVenda = rs.getString("id_venda");
                String idVendedor = rs.getString("id_vendedor");
                String cpfCliente = rs.getString("cpf_cliente");
                String dataStr = rs.getString("data_venda");

                // Encontra o cliente correspondente na lista
                Cliente clienteDaVenda = null;
                for (Cliente c : clientes) {
                    if (c.getCpf().equals(cpfCliente)) {
                        clienteDaVenda = c;
                        break;
                    }
                }

                if (clienteDaVenda == null) continue;// Pula se cliente não encontrado

                // Encontra o vendedor
                Vendedor vendedorDaVenda = null;
                for (Vendedor v : vendedores) {
                    if (v.getIdVendedor().equals(idVendedor)) {
                        vendedorDaVenda = v;
                        break;
                    }
                }

                // Reconstrói o objeto Venda
                Venda venda = new Venda(idVenda, clienteDaVenda, vendedorDaVenda);
                venda.setDataDeVenda(LocalDate.parse(dataStr));

                // Carrega os produtos dessa venda
                carregarProdutosDaVenda(conn, venda, produtos);

                // Carrega as parcelas dessa venda
                carregarParcelasDaVenda(conn, venda);

                lista.add(venda);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao carregar vendas: " + e.getMessage());
        }
        return lista;
    }

    // Buscando os produtos de uma venda específica
    private static void carregarProdutosDaVenda(Connection conn, Venda venda, ArrayList<Produto> produtos) {
        String sql = "SELECT id_produto FROM vendas_produtos WHERE id_venda = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, venda.getIdVenda());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String idProduto = rs.getString("id_produto");

                for (Produto p : produtos) {
                    if (p.getId().equals(idProduto)) {
                        venda.adicionarProduto(p);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao carregar produtos da venda: " + e.getMessage());
        }
    }

    // Buscando as parcelas de uma venda específica
    private static void carregarParcelasDaVenda(Connection conn, Venda venda) {
        String sql = "SELECT * FROM vendas_parcelas WHERE id_venda = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, venda.getIdVenda());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int numero = rs.getInt("numero");
                double valor = rs.getDouble("valor");
                LocalDate vencimento = LocalDate.parse(rs.getString("vencimento"));
                boolean paga = rs.getInt("paga") == 1;

                venda.getListaDeParcelas().add(new Parcela(numero, valor, vencimento, paga));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao carregar parcelas da venda: " + e.getMessage());
        }
    }

    public static void atualizarParcela(String idVenda, int numeroParcela, boolean paga) {
        String sql = "UPDATE vendas_parcelas SET paga = ? WHERE id_venda = ? AND numero = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, paga ? 1 : 0);
            pstmt.setString(2, idVenda);
            pstmt.setInt(3, numeroParcela);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar parcela: " + e.getMessage());
        }
    }
}