/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.motoboy;

import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.SeletorSegmentado;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/** Lista dos pedidos assumidos pelo motoboy, com a situação de cada um. */
class PaginaMinhasEntregas extends Pagina {

    private static final String[] FILTROS = {"Todas", "Em andamento", "Entregues"};

    private final TelaMotoboy telaMotoboy;
    private int filtro;

    PaginaMinhasEntregas(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    public String getTitulo() {
        return "Minhas entregas";
    }

    @Override
    public String getSubtitulo() {
        return "Entregas que você assumiu e a situação de cada uma";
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

        List<Pedido> lista = new ArrayList<>();
        for (Pedido p : telaMotoboy.servico().minhasEntregas(telaMotoboy.getMotoboy())) {
            boolean incluir = filtro == 0 || (filtro == 1 && p.estaEmAndamento()) || (filtro == 2 && !p.estaEmAndamento());
            if (incluir) {
                lista.add(p);
            }
        }
        if (lista.isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.MOTO, "Nenhuma entrega aqui",
                    "Assuma uma entrega na lista de disponíveis para começar.", null)));
            return;
        }
        for (Pedido pedido : lista) {
            conteudo.add(Ui.esticar(telaMotoboy.cartaoEntrega(pedido, this)));
            conteudo.add(Ui.espacoV(14));
        }
    }
}
