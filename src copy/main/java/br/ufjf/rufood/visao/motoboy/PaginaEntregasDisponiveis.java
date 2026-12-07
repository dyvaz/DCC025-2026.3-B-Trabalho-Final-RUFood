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

import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.servico.ServicoMotoboy;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Ui;
import java.util.List;
import javax.swing.JPanel;

/**
 * Pedidos aceitos pelos restaurantes, ainda sem entregador e compatíveis
 * com as preferências do motoboy. Para cada um: endereço de retirada,
 * endereço de entrega, distância e frete.
 */
class PaginaEntregasDisponiveis extends Pagina {

    private final TelaMotoboy telaMotoboy;

    PaginaEntregasDisponiveis(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    public String getTitulo() {
        return "Entregas disponíveis";
    }

    @Override
    public String getSubtitulo() {
        return "Escolha as entregas que deseja fazer - cada pedido só pode ter um motoboy";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Motoboy motoboy = telaMotoboy.getMotoboy();
        ServicoMotoboy servico = telaMotoboy.servico();

        if (!motoboy.isDisponivel()) {
            Botao ficar = new Botao("Ficar disponível", Icone.RAIO, Botao.PRIMARIO);
            ficar.addActionListener(e -> telaMotoboy.definirDisponivel(true));
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.MOTO, "Você está indisponível",
                    "Motoboys indisponíveis não veem pedidos para entrega.", ficar)));
            return;
        }
        List<Pedido> disponiveis = servico.entregasDisponiveis(motoboy);
        if (disponiveis.isEmpty()) {
            int foraDasPreferencias = servico.totalSemEntregador();
            Botao ajustar = null;
            String descricao = "Assim que um restaurante aceitar um pedido compatível com você, ele aparece aqui.";
            if (foraDasPreferencias > 0) {
                descricao = foraDasPreferencias + " pedido(s) aguardam entregador, mas não combinam com o seu frete "
                        + "mínimo ou volume máximo.";
                ajustar = new Botao("Ajustar preferências", Icone.AJUSTES, Botao.SECUNDARIO);
                ajustar.addActionListener(e -> tela.navegar(TelaMotoboy.PREFERENCIAS));
            }
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.ROTA, "Nenhuma entrega compatível agora", descricao, ajustar)));
            return;
        }
        conteudo.add(tituloSecao(disponiveis.size() + " entrega(s) para você", "Ordenadas da mais recente para a mais antiga",
                null));
        for (Pedido pedido : disponiveis) {
            conteudo.add(Ui.esticar(telaMotoboy.cartaoEntrega(pedido, this)));
            conteudo.add(Ui.espacoV(14));
        }
    }
}
