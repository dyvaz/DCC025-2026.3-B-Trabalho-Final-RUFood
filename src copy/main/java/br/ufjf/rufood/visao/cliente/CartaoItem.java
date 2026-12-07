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

import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.ControleQuantidade;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Item do cardápio na visão do cliente. Itens indisponíveis (ou de
 * restaurante que não recebe pedidos) aparecem sem o botão de adicionar.
 */
class CartaoItem extends Cartao {

    /** O que fazer quando o cliente muda a quantidade (0 = remover). */
    interface AoAlterar {
        void alterar(ItemCardapio item, int quantidade);
    }

    /**
     * @param tipoRestaurante tipo de comida do restaurante, usado para escolher
     *                        o desenho quando o nome do item não indica a comida
     */
    CartaoItem(ItemCardapio item, String tipoRestaurante, int noCarrinho, boolean podeComprar, AoAlterar aoAlterar) {
        super(new BorderLayout(0, 14));
        comMargem(18, 20, 16, 20);
        if (item.isPratoDoDia() && item.isDisponivel()) {
            comDestaque(Tema.ACENTO);
        }

        JPanel textos = Ui.coluna();
        JPanel selos = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        if (item.isPratoDoDia()) {
            selos.add(new Selo("Prato do dia", Tema.ACENTO, Icone.FOGO));
            selos.add(Ui.espacoH(6));
        }
        if (!item.isDisponivel()) {
            selos.add(new Selo("Indisponível", Tema.TEXTO_3));
        }
        if (selos.getComponentCount() > 0) {
            textos.add(Ui.esticar(selos));
            textos.add(Ui.espacoV(10));
        }
        textos.add(Ui.esquerda(Ui.negrito(item.getNome(), Tema.TITULO_3, item.isDisponivel() ? Tema.TEXTO : Tema.TEXTO_3)));
        textos.add(Ui.espacoV(6));
        textos.add(Ui.esquerda(Ui.paragrafo(item.getDescricao(), 170, Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));

        // desenho do prato à direita, escolhido pelo nome, pela seção ou pelo tipo do restaurante
        JPanel topo = Ui.painel(new BorderLayout(14, 0));
        topo.add(textos, BorderLayout.CENTER);
        JPanel areaDesenho = Ui.painel(new BorderLayout());
        areaDesenho.add(DesenhoComida.miniatura(DesenhoComida.tipoDe(item.getNome(), item.getSecao(), tipoRestaurante),
                78, !item.isDisponivel()), BorderLayout.NORTH);
        topo.add(areaDesenho, BorderLayout.EAST);
        add(topo, BorderLayout.CENTER);

        JComponent acao;
        if (!item.isDisponivel() || !podeComprar) {
            acao = Ui.texto(item.isDisponivel() ? "Restaurante indisponível" : "Volta em breve",
                    Tema.PEQUENO, Tema.TEXTO_3);
        } else if (noCarrinho > 0) {
            acao = new ControleQuantidade(noCarrinho, q -> aoAlterar.alterar(item, q));
        } else {
            Botao adicionar = new Botao("Adicionar", Icone.MAIS, Botao.SUAVE).compacto();
            adicionar.addActionListener(e -> aoAlterar.alterar(item, 1));
            acao = adicionar;
        }
        add(Ui.lados(Ui.negrito(Formatador.moeda(item.getPreco()), Tema.TITULO_3 + 1,
                item.isDisponivel() ? Tema.TEXTO : Tema.TEXTO_3), acao), BorderLayout.SOUTH);
    }
}
