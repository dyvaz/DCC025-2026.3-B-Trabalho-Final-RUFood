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
import br.ufjf.rufood.modelo.pedido.situacao.AguardandoAceite;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.SeletorSegmentado;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Todos os pedidos recebidos pelo restaurante, com a situação de cada um
 * (permite saber se o pedido já foi entregue).
 */
class PaginaPedidosRestaurante extends Pagina {

    private static final String[] FILTROS = {"Todos", "Aguardando aceite", "Em andamento", "Finalizados"};

    private final TelaRestaurante telaRestaurante;
    private int filtro;

    PaginaPedidosRestaurante(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    public String getTitulo() {
        return "Pedidos";
    }

    @Override
    public String getSubtitulo() {
        return "Pedidos recebidos e a situação de cada um";
    }

    @Override
    protected void montar(JPanel conteudo) {
        SeletorSegmentado seletor = new SeletorSegmentado(FILTROS, filtro);
        seletor.setOuvinte(indice -> {
            filtro = indice;
            exibir();
        });
        seletor.setMaximumSize(new Dimension(620, 42));
        conteudo.add(Ui.esquerda(seletor));
        conteudo.add(Ui.espacoV(20));

        List<Pedido> pedidos = new ArrayList<>();
        for (Pedido p : telaRestaurante.servico().pedidosDoRestaurante(telaRestaurante.getRestaurante())) {
            boolean aguardando = p.getSituacao() instanceof AguardandoAceite;
            boolean incluir = filtro == 0
                    || (filtro == 1 && aguardando)
                    || (filtro == 2 && p.estaEmAndamento() && !aguardando)
                    || (filtro == 3 && !p.estaEmAndamento());
            if (incluir) {
                pedidos.add(p);
            }
        }
        if (pedidos.isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.SACOLA, "Nenhum pedido neste filtro",
                    "Os pedidos dos clientes aparecem aqui assim que são pagos.", null)));
            return;
        }
        for (Pedido pedido : pedidos) {
            conteudo.add(Ui.esticar(telaRestaurante.cartaoPedido(pedido, this)));
            conteudo.add(Ui.espacoV(14));
        }
    }
}
