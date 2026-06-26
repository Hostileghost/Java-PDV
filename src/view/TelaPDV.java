package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import model.Produto;
import model.ItemVenda;
import model.Venda;
import service.Caixa;

public class TelaPDV extends JFrame {

    // Variáveis do sistema
    private ArrayList<Produto> estoque = new ArrayList<>();
    private ArrayList<Venda> historicoVendas = new ArrayList<>(); // NÍVEL 4: Histórico
    private ArrayList<String> clientesCadastrados = new ArrayList<>(); // NÍVEL 1: Clientes
    private Venda vendaAtual = new Venda();
    private Caixa caixa = new Caixa();

    private double saldoCaixaFisico = 0.0; // NÍVEL 3: Controle de Caixa
    private String operadorLogado = "Não autenticado"; // NÍVEL 3: Operador

    // Componentes do Cadastro de Produtos
    private JTextField txtCodigo, txtNome, txtPreco, txtEstoque;
    private JButton btnCadastrar;
    private JTable tabelaProdutos;
    private javax.swing.table.DefaultTableModel modeloTabelaProdutos;

    // Componentes do Carrinho e Venda
    private JTextField txtCodigoVenda, txtQuantidadeVenda;
    private JButton btnAdicionarItem, btnPesquisarProduto; // NÍVEL 1: Pesquisa
    private JTable tabelaCarrinho;
    private javax.swing.table.DefaultTableModel modeloTabelaCarrinho;

    // Componentes Extras (Cliente, Operador, Histórico)
    private JComboBox<String> cbClientes; // NÍVEL 1: Seleção de Cliente
    private JTextField txtNovoClienteNome, txtNovoClienteCPF;
    private JButton btnCadastrarCliente;
    private JLabel lblOperador;
    private JButton btnVerHistorico, btnVerSaldoCaixa;

    // Componentes do Painel Financeiro
    private JLabel lblSubtotal, lblTotal, lblTroco;
    private JTextField txtDesconto, txtValorPago;
    private JComboBox<String> cbTipoDesconto; // NÍVEL 2: % ou R$

    // Botões de Ação do Financeiro
    private JButton btnNovaVenda;
    private JButton btnFinalizarVenda;
    private JButton btnCancelarVenda;

    // Construtor
    public TelaPDV() {
        // NÍVEL 3: Sistema de Login antes de abrir a tela principal
        realizarLogin();

        setTitle("Sistema PDV Ultimate - Operador: " + operadorLogado);
        setSize(1000, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Inicializa dados padrão para testes rápidos
        clientesCadastrados.add("Consumidor Final (Sem CPF)");

        // 1. PAINEL SUPERIOR: ESTOQUE + CADASTRO CLIENTE

        JPanel painelSuperior = new JPanel(new GridLayout(1, 2, 10, 10));

        // Bloco A: Cadastro de Produtos
        JPanel painelCadastroProd = new JPanel(new BorderLayout(5, 5));
        painelCadastroProd.setBorder(BorderFactory.createTitledBorder("1. Cadastro de Produtos"));
        JPanel formProd = new JPanel(new GridLayout(2, 4, 5, 5));
        txtCodigo = new JTextField(); txtNome = new JTextField(); txtPreco = new JTextField(); txtEstoque = new JTextField();
        btnCadastrar = new JButton("Cadastrar");
        formProd.add(new JLabel("Cód:")); formProd.add(new JLabel("Nome:")); formProd.add(new JLabel("Preço:")); formProd.add(new JLabel("Estoque:"));
        formProd.add(txtCodigo); formProd.add(txtNome); formProd.add(txtPreco); formProd.add(txtEstoque);
        painelCadastroProd.add(formProd, BorderLayout.CENTER);
        painelCadastroProd.add(btnCadastrar, BorderLayout.SOUTH);

        // Bloco B: Cadastro de Clientes (NÍVEL 1)
        JPanel painelCadastroCliente = new JPanel(new BorderLayout(5, 5));
        painelCadastroCliente.setBorder(BorderFactory.createTitledBorder("2. Cadastro de Clientes"));
        JPanel formCliente = new JPanel(new GridLayout(2, 2, 5, 5));
        txtNovoClienteNome = new JTextField(); txtNovoClienteCPF = new JTextField();
        btnCadastrarCliente = new JButton("Cadastrar Cliente");
        formCliente.add(new JLabel("Nome do Cliente:")); formCliente.add(new JLabel("CPF:"));
        formCliente.add(txtNovoClienteNome); formCliente.add(txtNovoClienteCPF);
        painelCadastroCliente.add(formCliente, BorderLayout.CENTER);
        painelCadastroCliente.add(btnCadastrarCliente, BorderLayout.SOUTH);

        painelSuperior.add(painelCadastroProd);
        painelSuperior.add(painelCadastroCliente);

        // Tabela de estoque visível
        modeloTabelaProdutos = new javax.swing.table.DefaultTableModel(new String[]{"Código", "Produto", "Preço", "Estoque"}, 0);
        tabelaProdutos = new JTable(modeloTabelaProdutos);
        JScrollPane scrollProd = new JScrollPane(tabelaProdutos);
        scrollProd.setPreferredSize(new Dimension(950, 120));

        JPanel painelNorteCompleto = new JPanel(new BorderLayout(5, 5));
        painelNorteCompleto.add(painelSuperior, BorderLayout.NORTH);
        painelNorteCompleto.add(scrollProd, BorderLayout.CENTER);

        // 2. PAINEL CENTRAL: CARRINHO E VENDAS

        JPanel painelCentralCompleto = new JPanel(new BorderLayout(5, 5));
        painelCentralCompleto.setBorder(BorderFactory.createTitledBorder("3. Operação de Venda"));

        JPanel formVenda = new JPanel(new GridLayout(1, 8, 5, 5));
        txtCodigoVenda = new JTextField();
        btnPesquisarProduto = new JButton("🔍"); // NÍVEL 1
        txtQuantidadeVenda = new JTextField("1");
        cbClientes = new JComboBox<>(new DefaultComboBoxModel<>(clientesCadastrados.toArray(new String[0])));
        btnAdicionarItem = new JButton("Adicionar");

        formVenda.add(new JLabel("Cód. Prod:")); formVenda.add(txtCodigoVenda);
        formVenda.add(btnPesquisarProduto);
        formVenda.add(new JLabel("Qtd:")); formVenda.add(txtQuantidadeVenda);
        formVenda.add(new JLabel("Cliente:")); formVenda.add(cbClientes);
        formVenda.add(btnAdicionarItem);

        modeloTabelaCarrinho = new javax.swing.table.DefaultTableModel(new String[]{"Produto", "Qtd", "Preço Unit.", "Subtotal"}, 0);
        tabelaCarrinho = new JTable(modeloTabelaCarrinho);
        JScrollPane scrollCarrinho = new JScrollPane(tabelaCarrinho);

        painelCentralCompleto.add(formVenda, BorderLayout.NORTH);
        painelCentralCompleto.add(scrollCarrinho, BorderLayout.CENTER);


        // 3. PAINEL INFERIOR: FINANCEIRO E CAIXA

        JPanel painelFinanceiroForm = new JPanel(new GridLayout(3, 4, 10, 10));
        painelFinanceiroForm.setBorder(BorderFactory.createTitledBorder("4. Fechamento de Caixa & Financeiro"));

        lblSubtotal = new JLabel("SUBTOTAL: R$ 0,00", SwingConstants.CENTER);
        lblSubtotal.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel painelDescontoOpcao = new JPanel(new BorderLayout(2, 2));
        txtDesconto = new JTextField("0.00");
        cbTipoDesconto = new JComboBox<>(new String[]{"R$", "%"}); // NÍVEL 2
        painelDescontoOpcao.add(txtDesconto, BorderLayout.CENTER);
        painelDescontoOpcao.add(cbTipoDesconto, BorderLayout.EAST);
        painelDescontoOpcao.setBorder(BorderFactory.createTitledBorder("Desconto"));

        lblTotal = new JLabel("TOTAL: R$ 0,00", SwingConstants.CENTER);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(Color.BLUE);

        txtValorPago = new JTextField();
        txtValorPago.setBorder(BorderFactory.createTitledBorder("Valor Pago (R$)"));

        lblTroco = new JLabel("TROCO: R$ 0,00", SwingConstants.CENTER);
        lblTroco.setFont(new Font("Arial", Font.BOLD, 18));
        lblTroco.setForeground(new Color(0, 128, 0));

        btnNovaVenda = new JButton("Nova Venda");
        btnFinalizarVenda = new JButton("Finalizar Venda");
        btnCancelarVenda = new JButton("Cancelar Venda");

        btnVerHistorico = new JButton("Ver Histórico (Nível 4)");
        btnVerSaldoCaixa = new JButton("Saldo do Caixa (Nível 3)");
        lblOperador = new JLabel("Op: " + operadorLogado, SwingConstants.CENTER);

        // Adicionando tudo na grade financeira
        painelFinanceiroForm.add(lblSubtotal);
        painelFinanceiroForm.add(painelDescontoOpcao);
        painelFinanceiroForm.add(lblTotal);
        painelFinanceiroForm.add(txtValorPago);

        painelFinanceiroForm.add(lblTroco);
        painelFinanceiroForm.add(btnNovaVenda);
        painelFinanceiroForm.add(btnFinalizarVenda);
        painelFinanceiroForm.add(btnCancelarVenda);

        painelFinanceiroForm.add(btnVerHistorico);
        painelFinanceiroForm.add(btnVerSaldoCaixa);
        painelFinanceiroForm.add(lblOperador);
        painelFinanceiroForm.add(new JLabel(""));

        // POSICIONANDO OS TRÊS BLOCOS NA JANELA PRINCIPAL
        add(painelNorteCompleto, BorderLayout.NORTH);
        add(painelCentralCompleto, BorderLayout.CENTER);
        add(painelFinanceiroForm, BorderLayout.SOUTH);


        // 4. AÇÕES DOS BOTÕES

        btnCadastrar.addActionListener(e -> cadastrarProduto());
        btnCadastrarCliente.addActionListener(e -> cadastrarCliente());
        btnPesquisarProduto.addActionListener(e -> abrirJanelaPesquisa());
        btnAdicionarItem.addActionListener(e -> adicionarItemAoCarrinho());
        btnFinalizarVenda.addActionListener(e -> finalizarVenda());
        btnNovaVenda.addActionListener(e -> limparParaNovaVenda());

        btnCancelarVenda.addActionListener(e -> {
            limparParaNovaVenda();
            JOptionPane.showMessageDialog(this, "Venda Cancelada!");
        });

        btnVerSaldoCaixa.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Saldo em Dinheiro no Caixa: R$ " + String.format("%.2f", saldoCaixaFisico));
        });

        btnVerHistorico.addActionListener(e -> mostrarHistoricoJanela());
    }


    // RECURSOS E MÉTODOS DE LÓGICA DO SISTEMA

    private void realizarLogin() {
        JTextField usuarioField = new JTextField();
        JPasswordField senhaField = new JPasswordField();
        Object[] message = {"Usuário:", usuarioField, "Senha:", senhaField};

        int option = JOptionPane.showConfirmDialog(null, message, "Login do Operador (Nível 3)", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String user = usuarioField.getText();
            String senha = new String(senhaField.getPassword());
            if (user.equalsIgnoreCase("admin") && senha.equals("123")) {
                operadorLogado = user.toUpperCase();
            } else {
                JOptionPane.showMessageDialog(null, "Login inválido! Acesso como OPERADOR PADRÃO.");
                operadorLogado = "OPERADOR PADRÃO";
            }
        } else {
            System.exit(0);
        }
    }

    private void cadastrarProduto() {
        try {
            int codigo = Integer.parseInt(txtCodigo.getText());
            String nome = txtNome.getText();
            double preco = Double.parseDouble(txtPreco.getText());
            int qtdEstoque = Integer.parseInt(txtEstoque.getText());

            Produto novo = new Produto(codigo, nome, preco, qtdEstoque);
            estoque.add(novo);
            modeloTabelaProdutos.addRow(new Object[]{codigo, nome, "R$ " + preco, qtdEstoque});

            txtCodigo.setText(""); txtNome.setText(""); txtPreco.setText(""); txtEstoque.setText("");
            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Erro no formato dos dados informados.");
        }
    }

    private void cadastrarCliente() {
        String nome = txtNovoClienteNome.getText().trim();
        String cpf = txtNovoClienteCPF.getText().trim();
        if (nome.isEmpty() || cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha nome e CPF do cliente.");
            return;
        }
        String dadosCliente = nome + " (CPF: " + cpf + ")";
        clientesCadastrados.add(dadosCliente);
        cbClientes.setModel(new DefaultComboBoxModel<>(clientesCadastrados.toArray(new String[0])));
        txtNovoClienteNome.setText(""); txtNovoClienteCPF.setText("");
        JOptionPane.showMessageDialog(this, "Cliente registrado com sucesso!");
    }

    private void abrirJanelaPesquisa() {
        if (estoque.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Estoque vazio!");
            return;
        }
        JDialog janela = new JDialog(this, "Pesquisar Produtos", true);
        janela.setSize(400, 300);
        janela.setLocationRelativeTo(this);

        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        for (Produto p : estoque) m.addElement(p.getCodigo() + " - " + p.getNome() + " (R$ " + p.getPreco() + ")");
        JList<String> lista = new JList<>(m);
        JButton btnSel = new JButton("Selecionar");

        btnSel.addActionListener(e -> {
            if(lista.getSelectedIndex() >= 0){
                txtCodigoVenda.setText(estoque.get(lista.getSelectedIndex()).getCodigo() + "");
                janela.dispose();
            }
        });
        janela.add(new JScrollPane(lista), BorderLayout.CENTER);
        janela.add(btnSel, BorderLayout.SOUTH);
        janela.setVisible(true);
    }

    private void adicionarItemAoCarrinho() {
        try {
            int codigoBuscado = Integer.parseInt(txtCodigoVenda.getText());
            int quantidade = Integer.parseInt(txtQuantidadeVenda.getText());
            Produto produtoEncontrado = null;

            for (Produto p : estoque) {
                if (p.getCodigo() == codigoBuscado) {
                    produtoEncontrado = p;
                    break;
                }
            }

            if (produtoEncontrado == null || produtoEncontrado.getEstoque() < quantidade) {
                JOptionPane.showMessageDialog(this, "Produto indisponível ou estoque insuficiente!");
                return;
            }

            ItemVenda novoItem = new ItemVenda(produtoEncontrado, quantidade);
            vendaAtual.adicionarItem(novoItem);
            modeloTabelaCarrinho.addRow(new Object[]{produtoEncontrado.getNome(), quantidade, "R$ " + produtoEncontrado.getPreco(), "R$ " + novoItem.getSubtotal()});

            double subtotal = vendaAtual.calcularTotal();
            lblSubtotal.setText("SUBTOTAL: R$ " + String.format("%.2f", subtotal));
            recalcularTotalExibido();

            txtCodigoVenda.setText(""); txtQuantidadeVenda.setText("1");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dados inválidos para inserção.");
        }
    }

    private void recalcularTotalExibido() {
        double subtotal = vendaAtual.calcularTotal();
        double descDigitado = Double.parseDouble(txtDesconto.getText().isEmpty() ? "0" : txtDesconto.getText());
        double totalComDesconto = subtotal;

        if (cbTipoDesconto.getSelectedItem().toString().equals("R$")) {
            totalComDesconto -= descDigitado;
        } else {
            totalComDesconto -= (subtotal * (descDigitado / 100.0));
        }
        lblTotal.setText("TOTAL: R$ " + String.format("%.2f", Math.max(0, totalComDesconto)));
    }

    private void finalizarVenda() {
        try {
            double subtotal = vendaAtual.calcularTotal();
            if (subtotal == 0) return;

            double descDigitado = Double.parseDouble(txtDesconto.getText());
            double totalFinal = subtotal;

            if (cbTipoDesconto.getSelectedItem().toString().equals("R$")) {
                totalFinal -= descDigitado;
            } else {
                totalFinal -= (subtotal * (descDigitado / 100.0));
            }
            totalFinal = Math.max(0, totalFinal);

            double valorPago = Double.parseDouble(txtValorPago.getText());
            if (valorPago < totalFinal) {
                JOptionPane.showMessageDialog(this, "Valor pago insuficiente!");
                return;
            }

            double troco = caixa.calcularTroco(valorPago, totalFinal);
            lblTroco.setText("TROCO: R$ " + String.format("%.2f", troco));

            for (ItemVenda item : vendaAtual.getItens()) {
                item.getProduto().baixarEstoque(item.getQuantidade());
            }

            saldoCaixaFisico += totalFinal;
            historicoVendas.add(vendaAtual);

            modeloTabelaProdutos.setRowCount(0);
            for (Produto p : estoque) {
                modeloTabelaProdutos.addRow(new Object[]{p.getCodigo(), p.getNome(), "R$ " + p.getPreco(), p.getEstoque()});
            }

            JOptionPane.showMessageDialog(this, "Venda vinculada ao cliente:\n" + cbClientes.getSelectedItem().toString() + "\nFinalizada com Sucesso!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Preencha os valores financeiros corretamente.");
        }
    }

    private void mostrarHistoricoJanela() {
        if (historicoVendas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma venda registrada no histórico ainda.");
            return;
        }
        StringBuilder sb = new StringBuilder("--- HISTÓRICO DE VENDAS DA SESSÃO ---\n\n");
        int contador = 1;
        for (Venda v : historicoVendas) {
            sb.append("Venda Nº: ").append(contador++).append("\n");
            for (ItemVenda item : v.getItens()) {
                sb.append(" • ").append(item.getProduto().getNome())
                        .append(" | Qtd: ").append(item.getQuantidade())
                        .append(" | Subtotal: R$ ").append(item.getSubtotal()).append("\n");
            }
            sb.append("--------------------------------------------------\n");
        }
        JTextArea areaTexto = new JTextArea(sb.toString());
        areaTexto.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaTexto);
        scroll.setPreferredSize(new Dimension(450, 350));
        JOptionPane.showMessageDialog(this, scroll, "Histórico de Vendas", JOptionPane.INFORMATION_MESSAGE);
    }

    private void limparParaNovaVenda() {
        vendaAtual = new Venda();
        modeloTabelaCarrinho.setRowCount(0);
        lblSubtotal.setText("SUBTOTAL: R$ 0,00");
        lblTotal.setText("TOTAL: R$ 0,00");
        lblTroco.setText("TROCO: R$ 0,00");
        txtDesconto.setText("0.00");
        txtValorPago.setText("");
    }
}