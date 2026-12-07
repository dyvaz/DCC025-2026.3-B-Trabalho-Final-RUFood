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

import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.SeletorSegmentado;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/** Lista de pedidos do cliente com a situação atual de cada um. */
class PaginaPedidosCliente extends Pagina {

    private static final String[] FILTROS = {"Todos", "Em andamento", "Finalizados"};

    private final TelaCliente telaCliente;
    private int filtro;

    PaginaPedidosCliente(TelaCliente tela) {
        super(tela);
        this.telaCliente = tela;
    }

    @Override
    public String getTitulo() {
        return "Meus pedidos";
    }

    @Override
    public String getSubtitulo() {
        return "Acompanhe a situação de cada pedido";
    }

    @Override
    protected void montar(JPanel conteudo) {
        SeletorSegmentado seletor = new SeletorSegmentado(FILTROS, filtro);
        seletor.setOuvinte(indice -> {
            filtro = indice;
            exibir();
        });
        seletor.setMaximumSize(new Dimension(420, 42));
        conteudo.add(Ui.esquerda(seletor));
        conteudo.add(Ui.espacoV(20));

        List<Pedido> pedidos = new ArrayList<>();
        for (Pedido p : telaCliente.servico().pedidosDoCliente(telaCliente.getCliente())) {
            boolean incluir = filtro == 0 || (filtro == 1 && p.estaEmAndamento()) || (filtro == 2 && !p.estaEmAndamento());
            if (incluir) {
                pedidos.add(p);
            }
        }
        if (pedidos.isEmpty()) {
            Botao explorar = new Botao("Explorar restaurantes", Icone.LOJA, Botao.PRIMARIO);
            explorar.addActionListener(e -> tela.navegar(TelaCliente.RESTAURANTES));
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.SACOLA, "Nenhum pedido por aqui",
                    "Quando você fizer um pedido, ele aparece nesta lista com a situação atualizada.", explorar)));
            return;
        }
        for (Pedido pedido : pedidos) {
            conteudo.add(Ui.esticar(telaCliente.cartaoPedido(pedido, this)));
            conteudo.add(Ui.espacoV(14));
        }
    }
}
