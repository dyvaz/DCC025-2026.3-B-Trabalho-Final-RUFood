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
import br.ufjf.rufood.modelo.pedido.situacao.EmEntrega;
import br.ufjf.rufood.modelo.pedido.situacao.EmPreparo;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.ServicoRestaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.JanelaPrincipal;
import br.ufjf.rufood.visao.base.CartaoPedido;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.base.TelaUsuario;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.Dialogos;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Interruptor;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.FlowLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Tela do perfil Restaurante. O cabeçalho mostra se o restaurante está
 * aberto e tem a chave de abrir/fechar, disponível em qualquer página.
 */
public class TelaRestaurante extends TelaUsuario {

    static final String INICIO = "inicio";
    static final String PEDIDOS = "pedidos";
    static final String CARDAPIO = "cardapio";
    static final String CUPONS = "cupons";
    static final String FUNCIONAMENTO = "funcionamento";
    static final String PERFIL = "perfil";

    private final Restaurante restaurante;
    private final Selo status = new Selo("", Tema.SUCESSO);
    private final Interruptor chave;

    public TelaRestaurante(JanelaPrincipal janela, Restaurante restaurante) {
        super(janela, restaurante);
        this.restaurante = restaurante;
        registrar(INICIO, Icone.CASA, "Início", new PaginaInicioRestaurante(this));
        registrar(PEDIDOS, Icone.SACOLA, "Pedidos", new PaginaPedidosRestaurante(this));
        registrar(CARDAPIO, Icone.CARDAPIO, "Cardápio", new PaginaCardapioRestaurante(this));
        registrar(CUPONS, Icone.CUPOM, "Cupons", new PaginaCupons(this));
        registrar(FUNCIONAMENTO, Icone.AJUSTES, "Funcionamento", new PaginaFuncionamento(this));
        registrar(PERFIL, Icone.USUARIO, "Meu perfil", new PaginaPerfilRestaurante(this));

        // chave no cabeçalho: funciona em qualquer página
        chave = new Interruptor(restaurante.isAberto());
        chave.setToolTipText("Abrir/fechar o restaurante para novos pedidos");
        chave.setOuvinte(ligado -> definirAberto(ligado));
        acoesCabecalho.add(status);
        acoesCabecalho.add(chave);

        // ao entrar, o restaurante vê primeiro os pedidos que aguardam aceite
        navegar(INICIO);
    }

    /** Abre ou fecha o restaurante. Retorna false se a operação falhar. */
    boolean definirAberto(boolean aberto) {
        boolean ok = Dialogos.executar(this, () -> servico().definirAberto(restaurante, aberto));
        if (!ok) {
            chave.setLigado(restaurante.isAberto());
            return false;
        }
        Notificacao.info(this, aberto ? "Restaurante aberto" : "Restaurante fechado",
                aberto ? "Você já pode receber novos pedidos." : "Novos pedidos estão pausados.");
        recarregarPaginaAtual();
        return true;
    }

    @Override
    public void atualizarIndicadores() {
        definirContador(PEDIDOS, servico().pendencias(restaurante).size());
        String texto = servico().getStatus(restaurante);
        status.definir(texto, Tema.corDoStatus(texto));
        chave.setLigado(restaurante.isAberto());
        acoesCabecalho.revalidate();
    }

    /**
     * Cartão de pedido na visão do restaurante, com Aceitar/Recusar para
     * os novos e a situação da entrega para os demais.
     */
    CartaoPedido cartaoPedido(Pedido pedido, Pagina origem) {
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JComponent destaque;
        if (pedido.getSituacao() instanceof AguardandoAceite) {
            destaque = Ui.comIcone("Novo pedido · aceite ou recuse", Icone.SINO, Tema.PEQUENO + 0.5f, Tema.ALERTA);
            Botao recusar = new Botao("Recusar", Icone.X, Botao.PERIGO).compacto();
            recusar.addActionListener(e -> Dialogos.confirmar(origem, "Recusar este pedido?",
                    "O valor de " + Formatador.moeda(pedido.getTotal()) + " será devolvido ao saldo de "
                    + pedido.getNomeCliente() + ".", "Recusar pedido", true, () -> {
                        servico().recusarPedido(restaurante, pedido);
                        Notificacao.info(origem, "Pedido recusado", "O valor foi devolvido ao cliente.");
                        origem.recarregar();
                    }));
            Botao aceitar = new Botao("Aceitar pedido", Icone.CHECK, Botao.PRIMARIO).compacto();
            aceitar.addActionListener(e -> {
                if (Dialogos.executar(origem, () -> servico().aceitarPedido(restaurante, pedido))) {
                    Notificacao.sucesso(origem, "Pedido " + Formatador.numeroPedido(pedido.getId())
                            + " aceito. Ele já aparece para os motoboys.");
                    origem.recarregar();
                }
            });
            acoes.add(recusar);
            acoes.add(aceitar);
        } else if (pedido.getSituacao() instanceof EmPreparo) {
            destaque = pedido.temMotoboy()
                    ? Ui.comIcone(pedido.getNomeMotoboy() + " está vindo retirar", Icone.MOTO, Tema.PEQUENO + 0.5f, Tema.INFO)
                    : Ui.comIcone("Em preparo · aguardando um motoboy assumir", Icone.RELOGIO, Tema.PEQUENO + 0.5f,
                            Tema.VIOLETA);
        } else if (pedido.getSituacao() instanceof EmEntrega) {
            destaque = Ui.comIcone("Saiu para entrega com " + pedido.getNomeMotoboy(), Icone.MOTO,
                    Tema.PEQUENO + 0.5f, Tema.INFO);
        } else if (pedido.getSituacao().getEtapa() < 0) {
            destaque = Ui.comIcone("Recusado · valor devolvido ao cliente", Icone.X, Tema.PEQUENO + 0.5f, Tema.TEXTO_3);
        } else if (pedido.foiAvaliado()) {
            destaque = Ui.comIcone("Entregue · avaliação do cliente: " + pedido.getAvaliacao().getEstrelasRestaurante()
                    + "/5", Icone.ESTRELA, Tema.PEQUENO + 0.5f, Tema.ALERTA);
        } else {
            destaque = Ui.comIcone("Entregue às " + Formatador.hora(pedido.getDataEntrega()), Icone.CHECK,
                    Tema.PEQUENO + 0.5f, Tema.SUCESSO);
        }
        return new CartaoPedido(pedido, CartaoPedido.VISAO_RESTAURANTE, destaque,
                acoes.getComponentCount() > 0 ? acoes : null);
    }

    ServicoRestaurante servico() {
        return getSistema().getRestaurantes();
    }

    Restaurante getRestaurante() {
        return restaurante;
    }
}
