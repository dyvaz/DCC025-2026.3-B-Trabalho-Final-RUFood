/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.base;

import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.LinhaDoTempo;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Cartão de pedido usado pelos três perfis. O conteúdo muda conforme quem
 * está olhando: o cliente vê o restaurante, o restaurante vê o cliente e o
 * motoboy vê a rota (retirada -> entrega), a distância e o frete.
 *
 * As ações (botões) e um destaque opcional (ex.: código de entrega) são
 * passados por quem cria o cartão.
 */
public class CartaoPedido extends Cartao {

    public static final int VISAO_CLIENTE = 0;
    public static final int VISAO_RESTAURANTE = 1;
    public static final int VISAO_MOTOBOY = 2;

    public CartaoPedido(Pedido pedido, int visao, JComponent destaque, JComponent acoes) {
        super(new BorderLayout(0, 18));
        comMargem(20, 22, 20, 22);
        add(criarCabecalho(pedido, visao), BorderLayout.NORTH);

        JPanel centro = Ui.coluna();
        centro.add(Ui.esticar(new LinhaDoTempo(pedido.getSituacao())));
        centro.add(Ui.espacoV(14));
        centro.add(Ui.esticar(criarDetalhes(pedido, visao)));
        add(centro, BorderLayout.CENTER);

        if (destaque != null || acoes != null) {
            JPanel rodape = Ui.lados(destaque, acoes);
            rodape.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                    BorderFactory.createEmptyBorder(16, 0, 0, 0)));
            add(rodape, BorderLayout.SOUTH);
        }
    }

    private JPanel criarCabecalho(Pedido pedido, int visao) {
        String nome = visao == VISAO_RESTAURANTE ? pedido.getNomeCliente() : pedido.getNomeRestaurante();
        JPanel cabecalho = Ui.painel(new BorderLayout(14, 0));
        cabecalho.add(DesenhoComida.miniatura(comidaDo(pedido), 52, false), BorderLayout.WEST);

        JPanel textos = Ui.coluna();
        String titulo = visao == VISAO_RESTAURANTE ? "Pedido de " + nome : nome;
        textos.add(Ui.esquerda(Ui.titulo(titulo, Tema.TITULO_3 + 1)));
        textos.add(Ui.espacoV(4));
        textos.add(Ui.esquerda(Ui.texto(Formatador.numeroPedido(pedido.getId()) + "   ·   "
                + Formatador.dataHora(pedido.getDataCriacao()), Tema.PEQUENO, Tema.TEXTO_3)));
        cabecalho.add(textos, BorderLayout.CENTER);

        JPanel direita = Ui.coluna();
        Color cor = Tema.corDaSituacao(pedido.getSituacao());
        Selo selo = new Selo(pedido.getSituacao().getNome(), cor);
        selo.setAlignmentX(RIGHT_ALIGNMENT);
        direita.add(selo);
        direita.add(Ui.espacoV(8));
        BigDecimal valor = visao == VISAO_MOTOBOY ? pedido.getGanhoMotoboy() : pedido.getTotal();
        JLabel total = Ui.negrito(Formatador.moeda(valor), Tema.TITULO_3 + 1, Tema.TEXTO);
        total.setAlignmentX(RIGHT_ALIGNMENT);
        direita.add(total);
        cabecalho.add(direita, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel criarDetalhes(Pedido pedido, int visao) {
        JPanel detalhes = Ui.coluna();
        detalhes.add(Ui.esquerda(Ui.comIcone(pedido.getDescricaoItens(), Icone.SACOLA, Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
        detalhes.add(Ui.espacoV(10));

        GradeResponsiva infos = new GradeResponsiva(175, 4, 5);
        if (visao == VISAO_MOTOBOY) {
            infos.add(info(Icone.LOJA, "Retirada", pedido.getEnderecoRetirada().toString()));
            infos.add(info(Icone.PIN, "Entrega", pedido.getEnderecoEntrega().toString()));
            infos.add(info(Icone.ROTA, "Distância", Formatador.distancia(pedido.getDistancia())));
            infos.add(info(Icone.CAIXA, "Volume", pedido.getVolume() + " itens"));
        } else {
            infos.add(info(Icone.CARTEIRA, "Itens", Formatador.moeda(pedido.getSubtotal())));
            if (pedido.getDesconto().compareTo(BigDecimal.ZERO) > 0) {
                infos.add(info(Icone.CUPOM, "Desconto " + pedido.getCodigoCupom(),
                        "- " + Formatador.moeda(pedido.getDesconto())));
            }
            infos.add(info(Icone.ROTA, "Frete · " + Formatador.distancia(pedido.getDistancia()),
                    Formatador.moeda(pedido.getFrete())));
            if (visao == VISAO_RESTAURANTE) {
                infos.add(info(Icone.PIN, "Entregar em", pedido.getEnderecoEntrega().getDescricao()));
            }
            infos.add(info(Icone.MOTO, "Motoboy", pedido.temMotoboy() ? pedido.getNomeMotoboy()
                    : (pedido.getSituacao().getEtapa() < 0 ? "-" : "Aguardando")));
        }
        if (pedido.foiAvaliado() && visao != VISAO_RESTAURANTE) {
            infos.add(info(Icone.PRESENTE, "Gorjeta", Formatador.moeda(pedido.getGorjeta())));
        }
        detalhes.add(Ui.esticar(infos));
        return detalhes;
    }

    /** Bloco "rótulo / valor" com ícone, usado nos detalhes. */
    private JPanel info(String icone, String rotulo, String valor) {
        JPanel bloco = Ui.painel(new BorderLayout(9, 0));
        bloco.add(Ui.comIcone("", icone, Tema.CORPO, Tema.TEXTO_3), BorderLayout.WEST);
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.texto(rotulo, Tema.MINIMO, Tema.TEXTO_3)));
        textos.add(Ui.esquerda(Ui.negrito(valor, Tema.PEQUENO + 0.5f, Tema.TEXTO)));
        bloco.add(textos, BorderLayout.CENTER);
        bloco.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 10));
        return bloco;
    }

    /** Desenho do pedido: pelo primeiro item ou, se não der, pelo nome do restaurante. */
    private static String comidaDo(Pedido pedido) {
        String primeiroItem = pedido.getItens().isEmpty() ? null : pedido.getItens().get(0).getNome();
        return DesenhoComida.tipoDe(primeiroItem, pedido.getNomeRestaurante(), pedido.getDescricaoItens());
    }
}
