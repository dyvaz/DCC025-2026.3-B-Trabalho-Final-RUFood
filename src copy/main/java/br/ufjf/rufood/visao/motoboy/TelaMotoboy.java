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
import br.ufjf.rufood.modelo.pedido.situacao.EmEntrega;
import br.ufjf.rufood.modelo.pedido.situacao.EmPreparo;
import br.ufjf.rufood.servico.ServicoMotoboy;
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
 * Tela do perfil Motoboy. O cabeçalho mostra se o motoboy está disponível
 * e tem a chave de disponibilidade, acessível de qualquer página.
 */
public class TelaMotoboy extends TelaUsuario {

    static final String INICIO = "inicio";
    static final String DISPONIVEIS = "disponiveis";
    static final String MINHAS = "minhas";
    static final String EXTRATO = "extrato";
    static final String PREFERENCIAS = "preferencias";
    static final String PERFIL = "perfil";

    private final Motoboy motoboy;
    private final Selo status = new Selo("", Tema.SUCESSO);
    private final Interruptor chave;

    public TelaMotoboy(JanelaPrincipal janela, Motoboy motoboy) {
        super(janela, motoboy);
        this.motoboy = motoboy;
        registrar(INICIO, Icone.CASA, "Início", new PaginaInicioMotoboy(this));
        registrar(DISPONIVEIS, Icone.ROTA, "Disponíveis", new PaginaEntregasDisponiveis(this));
        registrar(MINHAS, Icone.MOTO, "Minhas entregas", new PaginaMinhasEntregas(this));
        registrar(EXTRATO, Icone.GRAFICO, "Extrato", new PaginaExtrato(this));
        registrar(PREFERENCIAS, Icone.AJUSTES, "Preferências", new PaginaPreferencias(this));
        registrar(PERFIL, Icone.USUARIO, "Meu perfil", new PaginaPerfilMotoboy(this));

        // chave no cabeçalho: funciona em qualquer página
        chave = new Interruptor(motoboy.isDisponivel());
        chave.setToolTipText("Ficar disponível/indisponível para entregas");
        chave.setOuvinte(ligado -> definirDisponivel(ligado));
        acoesCabecalho.add(status);
        acoesCabecalho.add(chave);

        // ao entrar, o motoboy vê primeiro as entregas que aguardam uma ação dele
        navegar(INICIO);
    }

    /** Muda a disponibilidade do motoboy. Retorna false se a operação falhar. */
    boolean definirDisponivel(boolean disponivel) {
        if (!Dialogos.executar(this, () -> servico().definirDisponivel(motoboy, disponivel))) {
            chave.setLigado(motoboy.isDisponivel());
            return false;
        }
        Notificacao.info(this, disponivel ? "Você está disponível" : "Você está indisponível",
                disponivel ? "As entregas compatíveis com você já aparecem na lista."
                        : "Você não verá novas entregas até ficar disponível de novo.");
        recarregarPaginaAtual();
        return true;
    }

    @Override
    public void atualizarIndicadores() {
        definirContador(MINHAS, servico().pendencias(motoboy).size());
        definirContador(DISPONIVEIS, servico().entregasDisponiveis(motoboy).size());
        status.definir(motoboy.isDisponivel() ? "Disponível" : "Indisponível",
                motoboy.isDisponivel() ? Tema.SUCESSO : Tema.TEXTO_3);
        chave.setLigado(motoboy.isDisponivel());
        acoesCabecalho.revalidate();
    }

    /**
     * Cartão de entrega na visão do motoboy com a próxima ação possível:
     * assumir, confirmar a retirada ou encerrar com o código do cliente.
     */
    CartaoPedido cartaoEntrega(Pedido pedido, Pagina origem) {
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JComponent destaque = null;
        boolean minha = pedido.getIdMotoboy() == motoboy.getId();

        if (pedido.getSituacao() instanceof EmPreparo && !pedido.temMotoboy()) {
            destaque = Ui.comIcone("Frete " + Formatador.moeda(pedido.getFrete()) + " · "
                    + Formatador.distancia(pedido.getDistancia()) + " · " + pedido.getVolume() + " itens",
                    Icone.RAIO, Tema.PEQUENO + 0.5f, Tema.SUCESSO);
            Botao assumir = new Botao("Assumir entrega", Icone.CHECK, Botao.PRIMARIO).compacto();
            assumir.addActionListener(e -> {
                if (Dialogos.executar(origem, () -> servico().assumirEntrega(motoboy, pedido))) {
                    Notificacao.sucesso(origem, "Entrega assumida! Vá até " + pedido.getNomeRestaurante()
                            + " para retirar o pedido.");
                    origem.recarregar();
                }
            });
            acoes.add(assumir);
        } else if (minha && pedido.getSituacao() instanceof EmPreparo) {
            destaque = Ui.comIcone("Retire em " + pedido.getEnderecoRetirada().getDescricao(), Icone.LOJA,
                    Tema.PEQUENO + 0.5f, Tema.VIOLETA);
            Botao retirar = new Botao("Confirmar retirada", Icone.SACOLA, Botao.PRIMARIO).compacto();
            retirar.addActionListener(e -> {
                if (Dialogos.executar(origem, () -> servico().confirmarRetirada(motoboy, pedido))) {
                    Notificacao.sucesso(origem, "Pedido retirado. Boa entrega!");
                    origem.recarregar();
                }
            });
            acoes.add(retirar);
        } else if (minha && pedido.getSituacao() instanceof EmEntrega) {
            destaque = Ui.comIcone("Entregar em " + pedido.getEnderecoEntrega().getDescricao(), Icone.PIN,
                    Tema.PEQUENO + 0.5f, Tema.INFO);
            Botao encerrar = new Botao("Encerrar entrega", Icone.CADEADO, Botao.PRIMARIO).compacto();
            encerrar.addActionListener(e -> pedirCodigo(pedido, origem));
            acoes.add(encerrar);
        } else if (!pedido.estaEmAndamento()) {
            destaque = Ui.comIcone("Frete " + Formatador.moeda(pedido.getFrete()) + "  +  gorjeta "
                    + Formatador.moeda(pedido.getGorjeta()) + "   ·   entregue " + Formatador.dataHora(pedido.getDataEntrega()),
                    Icone.CARTEIRA, Tema.PEQUENO + 0.5f, Tema.SUCESSO);
        }
        return new CartaoPedido(pedido, CartaoPedido.VISAO_MOTOBOY, destaque,
                acoes.getComponentCount() > 0 ? acoes : null);
    }

    /** O código errado mantém o diálogo aberto com a mensagem de erro no campo. */
    private void pedirCodigo(Pedido pedido, Pagina origem) {
        Dialogos.pedirTexto(origem, "Encerrar entrega " + Formatador.numeroPedido(pedido.getId()),
                "Peça a " + pedido.getNomeCliente() + " o código de entrega de 4 dígitos que aparece no app.",
                "Código de entrega", Icone.CADEADO, false, "Encerrar entrega", false, codigo -> {
                    servico().encerrarEntrega(motoboy, pedido, codigo);
                    Notificacao.sucesso(origem, "Entrega concluída! + " + Formatador.moeda(pedido.getFrete())
                            + " no seu extrato.");
                    origem.recarregar();
                });
    }

    ServicoMotoboy servico() {
        return getSistema().getMotoboys();
    }

    Motoboy getMotoboy() {
        return motoboy;
    }
}
