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

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.BarraProgresso;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Interruptor;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JPanel;

/**
 * Configuração do funcionamento: aberto/fechado, tipo de comida, horário
 * (apenas informativo) e limite de pedidos em andamento.
 */
class PaginaFuncionamento extends Pagina {

    private final TelaRestaurante telaRestaurante;

    PaginaFuncionamento(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    public String getTitulo() {
        return "Funcionamento";
    }

    @Override
    public String getSubtitulo() {
        return "Como e quando o seu restaurante recebe pedidos";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Restaurante restaurante = telaRestaurante.getRestaurante();

        JPanel topo = Ui.painel(new GridLayout(1, 2, 20, 0));
        // ---------- aberto / fechado ----------
        Cartao estado = cartao(new BorderLayout(16, 0));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.titulo(restaurante.isAberto() ? "Aberto para pedidos" : "Fechado",
                Tema.TITULO_3)));
        textos.add(Ui.espacoV(4));
        textos.add(Ui.esquerda(Ui.paragrafo("Somente restaurantes abertos recebem pedidos. Os clientes veem a "
                + "sinalização na busca.", 280, Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        estado.add(textos, BorderLayout.CENTER);
        Interruptor chave = new Interruptor(restaurante.isAberto());
        chave.setOuvinte(aberto -> {
            if (!telaRestaurante.definirAberto(aberto)) {
                chave.setLigado(!aberto);
            }
        });
        JPanel areaChave = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        areaChave.add(chave);
        estado.add(areaChave, BorderLayout.EAST);
        topo.add(estado);

        // ---------- capacidade ----------
        int andamento = telaRestaurante.servico().contarPedidosEmAndamento(restaurante);
        Cartao capacidade = cartao(new BorderLayout(0, 12));
        capacidade.add(Ui.lados(Ui.titulo("Pedidos em andamento", Tema.TITULO_3),
                Ui.titulo(andamento + " de " + restaurante.getLimitePedidos(), Tema.TITULO_3)),
                BorderLayout.NORTH);
        capacidade.add(new BarraProgresso(andamento, restaurante.getLimitePedidos()), BorderLayout.CENTER);
        capacidade.add(Ui.paragrafo("Ao atingir o limite, novos pedidos ficam pausados até algum ser entregue.",
                380, Tema.PEQUENO, Tema.TEXTO_3), BorderLayout.SOUTH);
        topo.add(capacidade);
        topo.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(Ui.esticar(topo));

        // ---------- formulário ----------
        conteudo.add(tituloSecao("Informações para os clientes", null, null));
        Formulario formulario = new Formulario();
        CampoFormulario tipo = formulario.registrar(CampoFormulario.texto("Tipo de comida", "Ex.: Italiana", Icone.PRATO),
                "Tipo de comida");
        CampoFormulario horario = formulario.registrar(CampoFormulario.texto("Horário de funcionamento",
                "Ex.: Seg a Sáb, 11h às 23h", Icone.RELOGIO), "Horário de funcionamento");
        CampoFormulario limite = formulario.registrar(CampoFormulario.texto("Limite de pedidos em andamento", "Ex.: 10",
                Icone.LISTA), "Limite de pedidos");
        tipo.setTexto(restaurante.getTipoComida());
        horario.setTexto(restaurante.getHorarioFuncionamento());
        limite.setTexto(String.valueOf(restaurante.getLimitePedidos()));

        Cartao form = cartao(new BorderLayout());
        JPanel coluna = Ui.coluna();
        JPanel linha = Ui.painel(new GridLayout(1, 2, 16, 0));
        linha.add(tipo);
        linha.add(limite);
        coluna.add(Ui.esticar(linha));
        coluna.add(Ui.esticar(horario));
        coluna.add(Ui.esquerda(Ui.texto("O horário é apenas informativo: quem decide se aceita pedidos é a chave "
                + "Aberto/Fechado.", Tema.PEQUENO, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(18));
        Botao salvar = new Botao("Salvar funcionamento", Icone.CHECK, Botao.PRIMARIO);
        salvar.addActionListener(e -> {
            try {
                telaRestaurante.servico().configurarFuncionamento(restaurante, tipo.getTexto(), horario.getTexto(),
                        limite.getTexto());
                Notificacao.sucesso(this, "Funcionamento atualizado.");
                recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, this);
            }
        });
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoes.add(salvar);
        coluna.add(Ui.esticar(acoes));
        form.add(coluna, BorderLayout.CENTER);
        conteudo.add(Ui.esticar(form));
    }
}
