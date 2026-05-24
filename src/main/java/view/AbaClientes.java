package view;

import model.Cliente;
import repository.ClienteDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class AbaClientes extends JPanel {

    private ArrayList<Cliente> listaDeClientes;
    private DefaultTableModel modeloTabela;

    // Campos de entrada
    private JTextField campoCpf   = new JTextField(15);
    private JTextField campoNome  = new JTextField(20);
    private JTextField campoCidade = new JTextField(15);

    public AbaClientes(ArrayList<Cliente> listaDeClientes) {
        this.listaDeClientes = listaDeClientes;
        setLayout(new BorderLayout(10, 10));

        // --- Painel de formulário (topo) ---
        JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do Cliente"));

        formulario.add(new JLabel("CPF:"));
        formulario.add(campoCpf);
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Cidade:"));
        formulario.add(campoCidade);

        // --- Painel de botões ---
        JPanel painelBotoes = new JPanel(new FlowLayout());
        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnExcluir   = new JButton("Excluir");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnLimpar    = new JButton("Limpar");
        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnAtualizar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(painelBotoes, BorderLayout.SOUTH);

        // --- Tabela (centro) ---
        modeloTabela = new DefaultTableModel(new String[]{"CPF", "Nome", "Cidade"}, 0);
        JTable tabela = new JTable(modeloTabela);
        JScrollPane scroll = new JScrollPane(tabela);
        carregarTabela();

        add(topo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // --- Ações dos botões ---
        btnCadastrar.addActionListener(e -> cadastrarCliente());
        btnExcluir.addActionListener(e -> excluirCliente());
        btnAtualizar.addActionListener(e -> atualizarCliente());
        btnLimpar.addActionListener(e -> limparCampos());

        // Clicar na tabela preenche os campos
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int linha = tabela.getSelectedRow();
                campoCpf.setText((String) modeloTabela.getValueAt(linha, 0));
                campoNome.setText((String) modeloTabela.getValueAt(linha, 1));
                campoCidade.setText((String) modeloTabela.getValueAt(linha, 2));
            }
        });
    }

    private void cadastrarCliente() {
        String cpf    = campoCpf.getText().trim();
        String nome   = campoNome.getText().trim();
        String cidade = campoCidade.getText().trim();

        if (cpf.isEmpty() || nome.isEmpty() || cidade.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }
        if (!cpfValido(cpf)) {
            JOptionPane.showMessageDialog(this, "CPF inválido! Digite apenas 11 números.");
            return;
        }

        for (Cliente c : listaDeClientes) {
            if (c.getCpf().equals(cpf)) {
                JOptionPane.showMessageDialog(this, "Já existe um cliente cadastrado com esse CPF!");
                return;
            }
        }

        Cliente novo = new Cliente(nome, cpf, cidade);
        listaDeClientes.add(novo);
        ClienteDAO.salvarNoBanco(novo);
        carregarTabela();
        limparCampos();
        JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso!");
    }

    private void excluirCliente() {
        String cpf = campoCpf.getText().trim();
        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return;
        }

        Cliente encontrado = null;
        for (Cliente c : listaDeClientes) {
            if (c.getCpf().equals(cpf)) {
                encontrado = c;
                break;
            }
        }

        if (encontrado != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Excluir cliente " + encontrado.getNomeCliente() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                listaDeClientes.remove(encontrado);
                ClienteDAO.excluirDoBanco(cpf);
                carregarTabela();
                limparCampos();
                JOptionPane.showMessageDialog(this, "Cliente removido!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Cliente não encontrado.");
        }
    }

    private void atualizarCliente() {
        String cpf    = campoCpf.getText().trim();
        String nome   = campoNome.getText().trim();
        String cidade = campoCidade.getText().trim();

        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return;
        }

        for (Cliente c : listaDeClientes) {
            if (c.getCpf().equals(cpf)) {
                c.setNomeCliente(nome);
                c.setCidade(cidade);
                ClienteDAO.atualizarNoBanco(c);
                carregarTabela();
                JOptionPane.showMessageDialog(this, "Cliente atualizado!");
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Cliente não encontrado.");
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Cliente c : listaDeClientes) {
            modeloTabela.addRow(new Object[]{c.getCpf(), c.getNomeCliente(), c.getCidade()});
        }
    }

    private void limparCampos() {
        campoCpf.setText("");
        campoNome.setText("");
        campoCidade.setText("");
    }

    private boolean cpfValido(String cpf) {
        cpf = cpf.replaceAll("[.\\-]", "");
        return cpf.length() == 11 && cpf.matches("\\d+");
    }
}