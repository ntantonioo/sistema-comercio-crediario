package view;

import model.Produto;
import repository.ProdutoDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class AbaProdutos extends JPanel {

    private ArrayList<Produto> estoqueDeProdutos;
    private DefaultTableModel modeloTabela;

    private JTextField campoId    = new JTextField(10);
    private JTextField campoNome  = new JTextField(20);
    private JTextField campoPreco = new JTextField(10);

    public AbaProdutos(ArrayList<Produto> estoqueDeProdutos) {
        this.estoqueDeProdutos = estoqueDeProdutos;
        setLayout(new BorderLayout(10, 10));

        // --- Formulário ---
        JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do Produto"));

        formulario.add(new JLabel("ID:"));
        formulario.add(campoId);
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Preço (R$):"));
        formulario.add(campoPreco);

        // --- Botões ---
        JPanel painelBotoes = new JPanel(new FlowLayout());
        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnExcluir   = new JButton("Excluir");
        JButton btnLimpar    = new JButton("Limpar");
        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(painelBotoes, BorderLayout.SOUTH);

        // --- Tabela ---
        modeloTabela = new DefaultTableModel(new String[]{"ID", "Nome", "Preço"}, 0);
        JTable tabela = new JTable(modeloTabela);
        JScrollPane scroll = new JScrollPane(tabela);
        carregarTabela();

        add(topo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // --- Ações ---
        btnCadastrar.addActionListener(e -> cadastrarProduto());
        btnExcluir.addActionListener(e -> excluirProduto());
        btnLimpar.addActionListener(e -> limparCampos());

        // Clicar na tabela preenche os campos
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int linha = tabela.getSelectedRow();
                campoId.setText((String) modeloTabela.getValueAt(linha, 0));
                campoNome.setText((String) modeloTabela.getValueAt(linha, 1));
                campoPreco.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
            }
        });
    }

    private void cadastrarProduto() {
        String id    = campoId.getText().trim();
        String nome  = campoNome.getText().trim();
        String precoStr = campoPreco.getText().trim().replace(",", ".");

        if (id.isEmpty() || nome.isEmpty() || precoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        double preco;
        try {
            preco = Double.parseDouble(precoStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço inválido! Use apenas números.");
            return;
        }

        // Verifica ID duplicado
        for (Produto p : estoqueDeProdutos) {
            if (p.getId().equals(id)) {
                JOptionPane.showMessageDialog(this, "Já existe um produto com esse ID!");
                return;
            }
        }

        Produto novo = new Produto(id, nome, preco);
        estoqueDeProdutos.add(novo);
        ProdutoDAO.salvarNoBanco(novo);
        carregarTabela();
        limparCampos();
        JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
    }

    private void excluirProduto() {
        String id = campoId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return;
        }

        Produto encontrado = null;
        for (Produto p : estoqueDeProdutos) {
            if (p.getId().equals(id)) {
                encontrado = p;
                break;
            }
        }

        if (encontrado != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Excluir produto " + encontrado.getNomeProduto() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                estoqueDeProdutos.remove(encontrado);
                ProdutoDAO.excluirDoBanco(id);
                carregarTabela();
                limparCampos();
                JOptionPane.showMessageDialog(this, "Produto removido!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Produto não encontrado.");
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Produto p : estoqueDeProdutos) {
            modeloTabela.addRow(new Object[]{p.getId(), p.getNomeProduto(), p.getPrecoProduto()});
        }
    }

    private void limparCampos() {
        campoId.setText("");
        campoNome.setText("");
        campoPreco.setText("");
    }
}