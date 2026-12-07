/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.visao.cliente;

import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.ServicoCliente;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoTexto;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.PainelAquarela;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Início do cliente: a busca, atalhos por tipo de comida, o que aguarda
 * uma ação dele (entrega a caminho, avaliação pendente) e os restaurantes
 * que estão recebendo pedidos.
 */
class PaginaInicioCliente extends Pagina {

    private final TelaCliente telaCliente;

    PaginaInicioCliente(TelaCliente tela) {
        super(tela);
        this.telaCliente = tela;
    }

    @Override
    public String getTitulo() {
        return "Olá, " + telaCliente.getCliente().getNome().split(" ")[0] + "!";
    }

    @Override
    public String getSubtitulo() {
        return "O que você quer comer hoje?";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Cliente cliente = telaCliente.getCliente();
        ServicoCliente servico = telaCliente.servico();

        conteudo.add(criarBusca());

        // ---------- atalhos por tipo de comida (fazem a mesma busca do campo) ----------
        conteudo.add(tituloSecao("Do que você tem vontade?", "Escolha um tipo de comida", null));
        GradeResponsiva categorias = new GradeResponsiva(130, 14, 6);
        for (String tipo : servico.listarTiposComida()) {
            categorias.add(criarCategoria(tipo));
        }
        categorias.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(categorias);

        // ---------- pedidos que aguardam uma ação do cliente ----------
        List<Pedido> pendencias = servico.pendencias(cliente);
        if (!pendencias.isEmpty()) {
            conteudo.add(tituloSecao("Precisa da sua atenção", null, null));
            for (Pedido pedido : pendencias) {
                conteudo.add(Ui.esticar(telaCliente.cartaoPedido(pedido, this)));
                conteudo.add(Ui.espacoV(14));
            }
        }

        // ---------- restaurantes recebendo pedidos ----------
        Botao verTodos = new Botao("Ver todos", Icone.SETA_DIREITA, Botao.FANTASMA).compacto();
        verTodos.addActionListener(e -> tela.navegar(TelaCliente.RESTAURANTES));
        conteudo.add(tituloSecao("Abertos agora", null, verTodos));
        GradeResponsiva grade = new GradeResponsiva(250, 18, 4);
        int quantidade = 0;
        for (Restaurante r : servico.buscarRestaurantes("")) {
            if (servico.estaRecebendoPedidos(r) && quantidade < 4) {
                grade.add(new CartaoRestaurante(r, servico.getStatus(r), servico.estimarFrete(cliente, r),
                        r.getEndereco().distanciaAte(cliente.getEndereco()), () -> telaCliente.abrirCardapio(r)));
                quantidade++;
            }
        }
        if (quantidade == 0) {
            conteudo.add(Ui.esquerda(Ui.texto("Nenhum restaurante aberto agora. Volte mais tarde!",
                    Tema.CORPO, Tema.TEXTO_2)));
        }
        grade.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(grade);
    }

    /** Cartão clicável com o desenho da comida e o nome do tipo. */
    private Cartao criarCategoria(String tipo) {
        Cartao cartao = new Cartao(new BorderLayout(0, 6)).comMargem(12, 10, 14, 10)
                .clicavel(() -> telaCliente.buscar(tipo));
        String desenho = DesenhoComida.tipoDe(tipo);
        JComponent figura = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                DesenhoComida.desenhar((Graphics2D) g, desenho, getWidth() / 2f, getHeight() / 2f, 72, false);
            }
        };
        figura.setPreferredSize(new Dimension(80, 80));
        cartao.add(figura, BorderLayout.CENTER);
        JLabel nome = Ui.negrito(tipo, Tema.CORPO - 0.5f, Tema.TEXTO);
        nome.setHorizontalAlignment(JLabel.CENTER);
        cartao.add(nome, BorderLayout.SOUTH);
        cartao.setToolTipText("Ver restaurantes: " + tipo);
        return cartao;
    }

    /** Faixa pintada com o campo de busca. */
    private JPanel criarBusca() {
        PainelAquarela faixa = new PainelAquarela(new BorderLayout(), Tema.PIGMENTO_OCRE, Tema.PIGMENTO_TERRACOTA, 21);
        JPanel coluna = Ui.coluna();
        coluna.add(Ui.esquerda(Ui.titulo("Procure um restaurante", Tema.TITULO_2)));
        coluna.add(Ui.espacoV(4));
        coluna.add(Ui.esquerda(Ui.texto("Digite o nome ou o tipo de comida, como \"pizza\" ou \"japonesa\".",
                Tema.CORPO, Tema.TEXTO_2)));
        coluna.add(Ui.espacoV(16));
        JPanel busca = Ui.painel(new BorderLayout(10, 0));
        CampoTexto campo = new CampoTexto("Buscar...", Icone.BUSCA);
        Botao buscar = new Botao("Buscar", Icone.BUSCA, Botao.PRIMARIO);
        campo.addActionListener(e -> telaCliente.buscar(campo.getText()));
        buscar.addActionListener(e -> telaCliente.buscar(campo.getText()));
        busca.add(campo, BorderLayout.CENTER);
        busca.add(buscar, BorderLayout.EAST);
        busca.setMaximumSize(new Dimension(560, 48));
        busca.setAlignmentX(Component.LEFT_ALIGNMENT);
        coluna.add(busca);
        faixa.add(coluna, BorderLayout.CENTER);
        return Ui.esticar(faixa);
    }
}
