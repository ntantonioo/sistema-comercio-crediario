package view;

import model.*;
import repository.VendaDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class AbaParcelas extends JPanel {

    private ArrayList<Venda> historicoDeVendas;
    private DefaultTableModel modeloTabela;
    private JComboBox<String> comboVendas = new JComboBox<>();
    private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Venda vendaAtual = null;

    public AbaParcelas(ArrayList<Venda> historicoDeVendas) {
        this.historicoDeVendas = historicoDeVendas;
        setLayout(new BorderLayout(10, 10));

        // --- Formulário de busca ---
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formulario.setBorder(BorderFactory.createTitledBorder("Buscar Venda"));
        formulario.add(new JLabel("ID da Venda:"));
        formulario.add(comboVendas);
        JButton btnBuscar = new JButton("Buscar");
        formulario.add(btnBuscar);
        carregarCombo();

        // --- Tabela de parcelas ---
        modeloTabela = new DefaultTableModel(
                new String[]{"Nº Parcela", "Vencimento", "Valor", "Status"}, 0) {
            // Impede edição direta na tabela
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabela = new JTable(modeloTabela);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder("Parcelas da Venda"));

        // --- Botão de pagar ---
        JPanel painelBotoes = new JPanel(new FlowLayout());
        JButton btnPagar = new JButton("Dar Baixa na Parcela Selecionada");
        painelBotoes.add(btnPagar);

        add(formulario, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações ---
        btnBuscar.addActionListener(e -> buscarVenda());
        btnPagar.addActionListener(e -> pagarParcela(tabela));
    }

    private void buscarVenda() {
        if (comboVendas.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma venda disponível.");
            return;
        }

        // Pega só o ID que está antes do primeiro " | "
        String itemSelecionado = (String) comboVendas.getSelectedItem();
        String idVenda = itemSelecionado.split(" \\| ")[0];

        vendaAtual = null;
        for (Venda v : historicoDeVendas) {
            if (v.getIdVenda().equals(idVenda)) {
                vendaAtual = v;
                break;
            }
        }

        if (vendaAtual == null) {
            JOptionPane.showMessageDialog(this, "Venda não encontrada.");
            modeloTabela.setRowCount(0);
            return;
        }

        carregarParcelas();
    }

    private void carregarCombo() {
        comboVendas.removeAllItems();
        for (Venda v : historicoDeVendas) {
            comboVendas.addItem(v.getIdVenda() + " | " + v.getCliente().getNomeCliente() + " | " + v.getDataDeVenda().format(fmt));
        }
    }

    public void atualizarCombo() {
        carregarCombo();
    }

    private void pagarParcela(JTable tabela) {
        if (vendaAtual == null) {
            JOptionPane.showMessageDialog(this, "Busque uma venda primeiro.");
            return;
        }

        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma parcela na tabela.");
            return;
        }

        int numeroParcela = (int) modeloTabela.getValueAt(linhaSelecionada, 0);
        Parcela parcelaEncontrada = null;

        for (Parcela p : vendaAtual.getListaDeParcelas()) {
            if (p.getNumeroDeParcela() == numeroParcela) {
                parcelaEncontrada = p;
                break;
            }
        }

        if (parcelaEncontrada == null) {
            JOptionPane.showMessageDialog(this, "Parcela não encontrada.");
            return;
        }

        if (parcelaEncontrada.isPaga()) {
            JOptionPane.showMessageDialog(this, "Esta parcela já foi paga!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmar pagamento da parcela " + numeroParcela + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            parcelaEncontrada.setPaga(true);
            VendaDAO.atualizarParcela(vendaAtual.getIdVenda(), numeroParcela, true);
            carregarParcelas();
            JOptionPane.showMessageDialog(this, "Parcela " + numeroParcela + " paga com sucesso!");
        }
    }

    private void carregarParcelas() {
        modeloTabela.setRowCount(0);

        for (Parcela p : vendaAtual.getListaDeParcelas()) {
            String status = p.isPaga() ? "✅ PAGO" : "⏳ EM ABERTO";
            modeloTabela.addRow(new Object[]{
                    p.getNumeroDeParcela(),
                    p.getDataDeVencimento().format(fmt),
                    String.format("R$ %.2f", p.getValor()),
                    status
            });
        }
    }
}