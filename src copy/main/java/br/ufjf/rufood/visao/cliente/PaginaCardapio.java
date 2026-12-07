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

import br.ufjf.rufood.modelo.cliente.Carrinho;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.Servico;
import br.ufjf.rufood.servico.ServicoCliente;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.Dialogos;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.PainelAquarela;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Cardápio de um restaurante, organizado em seções, com os pratos do dia
 * em destaque no topo. O carrinho fica fixo à direita.
 */
class PaginaCardapio extends Pagina {

    private final TelaCliente telaCliente;
    private final Restaurante restaurante;

    PaginaCardapio(TelaCliente tela, Restaurante restaurante) {
        super(tela);
        this.telaCliente = tela;
        this.restaurante = restaurante;
    }

    @Override
    public String getTitulo() {
        return restaurante.getNome();
    }

    @Override
    public String getSubtitulo() {
        return restaurante.getTipoComida() + "  ·  " + restaurante.getHorarioFuncionamento();
    }

    @Override
    protected JComponent criarLateral() {
        return new PainelCarrinho(telaCliente, restaurante, this);
    }

    @Override
    protected void montar(JPanel conteudo) {
        ServicoCliente servico = telaCliente.servico();
        boolean recebendo = servico.estaRecebendoPedidos(restaurante);
        conteudo.add(criarBanner(servico));

        if (!recebendo) {
            Cartao aviso = cartao(new BorderLayout(12, 0));
            aviso.comMargem(14, 18, 14, 18);
            String motivo = Servico.STATUS_FECHADO.equals(servico.getStatus(restaurante))
                    ? "está fechado no momento" : "atingiu o limite de pedidos em andamento";
            aviso.add(Ui.comIcone(restaurante.getNome() + " " + motivo + " e não está recebendo novos pedidos.",
                    Icone.ALERTA, Tema.CORPO - 0.5f, Tema.ALERTA), BorderLayout.CENTER);
            conteudo.add(Ui.espacoV(16));
            conteudo.add(Ui.esticar(aviso));
        }

        List<ItemCardapio> pratosDoDia = restaurante.getPratosDoDia();
        if (!pratosDoDia.isEmpty()) {
            conteudo.add(tituloSecao("Pratos do dia", "Escolhas especiais do restaurante para hoje", null));
            conteudo.add(grade(pratosDoDia, recebendo));
        }
        for (String secao : restaurante.getSecoes()) {
            List<ItemCardapio> itens = restaurante.getItensDaSecao(secao);
            conteudo.add(tituloSecao(secao, itens.size() == 1 ? "1 item" : itens.size() + " itens", null));
            conteudo.add(grade(itens, recebendo));
        }
        if (restaurante.getCardapio().isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.PRATO, "Cardápio em preparação",
                    "Este restaurante ainda não cadastrou itens.", null)));
        }
    }

    private GradeResponsiva grade(List<ItemCardapio> itens, boolean recebendo) {
        GradeResponsiva grade = new GradeResponsiva(280, 16, 3);
        Carrinho carrinho = telaCliente.getCarrinho();
        for (ItemCardapio item : itens) {
            int quantidade = carrinho.getIdRestaurante() == restaurante.getId() ? carrinho.quantidadeDe(item.getId()) : 0;
            grade.add(new CartaoItem(item, restaurante.getTipoComida(), quantidade, recebendo,
                    this::alterarQuantidade));
        }
        grade.setAlignmentX(Component.LEFT_ALIGNMENT);
        return grade;
    }

    /** Faixa pintada com a cor do restaurante: desenho da comida, nome, situação, nota e frete. */
    private JPanel criarBanner(ServicoCliente servico) {
        Cliente cliente = telaCliente.getCliente();
        Color pigmento = Tema.pigmentoDe(restaurante.getNome());
        PainelAquarela banner = new PainelAquarela(new BorderLayout(20, 0), pigmento, pigmento,
                restaurante.getNome().hashCode());
        banner.add(DesenhoComida.miniatura(DesenhoComida.tipoDe(restaurante.getTipoComida(), restaurante.getNome()),
                104, false), BorderLayout.WEST);

        JPanel textos = Ui.coluna();
        String status = servico.getStatus(restaurante);
        JPanel selos = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selos.add(new Selo(status, Tema.corDoStatus(status)));
        textos.add(Ui.esticar(selos));
        textos.add(Ui.espacoV(8));
        textos.add(Ui.esquerda(Ui.titulo(restaurante.getNome(), Tema.TITULO_1)));
        textos.add(Ui.espacoV(6));
        JPanel linha = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linha.add(Ui.nota(restaurante.getMediaAvaliacoes(), restaurante.getQuantidadeAvaliacoes(), Tema.CORPO));
        linha.add(Ui.espacoH(18));
        linha.add(Ui.comIcone(restaurante.getEndereco().getDescricao(), Icone.PIN, Tema.CORPO - 0.5f, Tema.TEXTO_2));
        textos.add(Ui.esticar(linha));
        banner.add(textos, BorderLayout.CENTER);

        JPanel direita = Ui.coluna();
        int distancia = restaurante.getEndereco().distanciaAte(cliente.getEndereco());
        JLabel rotulo = Ui.texto("Frete até você", Tema.PEQUENO, Tema.TEXTO_2);
        rotulo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        direita.add(rotulo);
        direita.add(Ui.espacoV(4));
        JLabel frete = Ui.titulo(Formatador.moeda(servico.estimarFrete(cliente, restaurante)), Tema.TITULO_1);
        frete.setAlignmentX(Component.RIGHT_ALIGNMENT);
        direita.add(frete);
        direita.add(Ui.espacoV(2));
        JLabel km = Ui.texto(Formatador.distancia(distancia) + " de distância", Tema.PEQUENO, Tema.TEXTO_2);
        km.setAlignmentX(Component.RIGHT_ALIGNMENT);
        direita.add(km);
        banner.add(direita, BorderLayout.EAST);
        return Ui.esticar(banner);
    }

    /** Chamado pelos cartões de item e pelo carrinho (0 = remover). */
    void alterarQuantidade(ItemCardapio item, int quantidade) {
        Carrinho carrinho = telaCliente.getCarrinho();
        if (quantidade > 0 && !carrinho.estaVazio() && carrinho.getIdRestaurante() != restaurante.getId()) {
            Restaurante outro = telaCliente.servico().buscarRestaurante(carrinho.getIdRestaurante());
            String nomeOutro = outro == null ? "outro restaurante" : outro.getNome();
            Dialogos.confirmar(this, "Começar um novo carrinho?",
                    "Seu carrinho tem itens de " + nomeOutro + ". Deseja esvaziá-lo e adicionar este item?",
                    "Esvaziar e adicionar", false, () -> {
                        carrinho.limpar();
                        telaCliente.setCupom("");
                        carrinho.adicionar(item, 1);
                        recarregar();
                    });
            return;
        }
        executar(() -> {
            if (carrinho.quantidadeDe(item.getId()) == 0) {
                carrinho.adicionar(item, quantidade);
            } else {
                carrinho.alterarQuantidade(item.getId(), quantidade);
            }
            if (carrinho.estaVazio()) {
                telaCliente.setCupom("");
            }
        });
    }
}
