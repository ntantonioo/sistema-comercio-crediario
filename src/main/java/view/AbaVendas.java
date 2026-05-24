package view;

import model.*;
import repository.VendaDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class AbaVendas extends JPanel {

    private ArrayList<Cliente> listaDeClientes;
    private ArrayList<Produto> estoqueDeProdutos;
    private ArrayList<Vendedor> listaDeVendedores;
    private ArrayList<Venda> historicoDeVendas;
    private AbaParcelas abaParcelas;

    private DefaultTableModel modeloTabela;
    private DefaultTableModel modeloProdutosVenda;

    private JTextField campoCpfCliente   = new JTextField(15);
    private JTextField campoIdVendedor   = new JTextField(10);
    private JTextField campoIdProduto    = new JTextField(10);
    private JTextField campoParcelas     = new JTextField(5);

    private ArrayList<Produto> produtosDaVenda = new ArrayList<>();

    public AbaVendas(ArrayList<Cliente> clientes, ArrayList<Produto> produtos,
                     ArrayList<Vendedor> vendedores, ArrayList<Venda> vendas, AbaParcelas abaParcelas) {
        this.listaDeClientes   = clientes;
        this.estoqueDeProdutos = produtos;
        this.listaDeVendedores = vendedores;
        this.historicoDeVendas = vendas;
        this.abaParcelas = abaParcelas;

        setLayout(new BorderLayout(10, 10));

        // --- Formulário de nova venda ---
        JPanel formulario = new JPanel(new GridLayout(5, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Nova Venda"));

        formulario.add(new JLabel("CPF do Cliente:"));
        formulario.add(campoCpfCliente);
        formulario.add(new JLabel("ID do Vendedor:"));
        formulario.add(campoIdVendedor);
        formulario.add(new JLabel("ID do Produto:"));

        JPanel painelProduto = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton btnAdicionarProduto = new JButton("+ Adicionar");
        painelProduto.add(campoIdProduto);
        painelProduto.add(btnAdicionarProduto);
        formulario.add(painelProduto);

        formulario.add(new JLabel("Nº de Parcelas:"));
        formulario.add(campoParcelas);

        // --- Tabela de produtos adicionados à venda atual ---
        modeloProdutosVenda = new DefaultTableModel(new String[]{"ID", "Produto", "Preço"}, 0);
        JTable tabelaProdutos = new JTable(modeloProdutosVenda);
        tabelaProdutos.setPreferredScrollableViewportSize(new Dimension(400, 80));
        JScrollPane scrollProdutos = new JScrollPane(tabelaProdutos);
        scrollProdutos.setBorder(BorderFactory.createTitledBorder("Produtos no carrinho"));

        // --- Botão de finalizar venda ---
        JPanel painelBotoes = new JPanel(new FlowLayout());
        JButton btnFinalizar = new JButton("Finalizar Venda");
        JButton btnLimpar    = new JButton("Limpar");
        painelBotoes.add(btnFinalizar);
        painelBotoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.NORTH);
        topo.add(scrollProdutos, BorderLayout.CENTER);
        topo.add(painelBotoes, BorderLayout.SOUTH);

        // --- Tabela de histórico de vendas ---
        modeloTabela = new DefaultTableModel(new String[]{"ID Venda", "Cliente", "Vendedor", "Data", "Parcelas"}, 0);
        JTable tabelaVendas = new JTable(modeloTabela);
        JScrollPane scrollVendas = new JScrollPane(tabelaVendas);
        scrollVendas.setBorder(BorderFactory.createTitledBorder("Histórico de Vendas"));
        carregarTabela();

        add(topo, BorderLayout.NORTH);
        add(scrollVendas, BorderLayout.CENTER);

        // --- Ações ---
        btnAdicionarProduto.addActionListener(e -> adicionarProduto());
        btnFinalizar.addActionListener(e -> finalizarVenda());
        btnLimpar.addActionListener(e -> limparCampos());
    }

    private void adicionarProduto() {

        if (estoqueDeProdutos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum produto cadastrado no estoque ");
            return;
        }

        String idProduto = campoIdProduto.getText().trim();
        if (idProduto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o ID do produto.");
            return;
        }

        for (Produto p : estoqueDeProdutos) {
            if (p.getId().equals(idProduto)) {
                produtosDaVenda.add(p);
                modeloProdutosVenda.addRow(new Object[]{
                        p.getId(), p.getNomeProduto(),
                        String.format("R$ %.2f", p.getPrecoProduto())
                });
                campoIdProduto.setText("");
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Produto não encontrado no estoque.");
    }

    private void finalizarVenda() {
        String cpf        = campoCpfCliente.getText().trim();
        String idVendedor = campoIdVendedor.getText().trim();
        String parcelasStr = campoParcelas.getText().trim();

        if (cpf.isEmpty() || idVendedor.isEmpty() || parcelasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha CPF, vendedor e número de parcelas.");
            return;
        }
        if (produtosDaVenda.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione ao menos um produto à venda.");
            return;
        }

        // Busca cliente
        Cliente clienteEncontrado = null;
        for (Cliente c : listaDeClientes) {
            if (c.getCpf().equals(cpf)) {
                clienteEncontrado = c;
                break;
            }
        }
        if (clienteEncontrado == null) {
            JOptionPane.showMessageDialog(this, "Cliente não encontrado.");
            return;
        }

        // Busca vendedor
        Vendedor vendedorEncontrado = null;
        for (Vendedor v : listaDeVendedores) {
            if (v.getIdVendedor().equals(idVendedor)) {
                vendedorEncontrado = v;
                break;
            }
        }
        if (vendedorEncontrado == null) {
            JOptionPane.showMessageDialog(this, "Vendedor não encontrado.");
            return;
        }

        int qtdParcelas;
        try {
            qtdParcelas = Integer.parseInt(parcelasStr);
            if (qtdParcelas <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Número de parcelas inválido.");
            return;
        }

        // Cria a venda
        String idVenda = "V-" + System.currentTimeMillis();
        Venda novaVenda = new Venda(idVenda, clienteEncontrado, vendedorEncontrado);

        for (Produto p : produtosDaVenda) {
            novaVenda.adicionarProduto(p);
        }

        novaVenda.gerarCrediario(qtdParcelas);
        historicoDeVendas.add(novaVenda);
        VendaDAO.salvarNoBanco(novaVenda);
        abaParcelas.atualizarCombo();

        // Monta resumo das parcelas
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder resumo = new StringBuilder();
        resumo.append("Venda ").append(idVenda).append(" gerada!\n\n");
        resumo.append("Cliente: ").append(clienteEncontrado.getNomeCliente()).append("\n");
        resumo.append("Vendedor: ").append(vendedorEncontrado.getNomeVendedor()).append("\n\n");
        resumo.append("--- PARCELAS ---\n");
        for (Parcela p : novaVenda.getListaDeParcelas()) {
            resumo.append("Parcela ").append(p.getNumeroDeParcela())
                    .append(" | Venc: ").append(p.getDataDeVencimento().format(fmt))
                    .append(" | R$ ").append(String.format("%.2f", p.getValor()))
                    .append("\n");
        }

        JOptionPane.showMessageDialog(this, resumo.toString());
        carregarTabela();
        limparCampos();
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Venda v : historicoDeVendas) {
            modeloTabela.addRow(new Object[]{
                    v.getIdVenda(),
                    v.getCliente().getNomeCliente(),
                    v.getVendedor() != null ? v.getVendedor().getNomeVendedor() : "N/A",
                    v.getDataDeVenda().format(fmt),
                    v.getListaDeParcelas().size()
            });
        }
    }

    private void limparCampos() {
        campoCpfCliente.setText("");
        campoIdVendedor.setText("");
        campoIdProduto.setText("");
        campoParcelas.setText("");
        produtosDaVenda.clear();
        modeloProdutosVenda.setRowCount(0);
    }
}