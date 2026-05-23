package main;

import java.util.ArrayList;
import java.util.Scanner;
import model.*;
import repository.VendaDAO;
import repository.ProdutoDAO;
import repository.ClienteDAO;
import repository.VendedorDAO;
import java.time.format.DateTimeFormatter;

public class Principal {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int opcao;

        ClienteDAO.criarTabela();
        ProdutoDAO.criarTabela();
        VendaDAO.criarTabelas();
        VendedorDAO.criarTabela();
        ArrayList<Cliente> listaDeClientes  = ClienteDAO.carregarDoBanco();
        ArrayList<Produto> estoqueDeProdutos = ProdutoDAO.carregarDoBanco();
        ArrayList<Vendedor> listaDeVendedores = VendedorDAO.carregarDoBanco();
        ArrayList<Venda> historicoDeVendas = VendaDAO.carregarDoBanco(listaDeClientes, estoqueDeProdutos, listaDeVendedores);

        Cliente clienteCadastrado = null;

        do {

            System.out.println("\n=================================================");
            System.out.println("BEM VINDO AO PROGRAMA DO CREDIARIO COMPRE BEM\n" +
                    "=================================================\n" +
                    "1 - Cadastrar Cliente\n" +
                    "2 - Excluir Cliente\n" +
                    "3 - Cadastrar Venda\n" +
                    "4 - Listar Clientes\n" +
                    "5 - Cadastrar Produto no estoque\n" +
                    "6 - Buscar Venda por ID\n" +
                    "7 - Pagar Parcela\n" +
                    "8 - Cadastrar Vendedor\n" +
                    "9 - Atualizar Cliente\n" +
                    "0 - Sair do Sistema\n" +
                    "Escolha a opção de funcionalidade que deseja\n");

            opcao = sc.nextInt();
            sc.nextLine();
            switch (opcao) {

                //Cadastrar cliente
                case 1: {
                    System.out.println("\n[CADASTRANDO CLIENTE]");
                    System.out.println("Digite o nome do cliente: ");
                    String nomeCliente = sc.nextLine();
                    System.out.println("Digite o CPF do cliente: ");
                    String cpf = sc.nextLine();
                    // Confere se o cpf possui a quantidade certas de digitos
                    if (!cpfValido(cpf)) {
                        System.out.println("ERRO: CPF inválido. Digite apenas 11 números");
                        break;
                    }
                    System.out.println("Digite o nome de sua cidade: ");
                    String cidade = sc.nextLine();

                    Cliente novoCliente = new Cliente(nomeCliente, cpf, cidade);
                    listaDeClientes.add(novoCliente);
                    ClienteDAO.salvarNoBanco(novoCliente); // Gravação imediata!
                    System.out.println("  " + nomeCliente + " adicionado com sucesso!");
                    break;
                }
                //Excluir Cliente
                case 2: {
                    System.out.println("[EXCLUINDO CLIENTE]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("A lista está vazia. Nenhum cliente foi encontrado");
                        break;
                    }

                    System.out.println("Digite o CPF do cliente que deseja excluir: ");
                    String cpfParaExcluir = sc.nextLine();
                    // Confere se o cpf possui a quantidade certas de digitos
                    if (!cpfValido(cpfParaExcluir)) {
                        System.out.println("ERRO: CPF inválido. Digite apenas 11 números");
                        break;
                    }

                    Cliente clienteEncontrado = null;

                    for (Cliente c : listaDeClientes) {
                        if (c.getCpf().equals(cpfParaExcluir)) {
                            clienteEncontrado = c;
                            break;
                        }
                    }
                    if (clienteEncontrado != null) {
                        listaDeClientes.remove(clienteEncontrado);
                        ClienteDAO.excluirDoBanco(clienteEncontrado.getCpf());
                        System.out.println("    Cliente " + clienteEncontrado.getNomeCliente() + "  removido(a) com sucesso!");

                    } else {
                        System.out.println("Nao encontramos nenhum cliente com esse CPF " + cpfParaExcluir);
                    }
                    break;
                }
                //Cadastrar Venda
                case 3: {
                    System.out.println("\n[CADASTRANDO UMA NOVA VENDA]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("ERRO: Não há nenhum cliente cadastrado. Para realizar uma venda, cadastre primeiramente o cliente");
                        break;
                    }

                    System.out.println("Digite o CPF do cliente que está comprando");
                    String cpfComprador = sc.nextLine();
                    Cliente clienteEncontrado = null;

                    for (Cliente c : listaDeClientes) {
                        if (c.getCpf().equals(cpfComprador)) {
                            clienteEncontrado = c;
                            break;
                        }
                    }
                    if (clienteEncontrado == null) {
                        System.out.println(" Cliente não encontrado com o CPF informado: " + cpfComprador);
                        break;
                    }

                    String idVenda = "V-" + (int)(Math.random() * 10000);
                    System.out.println("Digite o ID do vendedor responsável pela venda");
                    String idVendedorVenda = sc.nextLine();
                    Vendedor vendedorEncontrado = null;

                    for (Vendedor v : listaDeVendedores) {
                        if (v.getIdVendedor().equals(idVendedorVenda)) {
                            vendedorEncontrado = v;
                            break;
                        }
                    }
                    if (vendedorEncontrado == null) {
                        System.out.println("ERRO: Vendedor não encontrado");
                        break;
                    }
                    //Inicialização da Venda
                    Venda novaVenda = new Venda(idVenda, clienteEncontrado, vendedorEncontrado);

                    System.out.println(" Venda iniciada para " + clienteEncontrado.getNomeCliente());

                    String continuarProdutos;
                    do {
                        System.out.println("\n-----Adicionar Produto à Venda-----");
                        System.out.println("ID do Produto: ");
                        String idBuscado = sc.nextLine();

                        Produto produtoEncontrado = null;

                        for (Produto p : estoqueDeProdutos) {
                            if (p.getId().equals(idBuscado)) {
                                produtoEncontrado = p;
                                break;
                            }
                        }

                        if (produtoEncontrado != null) {
                            novaVenda.adicionarProduto(produtoEncontrado);
                            System.out.println( produtoEncontrado.getNomeProduto() + " adicionado(a) ao carrinho");
                        } else {
                            System.out.println(" ERRO: Produto com o ID: " + idBuscado + " não foi encontrado no estoque");
                        }
                        System.out.println("Deseja adicionar mais algum produto? (S/N)");
                        continuarProdutos = sc.nextLine().toUpperCase();

                    } while (continuarProdutos.equals("S"));

                    //Gerar Crediário (parcelas)
                    System.out.println("\nEm quantas parcelas deseja dividir o crediário?");
                    int qtdParcelas = sc.nextInt();
                    sc.nextLine();

                    historicoDeVendas.add(novaVenda);

                    //Chama o mét0do de gerar parcelas
                    novaVenda.gerarCrediario(qtdParcelas);
                    VendaDAO.salvarNoBanco(novaVenda);

                    System.out.println("===================================================");
                    System.out.println(" VENDA E CREDIÁRIO GERADOS COM SUCESSO!");
                    System.out.println("ID da Venda: " + novaVenda.getIdVenda());
                    System.out.println("Vendedor: " + novaVenda.getVendedor().getNomeVendedor());
                    System.out.println("Cliente: " + novaVenda.getCliente().getNomeCliente());
                    System.out.println("Cidade: " + novaVenda.getCliente().getCidade());
                    System.out.println("Total de Parcelas: " + qtdParcelas);

                    System.out.println("\n--- EXTRATO DAS PARCELAS ---");
                    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    for (Parcela p : novaVenda.getListaDeParcelas()) {
                        System.out.println("Parcela nº " + p.getNumeroDeParcela() +
                                " | Vencimento: " + p.getDataDeVencimento().format(formatador) +
                                " | Valor: R$ " + String.format("%.2f", p.getValor()));
                    }
                    System.out.println("============================================================");
                    break;
                }
                //Listar Clientes
                case 4: {
                    System.out.println("\n[LISTA DE CLIENTES]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("Nenhum cliente foi encontrado");
                    } else {
                        for (Cliente c : listaDeClientes) {
                            System.out.println("Nome: " + c.getNomeCliente() + " | CPF: " + c.getCpf() + " | Cidade: " + c.getCidade());
                        }
                    }
                    break;
                }

                //Cadastrar produto no estoque
                case 5: {
                    System.out.println("\n[CADASTRANDO PRODUTO NO ESTOQUE");
                    System.out.println("Digite o ID do produto (ex:030)");
                    String idProd = sc.nextLine();
                    System.out.println("Digite o nome do produto: ");
                    String nomeProd = sc.nextLine();
                    System.out.println("Digite o preço do produto: ");
                    double precoProd = sc.nextDouble();
                    sc.nextLine();

                    Produto novoProd = new Produto(idProd, nomeProd, precoProd);
                    estoqueDeProdutos.add(novoProd);
                    ProdutoDAO.salvarNoBanco(novoProd);

                    System.out.println(" Produto " + nomeProd + " adicionado(a) ao estoque geral");
                    break;
                }

                case 6: {
                    System.out.println("[CONSULTAR HISTORICO DE VENDAS]");
                    if (historicoDeVendas.isEmpty()) {
                        System.out.println("Nenhuma venda foi realizada no sistema atualmente. Tente realizar uma venda para depois conferir o historico");
                        break;
                    }

                    System.out.println("Digite o ID de Venda (ex: V-123");
                    String idBuscado = sc.nextLine();
                    Venda vendaAchada = null;

                    for (Venda v : historicoDeVendas) {
                        if (v.getIdVenda().equals(idBuscado)) {
                            vendaAchada = v;
                            break;
                        }
                    }

                    if (vendaAchada != null) {
                        System.out.println("\n============================================================");
                        System.out.println("DETALHES DA VENDA: " + vendaAchada.getIdVenda());
                        System.out.println("Cliente: " + vendaAchada.getCliente().getNomeCliente() + " (CPF: " + vendaAchada.getCliente().getCpf() + ")" + " Cidade: " + vendaAchada.getCliente().getCidade());
                        System.out.println("Data: " + vendaAchada.getDataDeVenda());
                        System.out.println("------------------------------------------------------------");
                        System.out.println("PRODUTOS COMPRADOS:");
                        for (Produto prod : vendaAchada.getListaDeProdutos()) {
                            System.out.println("- " + prod.getNomeProduto() + " | R$ " + String.format("%.2f", prod.getPrecoProduto()));
                        }
                        System.out.println("------------------------------------------------------------");
                        System.out.println("EXTRATO DAS PARCELAS:");
                        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        for (Parcela p : vendaAchada.getListaDeParcelas()) {
                            System.out.println("Parcela Nº: " + p.getNumeroDeParcela() +
                                    " | Vencimento: " + p.getDataDeVencimento().format(formatador) +
                                    " | Valor: R$ " + String.format("%.2f", p.getValor()));
                        }
                        System.out.println("============================================================");
                    } else {
                        System.out.println("Venda com o ID '" + idBuscado + "' não foi encontrada.");
                    }
                    break;
                }

                case 7: {
                    System.out.println("\n[PAGAMENTO DE PARCELA]");
                    if (historicoDeVendas.isEmpty()) {
                        System.out.println("Nenhuma venda foi realizada no sistema até agora!");
                        break;
                    }

                    System.out.println("Digite o ID da Venda (ex: V-123)");
                    String idVendaBuscada = sc.nextLine();
                    Venda vendaSelecionada = null;

                    for (Venda v : historicoDeVendas) {
                        if (v.getIdVenda().equals(idVendaBuscada)) {
                            vendaSelecionada = v;
                            break;
                        }
                    }
                    if (vendaSelecionada == null) {
                        System.out.println("ERRO: Venda não encontrada.");
                        break;
                    }
                    System.out.println("\n---  SITUAÇÃO DAS PARCELAS DA VENDA: " + vendaSelecionada.getIdVenda() + " ---");
                    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                    for (Parcela p : vendaSelecionada.getListaDeParcelas()) {
                        //operador condicional simples para mostrar "PAGO" ou "EM ABERTO"
                        String status = p.isPaga() ? " PAGO" : " EM ABERTO";
                        System.out.println("Parcela Nº: " + p.getNumeroDeParcela() +
                                " | Vencimento: " + p.getDataDeVencimento().format(formatador) +
                                " | Valor: R$ " + String.format("%.2f", p.getValor()) +
                                " | Estado: " + status);
                    }
                    System.out.println("\nDigite o número da parcela que deseja dar baixa?");
                    int numParcelaDesejada = sc.nextInt();
                    sc.nextLine();

                    Parcela parcelaEncontrada = null;
                    for (Parcela p : vendaSelecionada.getListaDeParcelas()) {
                        if (p.getNumeroDeParcela() == numParcelaDesejada) {
                            parcelaEncontrada = p;
                            break;
                        }
                    }
                    if (parcelaEncontrada != null) {
                        if (parcelaEncontrada.isPaga()) {
                            System.out.println("Está Parcela já foi paga anteriormente");
                        } else {
                            parcelaEncontrada.setPaga(true);
                            VendaDAO.atualizarParcela(vendaSelecionada.getIdVenda(), numParcelaDesejada, true);
                            System.out.println(" Sucesso! Parcela Nº " + numParcelaDesejada + " foi paga");
                        }
                    } else {
                        System.out.println("Número de parcela inválido para esta venda");
                    }
                    break;
                }

                case 8: {
                     System.out.println("\n[CADASTRANDO VENDEDOR]");
                     System.out.println("Digite o ID do vendedor (Ex: VD-01):");
                     String idVend = sc.nextLine();
                     System.out.println("Digite o nome do vendedor:");
                     String nomeVend = sc.nextLine();

                     Vendedor novoVendedor = new Vendedor(idVend, nomeVend);
                     listaDeVendedores.add(novoVendedor);
                     VendedorDAO.salvarNoBanco(novoVendedor);
                     System.out.println("Vendedor " + nomeVend + " cadastrado com sucesso.");
                     break;
                }

                case 9: {
                    System.out.println("\n[ATUALIZAR CLIENTE]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("Nenhum cliente cadastrado.");
                        break;
                    }

                    System.out.println("Digite o CPF do cliente que deseja atualizar: ");
                    String cpfAtualizar = sc.nextLine();
                    // Confere se o cpf possui a quantidade certas de digitos
                    if (!cpfValido(cpfAtualizar)) {
                        System.out.println("ERRO: CPF inválido. Digite apenas 11 números.");
                        break;
                    }
                    Cliente clienteAtualizar = null;

                    for (Cliente c : listaDeClientes) {
                        if (c.getCpf().equals(cpfAtualizar)) {
                            clienteAtualizar = c;
                            break;
                        }
                    }

                    if (clienteAtualizar == null) {
                        System.out.println("ERRO: Cliente com CPF " + cpfAtualizar + "Não encontrado.");
                        break;
                    }

                    System.out.println("Cliente encontrado: " + clienteAtualizar.getNomeCliente());
                    System.out.println("Digite o novo nome (ou pressione Enter para manter o atual)");
                    String novoNome = sc.nextLine();
                    if (!novoNome.isEmpty()) {
                        clienteAtualizar.setNomeCliente(novoNome);
                    }

                    System.out.println("Digite a nova cidade (ou pressione Enter para manter a atual)");
                    String novaCidade = sc.nextLine();
                    if (!novaCidade.isEmpty()) {
                        clienteAtualizar.setCidade(novaCidade);
                    }

                    ClienteDAO.atualizarNoBanco(clienteAtualizar);
                    System.out.println("Cliente " + clienteAtualizar.getNomeCliente() + " atualizado com sucesso!");
                    break;
                }

                case 0: {
                    System.out.println("SAINDO DO SISTEMA DO CREDIÁRIO COMPRE-BEM. Obrigado!");
                    break;
                }
                default: {
                    System.out.println("Opção Invalida! Tente Novamente.");
                    break;
                }
            }
        } while (opcao != 0);
        sc.close();
    }

    public static boolean cpfValido(String cpf) {
        //Remoção de pontos e traços
        cpf = cpf.replaceAll("[.\\-]", "");
        //Confirmação dos 11 caracteres e só numeros
        return cpf.length() == 11 && cpf.matches("\\d+");
    }

}
