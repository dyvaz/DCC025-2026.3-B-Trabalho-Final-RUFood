/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.restaurante;

import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.ServicoRestaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.BarraProgresso;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.CartaoNumero;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.PainelAquarela;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JPanel;

/**
 * Página inicial do restaurante: avisa se ele está fechado, mostra a
 * capacidade e os números da operação e lista os pedidos novos que
 * aguardam aceite.
 */
class PaginaInicioRestaurante extends Pagina {

    private final TelaRestaurante telaRestaurante;

    PaginaInicioRestaurante(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    public String getTitulo() {
        return "Olá, " + telaRestaurante.getRestaurante().getNome();
    }

    @Override
    public String getSubtitulo() {
        return "Veja o que precisa da sua atenção";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Restaurante restaurante = telaRestaurante.getRestaurante();
        ServicoRestaurante servico = telaRestaurante.servico();

        if (!restaurante.isAberto()) {
            Cartao aviso = cartao(new BorderLayout(16, 0)).comDestaque(Tema.ALERTA);
            JPanel textos = Ui.coluna();
            textos.add(Ui.esquerda(Ui.titulo("Seu restaurante está fechado", Tema.TITULO_3)));
            textos.add(Ui.espacoV(4));
            textos.add(Ui.esquerda(Ui.texto("Os clientes veem o restaurante, mas não conseguem fazer pedidos.",
                    Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
            aviso.add(textos, BorderLayout.CENTER);
            Botao abrir = new Botao("Abrir agora", Icone.RAIO, Botao.PRIMARIO);
            abrir.addActionListener(e -> telaRestaurante.definirAberto(true));
            JPanel areaBotao = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            areaBotao.add(abrir);
            aviso.add(areaBotao, BorderLayout.EAST);
            conteudo.add(Ui.esticar(aviso));
            conteudo.add(Ui.espacoV(18));
        }

        // ---------- faixa da operação: comida do restaurante e capacidade ----------
        int emAndamento = servico.contarPedidosEmAndamento(restaurante);
        PainelAquarela resumo = new PainelAquarela(new BorderLayout(22, 0), Tema.PIGMENTO_OCRE,
                Tema.PIGMENTO_TERRACOTA, 17);
        resumo.add(DesenhoComida.miniatura(DesenhoComida.tipoDe(restaurante.getTipoComida(), restaurante.getNome()),
                96, !restaurante.isAberto()), BorderLayout.WEST);
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.texto("Pedidos em andamento", Tema.CORPO, Tema.TEXTO_2)));
        textos.add(Ui.espacoV(4));
        textos.add(Ui.esquerda(Ui.titulo(emAndamento + " de " + restaurante.getLimitePedidos(), 34f)));
        textos.add(Ui.espacoV(8));
        JPanel barra = Ui.painel(new BorderLayout());
        barra.add(new BarraProgresso(emAndamento, restaurante.getLimitePedidos()), BorderLayout.CENTER);
        barra.setMaximumSize(new Dimension(420, 10));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(barra);
        textos.add(Ui.espacoV(8));
        String explicacao = servico.estaLotado(restaurante)
                ? "Você atingiu o limite. Novos pedidos ficam pausados até algum ser entregue."
                : "Você pode receber até " + restaurante.getLimitePedidos() + " pedidos ao mesmo tempo.";
        textos.add(Ui.esquerda(Ui.texto(explicacao, Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
        resumo.add(textos, BorderLayout.CENTER);
        conteudo.add(Ui.esticar(resumo));
        conteudo.add(Ui.espacoV(18));

        // ---------- números da operação ----------
        GradeResponsiva numeros = new GradeResponsiva(220, 18, 3);
        numeros.add(new CartaoNumero(Icone.ESTRELA, Tema.ALERTA, "Avaliação média",
                restaurante.getQuantidadeAvaliacoes() == 0 ? "-" : Formatador.umaCasa(restaurante.getMediaAvaliacoes()),
                restaurante.getQuantidadeAvaliacoes() + " avaliação(ões)"));
        numeros.add(new CartaoNumero(Icone.CARTEIRA, Tema.SUCESSO, "Faturamento",
                Formatador.moeda(servico.faturamento(restaurante)), "Itens dos pedidos aceitos, com desconto"));
        numeros.add(new CartaoNumero(Icone.CARDAPIO, Tema.ACENTO, "Itens no cardápio",
                String.valueOf(restaurante.getCardapio().size()), restaurante.getPratosDoDia().size() + " prato(s) do dia"));
        numeros.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(numeros);

        // ---------- pedidos aguardando ação ----------
        List<Pedido> novos = servico.pendencias(restaurante);
        Botao todos = new Botao("Ver todos os pedidos", Icone.SETA_DIREITA, Botao.FANTASMA).compacto();
        todos.addActionListener(e -> tela.navegar(TelaRestaurante.PEDIDOS));
        conteudo.add(tituloSecao("Novos pedidos", novos.isEmpty() ? "Nenhum pedido esperando por você"
                : novos.size() + " pedido(s) esperando você aceitar ou recusar", todos));
        if (novos.isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.SINO, "Tudo em dia",
                    "Quando um cliente fizer um pedido, ele aparece aqui.", null)));
        }
        for (Pedido pedido : novos) {
            conteudo.add(Ui.esticar(telaRestaurante.cartaoPedido(pedido, this)));
            conteudo.add(Ui.espacoV(14));
        }
    }
}
