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

import br.ufjf.rufood.modelo.cliente.Carrinho;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.situacao.Entregue;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.ServicoCliente;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.JanelaPrincipal;
import br.ufjf.rufood.visao.base.CartaoPedido;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.base.TelaUsuario;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.TicketCodigo;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.FlowLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Tela do perfil Cliente. Guarda o carrinho e o cupom em uso enquanto o
 * cliente navega entre as páginas.
 */
public class TelaCliente extends TelaUsuario {

    static final String INICIO = "inicio";
    static final String RESTAURANTES = "restaurantes";
    static final String PEDIDOS = "pedidos";
    static final String CARTEIRA = "carteira";
    static final String PERFIL = "perfil";

    private final Cliente cliente;
    private final Carrinho carrinho = new Carrinho();
    private String cupom = "";
    private final Botao botaoSaldo = new Botao("", Icone.CARTEIRA, Botao.SECUNDARIO);
    private final Botao botaoCarrinho = new Botao("", Icone.SACOLA, Botao.SUAVE);
    private final PaginaRestaurantes paginaRestaurantes;

    public TelaCliente(JanelaPrincipal janela, Cliente cliente) {
        super(janela, cliente);
        this.cliente = cliente;
        paginaRestaurantes = new PaginaRestaurantes(this);
        registrar(INICIO, Icone.CASA, "Início", new PaginaInicioCliente(this));
        registrar(RESTAURANTES, Icone.LOJA, "Restaurantes", paginaRestaurantes);
        registrar(PEDIDOS, Icone.SACOLA, "Meus pedidos", new PaginaPedidosCliente(this));
        registrar(CARTEIRA, Icone.CARTEIRA, "Carteira", new PaginaCarteira(this));
        registrar(PERFIL, Icone.USUARIO, "Meu perfil", new PaginaPerfilCliente(this));

        botaoSaldo.setToolTipText("Seu saldo - clique para adicionar crédito");
        botaoSaldo.addActionListener(e -> navegar(CARTEIRA));
        botaoCarrinho.setToolTipText("Ver carrinho");
        botaoCarrinho.addActionListener(e -> abrirCarrinho());
        acoesCabecalho.add(botaoCarrinho);
        acoesCabecalho.add(botaoSaldo);

        // ao entrar, o cliente vê primeiro o que aguarda uma ação dele
        navegar(INICIO);
    }

    @Override
    public void atualizarIndicadores() {
        definirContador(PEDIDOS, servico().pendencias(cliente).size());
        botaoSaldo.setText(Formatador.moeda(cliente.getSaldo()));
        int volume = carrinho.getVolume();
        botaoCarrinho.setText(volume == 0 ? "Carrinho" : "Carrinho · " + volume);
        botaoCarrinho.setVisible(volume > 0);
        acoesCabecalho.revalidate();
        acoesCabecalho.repaint();
    }

    /** Abre o cardápio de um restaurante (subpágina com botão de voltar). */
    void abrirCardapio(Restaurante restaurante) {
        abrirSubpagina(new PaginaCardapio(this, restaurante));
    }

    private void abrirCarrinho() {
        Restaurante restaurante = servico().buscarRestaurante(carrinho.getIdRestaurante());
        if (restaurante != null) {
            abrirCardapio(restaurante);
        }
    }

    /** Busca restaurantes a partir do campo do início. */
    void buscar(String termo) {
        paginaRestaurantes.definirBusca(termo);
        navegar(RESTAURANTES);
    }

    /**
     * Cartão de pedido na visão do cliente: código de entrega enquanto o
     * pedido está a caminho, botão de avaliar depois de entregue e atalho
     * para o cardápio quando o pedido termina.
     */
    CartaoPedido cartaoPedido(Pedido pedido, Pagina origem) {
        JComponent destaque = null;
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (pedido.estaEmAndamento()) {
            destaque = new TicketCodigo(pedido.getCodigoEntrega());
        } else if (pedido.getSituacao().getEtapa() < 0) {
            destaque = Ui.comIcone("Pedido recusado · " + Formatador.moeda(pedido.getTotal())
                    + " devolvidos ao seu saldo", Icone.CARTEIRA, Tema.PEQUENO + 0.5f, Tema.SUCESSO);
        } else if (pedido.foiAvaliado()) {
            destaque = Ui.comIcone("Você avaliou: restaurante " + pedido.getAvaliacao().getEstrelasRestaurante()
                    + " de 5 estrelas, motoboy " + pedido.getAvaliacao().getEstrelasMotoboy() + " de 5",
                    Icone.ESTRELA, Tema.PEQUENO + 0.5f, Tema.TEXTO_2);
        }
        if (pedido.getSituacao() instanceof Entregue && !pedido.foiAvaliado()) {
            Botao avaliar = new Botao("Avaliar entrega", Icone.ESTRELA, Botao.PRIMARIO).compacto();
            avaliar.addActionListener(e -> new ModalAvaliacao(this, pedido, origem).abrir());
            acoes.add(avaliar);
        }
        // pedido finalizado: atalho para voltar ao cardápio e pedir de novo
        Restaurante restaurante = servico().buscarRestaurante(pedido.getIdRestaurante());
        if (restaurante != null && !pedido.estaEmAndamento()) {
            Botao verCardapio = new Botao("Ver cardápio", Icone.CARDAPIO, Botao.SECUNDARIO).compacto();
            verCardapio.addActionListener(e -> abrirCardapio(restaurante));
            acoes.add(verCardapio, 0);
        }
        return new CartaoPedido(pedido, CartaoPedido.VISAO_CLIENTE, destaque,
                acoes.getComponentCount() > 0 ? acoes : null);
    }

    ServicoCliente servico() {
        return getSistema().getClientes();
    }

    Cliente getCliente() {
        return cliente;
    }

    Carrinho getCarrinho() {
        return carrinho;
    }

    String getCupom() {
        return cupom;
    }

    void setCupom(String cupom) {
        this.cupom = cupom == null ? "" : cupom.trim().toUpperCase();
    }
}
