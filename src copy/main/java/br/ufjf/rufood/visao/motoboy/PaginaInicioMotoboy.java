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
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CartaoNumero;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.PainelAquarela;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JPanel;

/**
 * Início do motoboy: disponibilidade em destaque, números do dia, as
 * entregas em andamento que precisam de uma ação dele (retirar ou encerrar)
 * e uma prévia das entregas disponíveis.
 */
class PaginaInicioMotoboy extends Pagina {

    private final TelaMotoboy telaMotoboy;

    PaginaInicioMotoboy(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    public String getTitulo() {
        return "Olá, " + telaMotoboy.getMotoboy().getNome().split(" ")[0];
    }

    @Override
    public String getSubtitulo() {
        return telaMotoboy.getMotoboy().getVeiculo();
    }

    @Override
    protected void montar(JPanel conteudo) {
        Motoboy motoboy = telaMotoboy.getMotoboy();
        ServicoMotoboy servico = telaMotoboy.servico();
        int disponiveis = servico.entregasDisponiveis(motoboy).size();

        conteudo.add(criarDestaque(motoboy, disponiveis));

        // ---------- números do dia ----------
        LocalDate hoje = LocalDate.now();
        List<Pedido> doDia = servico.extratoPorDia(motoboy).get(hoje);
        GradeResponsiva numeros = new GradeResponsiva(210, 18, 4);
        numeros.add(new CartaoNumero(Icone.CARTEIRA, Tema.SUCESSO, "Ganhos de hoje",
                Formatador.moeda(servico.ganhoDoDia(motoboy, hoje)), "Frete + gorjetas"));
        numeros.add(new CartaoNumero(Icone.CHECK, Tema.ACENTO, "Entregas hoje",
                String.valueOf(doDia == null ? 0 : doDia.size()), servico.extrato(motoboy).size() + " no total"));
        numeros.add(new CartaoNumero(Icone.ESTRELA, Tema.ALERTA, "Avaliação média",
                motoboy.getQuantidadeAvaliacoes() == 0 ? "-" : Formatador.umaCasa(motoboy.getMediaAvaliacoes()),
                motoboy.getQuantidadeAvaliacoes() + " avaliação(ões)"));
        numeros.add(new CartaoNumero(Icone.AJUSTES, Tema.INFO, "Suas preferências",
                Formatador.moeda(motoboy.getFreteMinimo()), "frete mínimo · até " + motoboy.getVolumeMaximo() + " itens"));
        numeros.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(Ui.espacoV(18));
        conteudo.add(numeros);

        // ---------- entregas que dependem do motoboy ----------
        List<Pedido> pendencias = servico.pendencias(motoboy);
        if (!pendencias.isEmpty()) {
            conteudo.add(tituloSecao("Sua entrega agora", "Siga o próximo passo indicado no cartão", null));
            for (Pedido p : pendencias) {
                conteudo.add(Ui.esticar(telaMotoboy.cartaoEntrega(p, this)));
                conteudo.add(Ui.espacoV(14));
            }
        }

        // ---------- prévia das entregas disponíveis ----------
        List<Pedido> lista = servico.entregasDisponiveis(motoboy);
        if (!lista.isEmpty()) {
            Botao ver = new Botao("Ver todas", Icone.SETA_DIREITA, Botao.FANTASMA).compacto();
            ver.addActionListener(e -> tela.navegar(TelaMotoboy.DISPONIVEIS));
            conteudo.add(tituloSecao("Disponíveis para você", "Compatíveis com o seu frete mínimo e volume máximo", ver));
            for (int i = 0; i < lista.size() && i < 2; i++) {
                conteudo.add(Ui.esticar(telaMotoboy.cartaoEntrega(lista.get(i), this)));
                conteudo.add(Ui.espacoV(14));
            }
        }
    }

    /** Cartão principal com a disponibilidade e o botão da próxima ação. */
    private JPanel criarDestaque(Motoboy motoboy, int disponiveis) {
        boolean ativo = motoboy.isDisponivel();
        PainelAquarela destaque = new PainelAquarela(new BorderLayout(), ativo ? Tema.PIGMENTO_SALVIA : Tema.PIGMENTO_LAVANDA,
                Tema.PIGMENTO_AZUL, 23);
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.titulo(ativo ? "Você está disponível" : "Você está indisponível", Tema.TITULO_1)));
        textos.add(Ui.espacoV(8));
        String descricao = ativo
                ? (disponiveis == 0 ? "Nenhuma entrega para você agora. Assim que surgir, ela aparece em Disponíveis."
                        : disponiveis + " entrega(s) esperando por você.")
                : "Fique disponível para ver os pedidos que os restaurantes já aceitaram.";
        textos.add(Ui.esquerda(Ui.paragrafo(descricao, 460, Tema.CORPO, Tema.TEXTO_2)));
        textos.add(Ui.espacoV(18));
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        if (ativo) {
            Botao ver = new Botao("Ver entregas disponíveis", Icone.ROTA, Botao.PRIMARIO);
            ver.addActionListener(e -> tela.navegar(TelaMotoboy.DISPONIVEIS));
            acoes.add(ver);
            acoes.add(Ui.espacoH(10));
            Botao pausar = new Botao("Ficar indisponível", Botao.SECUNDARIO);
            pausar.addActionListener(e -> telaMotoboy.definirDisponivel(false));
            acoes.add(pausar);
        } else {
            Botao ficar = new Botao("Ficar disponível", Icone.RAIO, Botao.PRIMARIO);
            ficar.addActionListener(e -> telaMotoboy.definirDisponivel(true));
            acoes.add(ficar);
        }
        textos.add(Ui.esticar(acoes));
        destaque.add(textos, BorderLayout.CENTER);
        return Ui.esticar(destaque);
    }
}
