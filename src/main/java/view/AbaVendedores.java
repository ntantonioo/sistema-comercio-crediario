package view;

import model.Venda;
import model.Vendedor;
import repository.VendedorDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class AbaVendedores extends JPanel {

    private ArrayList<Vendedor> listaDeVendedores;
    private ArrayList<Venda> historicoDeVendas;
    private DefaultTableModel modeloTabela;

    private JTextField campoId   = new JTextField(10);
    private JTextField campoNome = new JTextField(20);

    public AbaVendedores(ArrayList<Vendedor> listaDeVendedores, ArrayList<Venda> historicoDeVendas) {
        this.listaDeVendedores = listaDeVendedores;
        this.historicoDeVendas = historicoDeVendas;
        setLayout(new BorderLayout(10, 10));

        // --- Formulário ---
        JPanel formulario = new JPanel(new GridLayout(3, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do Vendedor"));

        formulario.add(new JLabel("ID:"));
        formulario.add(campoId);
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);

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
        modeloTabela = new DefaultTableModel(new String[]{"ID", "Nome"}, 0);
        JTable tabela = new JTable(modeloTabela);
        JScrollPane scroll = new JScrollPane(tabela);
        carregarTabela();

        add(topo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // --- Ações ---
        btnCadastrar.addActionListener(e -> cadastrarVendedor());
        btnExcluir.addActionListener(e -> excluirVendedor());
        btnLimpar.addActionListener(e -> limparCampos());

        // Clicar na tabela preenche os campos
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int linha = tabela.getSelectedRow();
                campoId.setText((String) modeloTabela.getValueAt(linha, 0));
                campoNome.setText((String) modeloTabela.getValueAt(linha, 1));
            }
        });
    }

    private void cadastrarVendedor() {
        String id   = campoId.getText().trim();
        String nome = campoNome.getText().trim();

        if (id.isEmpty() || nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        // Verifica ID duplicado
        for (Vendedor v : listaDeVendedores) {
            if (v.getIdVendedor().equals(id)) {
                JOptionPane.showMessageDialog(this, "Já existe um vendedor com esse ID!");
                return;
            }
        }

        Vendedor novo = new Vendedor(id, nome);
        listaDeVendedores.add(novo);
        VendedorDAO.salvarNoBanco(novo);
        carregarTabela();
        limparCampos();
        JOptionPane.showMessageDialog(this, "Vendedor cadastrado com sucesso!");
    }

    private void excluirVendedor() {
        String id = campoId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um vendedor na tabela.");
            return;
        }

        //Verificar se o vendedor possui vendas vinculadas
        for (Venda v : historicoDeVendas) {
            if (v.getVendedor().getIdVendedor().equals(id)) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir! Este vendedor possuí vendas cadastradas.");
                return;
            }
        }

        Vendedor encontrado = null;
        for (Vendedor v : listaDeVendedores) {
            if (v.getIdVendedor().equals(id)) {
                encontrado = v;
                break;
            }
        }

        if (encontrado != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Excluir vendedor " + encontrado.getNomeVendedor() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                listaDeVendedores.remove(encontrado);
                VendedorDAO.excluirDoBanco(id);
                carregarTabela();
                limparCampos();
                JOptionPane.showMessageDialog(this, "Vendedor removido!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vendedor não encontrado.");
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Vendedor v : listaDeVendedores) {
            modeloTabela.addRow(new Object[]{v.getIdVendedor(), v.getNomeVendedor()});
        }
    }

    private void limparCampos() {
        campoId.setText("");
        campoNome.setText("");
    }
}