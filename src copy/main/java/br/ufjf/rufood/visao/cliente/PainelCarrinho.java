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

import br.ufjf.rufood.excecao.CupomInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.cliente.Carrinho;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.pedido.ItemPedido;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.ResumoPedido;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.componentes.Aquarela;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoTexto;
import br.ufjf.rufood.visao.componentes.ControleQuantidade;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Modal;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelModal;
import br.ufjf.rufood.visao.componentes.Rolagem;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.TicketCodigo;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Carrinho fixo ao lado do cardápio: itens com quantidade, cupom de
 * desconto e o resumo de valores (itens, desconto, frete e total), que é
 * mostrado ANTES da confirmação, como pede a especificação.
 */
class PainelCarrinho extends JPanel {

    private final TelaCliente tela;
    private final Restaurante restaurante;
    private final PaginaCardapio pagina;

    PainelCarrinho(TelaCliente tela, Restaurante restaurante, PaginaCardapio pagina) {
        super(new BorderLayout(0, 16));
        this.tela = tela;
        this.restaurante = restaurante;
        this.pagina = pagina;
        setOpaque(false);
        setPreferredSize(new Dimension(372, 10));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(20, 24, 24, 26)));

        JPanel topo = Ui.coluna();
        topo.add(Ui.esquerda(Ui.titulo("Seu pedido", Tema.TITULO_2)));
        topo.add(Ui.espacoV(4));
        topo.add(Ui.esquerda(Ui.texto("em " + restaurante.getNome(), Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        add(topo, BorderLayout.NORTH);

        Carrinho carrinho = tela.getCarrinho();
        boolean desteRestaurante = !carrinho.estaVazio() && carrinho.getIdRestaurante() == restaurante.getId();
        if (!desteRestaurante) {
            String descricao = carrinho.estaVazio()
                    ? "Adicione itens do cardápio para montar o seu pedido."
                    : "Seu carrinho tem itens de outro restaurante. Adicionar daqui inicia um carrinho novo.";
            add(new EstadoVazio(Icone.SACOLA, "Carrinho vazio", descricao, null), BorderLayout.CENTER);
            return;
        }
        add(criarListaItens(carrinho), BorderLayout.CENTER);
        add(criarResumo(carrinho), BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(Tema.SUPERFICIE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        Aquarela.papel(g2, new java.awt.Rectangle(0, 0, getWidth(), getHeight()));
        g2.dispose();
    }

    private JComponent criarListaItens(Carrinho carrinho) {
        Rolagem.Conteudo lista = new Rolagem.Conteudo(null);
        lista.setLayout(new javax.swing.BoxLayout(lista, javax.swing.BoxLayout.Y_AXIS));
        for (ItemPedido item : carrinho.getItens()) {
            JPanel linha = Ui.painel(new BorderLayout(10, 0));
            JPanel textos = Ui.coluna();
            textos.add(Ui.esquerda(Ui.negrito(item.getNome(), Tema.PEQUENO + 1, Tema.TEXTO)));
            textos.add(Ui.espacoV(3));
            textos.add(Ui.esquerda(Ui.texto(Formatador.moeda(item.getSubtotal()), Tema.PEQUENO, Tema.TEXTO_2)));
            linha.add(textos, BorderLayout.CENTER);
            ItemCardapio original = restaurante.buscarItem(item.getIdItem());
            linha.add(new ControleQuantidade(item.getQuantidade(), q -> {
                if (original != null) {
                    pagina.alterarQuantidade(original, q);
                }
            }), BorderLayout.EAST);
            linha.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            lista.add(Ui.esticar(linha));
            lista.add(Ui.separador());
        }
        return new Rolagem(lista);
    }

    private JPanel criarResumo(Carrinho carrinho) {
        Cliente cliente = tela.getCliente();
        ResumoPedido resumo = calcular(carrinho);
        JPanel coluna = Ui.coluna();

        // ---------- cupom ----------
        if (tela.getCupom().isEmpty()) {
            JPanel linhaCupom = Ui.painel(new BorderLayout(8, 0));
            CampoTexto campoCupom = new CampoTexto("Cupom de desconto", Icone.CUPOM);
            Botao aplicar = new Botao("Aplicar", Botao.SECUNDARIO);
            Runnable aplicarCupom = () -> aplicarCupom(campoCupom.getText());
            aplicar.addActionListener(e -> aplicarCupom.run());
            campoCupom.addActionListener(e -> aplicarCupom.run());
            linhaCupom.add(campoCupom, BorderLayout.CENTER);
            linhaCupom.add(aplicar, BorderLayout.EAST);
            coluna.add(Ui.esticar(linhaCupom));
        } else {
            Cupom cupom = restaurante.buscarCupom(tela.getCupom());
            JPanel aplicado = Ui.painel(new BorderLayout(8, 0));
            aplicado.add(Ui.comIcone(tela.getCupom() + " aplicado" + (cupom != null ? " · " + cupom.getDescricaoDesconto() : ""),
                    Icone.CUPOM, Tema.PEQUENO + 0.5f, Tema.SUCESSO), BorderLayout.CENTER);
            Botao remover = new Botao("", Icone.X, Botao.FANTASMA).compacto();
            remover.setToolTipText("Remover cupom");
            remover.addActionListener(e -> {
                tela.setCupom("");
                pagina.recarregar();
            });
            aplicado.add(remover, BorderLayout.EAST);
            coluna.add(Ui.esticar(aplicado));
        }
        coluna.add(Ui.espacoV(18));

        // ---------- valores ----------
        coluna.add(linhaValor("Itens (" + resumo.getVolume() + ")", Formatador.moeda(resumo.getSubtotal()), Tema.TEXTO_2));
        if (resumo.temCupom()) {
            coluna.add(linhaValor("Desconto", "- " + Formatador.moeda(resumo.getDesconto()), Tema.SUCESSO));
        }
        coluna.add(linhaValor("Frete · " + Formatador.distancia(resumo.getDistancia()),
                Formatador.moeda(resumo.getFrete()), Tema.TEXTO_2));
        coluna.add(Ui.espacoV(4));
        coluna.add(Ui.separador());
        coluna.add(Ui.espacoV(8));
        coluna.add(Ui.esticar(Ui.lados(Ui.negrito("Total", Tema.TITULO_3, Tema.TEXTO),
                Ui.negrito(Formatador.moeda(resumo.getTotal()), Tema.TITULO_2 + 2, Tema.TEXTO))));
        coluna.add(Ui.espacoV(8));
        boolean saldoSuficiente = cliente.temSaldoPara(resumo.getTotal());
        coluna.add(Ui.esticar(Ui.lados(Ui.texto("Seu saldo", Tema.PEQUENO, Tema.TEXTO_3),
                Ui.negrito(Formatador.moeda(cliente.getSaldo()), Tema.PEQUENO,
                        saldoSuficiente ? Tema.TEXTO_2 : Tema.PERIGO))));
        coluna.add(Ui.espacoV(16));

        Botao revisar = new Botao("Revisar e pagar", Icone.SETA_DIREITA, Botao.PRIMARIO);
        revisar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        revisar.setAlignmentX(LEFT_ALIGNMENT);
        revisar.setEnabled(tela.servico().estaRecebendoPedidos(restaurante));
        revisar.addActionListener(e -> abrirConfirmacao(carrinho));
        coluna.add(revisar);
        if (!saldoSuficiente) {
            coluna.add(Ui.espacoV(8));
            Botao recarga = new Botao("Adicionar crédito", Icone.CARTEIRA, Botao.FANTASMA).compacto();
            recarga.addActionListener(e -> tela.navegar(TelaCliente.CARTEIRA));
            JPanel area = Ui.painel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            area.add(recarga);
            coluna.add(Ui.esticar(area));
        }
        return coluna;
    }

    /** Calcula o resumo; se o cupom deixou de valer, remove-o e avisa. */
    private ResumoPedido calcular(Carrinho carrinho) {
        try {
            return tela.servico().calcularResumo(tela.getCliente(), restaurante, carrinho, tela.getCupom());
        } catch (CupomInvalidoException e) {
            tela.setCupom("");
            Notificacao.erro(tela, e.getMessage());
            return calcular(carrinho);
        } catch (OperacaoInvalidaException e) {
            // carrinho vazio: não acontece aqui, pois só montamos o resumo com itens
            throw new IllegalStateException(e);
        }
    }

    private void aplicarCupom(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            Notificacao.erro(this, "Digite o código do cupom.");
            return;
        }
        try {
            Cupom cupom = tela.servico().validarCupom(restaurante, codigo);
            tela.setCupom(cupom.getCodigo());
            Notificacao.sucesso(this, "Cupom " + cupom.getCodigo() + " aplicado: " + cupom.getDescricaoDesconto() + ".");
            pagina.recarregar();
        } catch (CupomInvalidoException e) {
            Notificacao.erro(this, e.getMessage());
        }
    }

    private JPanel linhaValor(String rotulo, String valor, Color cor) {
        JPanel linha = Ui.lados(Ui.texto(rotulo, Tema.CORPO - 0.5f, Tema.TEXTO_2), Ui.negrito(valor, Tema.CORPO - 0.5f, cor));
        linha.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return Ui.esticar(linha);
    }

    // ------------------------------------------------------------------
    // Confirmação e pagamento
    // ------------------------------------------------------------------

    private void abrirConfirmacao(Carrinho carrinho) {
        Cliente cliente = tela.getCliente();
        ResumoPedido resumo = calcular(carrinho);
        PainelModal painel = new PainelModal("Confirmar pedido",
                "Revise os valores. O total será debitado do seu saldo RUFood.", Icone.SACOLA, Tema.acento(), 520);

        JPanel corpo = Ui.coluna();
        for (ItemPedido item : carrinho.getItens()) {
            corpo.add(linhaValor(item.getQuantidade() + "x  " + item.getNome(), Formatador.moeda(item.getSubtotal()),
                    Tema.TEXTO));
        }
        corpo.add(Ui.separador());
        corpo.add(Ui.espacoV(10));
        corpo.add(linhaValor("Valor dos itens", Formatador.moeda(resumo.getSubtotal()), Tema.TEXTO_2));
        if (resumo.temCupom()) {
            corpo.add(linhaValor("Desconto (" + resumo.getCodigoCupom() + ")",
                    "- " + Formatador.moeda(resumo.getDesconto()), Tema.SUCESSO));
        }
        corpo.add(linhaValor("Frete (" + Formatador.distancia(resumo.getDistancia()) + " · R$ 5,00 + R$ 1,50/km)",
                Formatador.moeda(resumo.getFrete()), Tema.TEXTO_2));
        corpo.add(Ui.separador());
        corpo.add(Ui.espacoV(10));
        corpo.add(Ui.esticar(Ui.lados(Ui.negrito("Total", Tema.TITULO_3, Tema.TEXTO),
                Ui.negrito(Formatador.moeda(resumo.getTotal()), Tema.TITULO_2 + 2, Tema.TEXTO))));
        corpo.add(Ui.espacoV(18));

        JPanel entrega = Ui.painel(new BorderLayout(0, 4));
        entrega.add(Ui.negrito("ENTREGAR EM", Tema.MINIMO, Tema.TEXTO_3), BorderLayout.NORTH);
        entrega.add(Ui.comIcone(cliente.getEndereco().toString(), Icone.PIN, Tema.CORPO - 0.5f, Tema.TEXTO), BorderLayout.CENTER);
        corpo.add(Ui.esticar(entrega));
        corpo.add(Ui.espacoV(14));
        JLabel saldo = Ui.texto("Saldo atual " + Formatador.moeda(cliente.getSaldo()) + "   →   após o pagamento "
                + Formatador.moeda(cliente.getSaldo().subtract(resumo.getTotal())), Tema.PEQUENO + 0.5f,
                cliente.temSaldoPara(resumo.getTotal()) ? Tema.TEXTO_2 : Tema.PERIGO);
        corpo.add(Ui.esquerda(saldo));
        painel.setCorpo(corpo);

        painel.adicionarCancelar();
        Botao pagar = painel.adicionarBotao("Pagar " + Formatador.moeda(resumo.getTotal()), Icone.CHECK, Botao.PRIMARIO);
        pagar.addActionListener(e -> {
            try {
                Pedido pedido = tela.servico().realizarPedido(cliente, restaurante, carrinho, tela.getCupom());
                tela.setCupom("");
                painel.fechar();
                mostrarSucesso(pedido);
            } catch (RUFoodException erro) {
                Notificacao.erro(painel, erro.getMessage());
            }
        });
        Modal.abrir(this, painel);
    }

    private void mostrarSucesso(Pedido pedido) {
        PainelModal painel = new PainelModal("Pedido enviado!",
                "Pedido " + Formatador.numeroPedido(pedido.getId()) + " pago. Agora é só aguardar "
                + pedido.getNomeRestaurante() + " aceitar.", Icone.CHECK, Tema.SUCESSO, 480);
        JPanel corpo = Ui.coluna();
        corpo.add(Ui.esquerda(new TicketCodigo(pedido.getCodigoEntrega())));
        corpo.add(Ui.espacoV(12));
        corpo.add(Ui.esquerda(Ui.paragrafo("Guarde este código: o motoboy vai pedir para encerrar a entrega. "
                + "Ele também fica disponível em \"Meus pedidos\".", 400, Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
        painel.setCorpo(corpo);
        Botao continuar = painel.adicionarBotao("Continuar comprando", null, Botao.FANTASMA);
        continuar.addActionListener(e -> {
            painel.fechar();
            pagina.recarregar();
        });
        Botao acompanhar = painel.adicionarBotao("Acompanhar pedido", Icone.SETA_DIREITA, Botao.PRIMARIO);
        acompanhar.addActionListener(e -> {
            painel.fechar();
            tela.navegar(TelaCliente.PEDIDOS);
        });
        Modal modal = Modal.abrir(this, painel);
        modal.setAoFechar(() -> tela.atualizarIndicadores());
        pagina.recarregar();
    }
}
