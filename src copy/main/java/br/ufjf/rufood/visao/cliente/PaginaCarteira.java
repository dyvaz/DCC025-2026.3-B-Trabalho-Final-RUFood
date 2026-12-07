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

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.CartaoNumero;
import br.ufjf.rufood.visao.componentes.Chip;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelAquarela;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Carteira do cliente: saldo, recarga simulada de crédito, um resumo dos
 * gastos e o histórico de transações (pedidos, gorjetas e estornos).
 */
class PaginaCarteira extends Pagina {

    private final TelaCliente telaCliente;

    PaginaCarteira(TelaCliente tela) {
        super(tela);
        this.telaCliente = tela;
    }

    @Override
    public String getTitulo() {
        return "Carteira";
    }

    @Override
    public String getSubtitulo() {
        return "Seus pedidos são pagos com este saldo";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Cliente cliente = telaCliente.getCliente();
        JPanel linha = Ui.painel(new GridLayout(1, 2, 20, 0));
        linha.add(criarSaldo(cliente));
        linha.add(criarRecarga(cliente));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(Ui.esticar(linha));

        // ---------- resumo ----------
        List<Pedido> pedidos = telaCliente.servico().pedidosDoCliente(cliente);
        int emAndamento = 0;
        for (Pedido p : pedidos) {
            if (p.estaEmAndamento()) {
                emAndamento++;
            }
        }
        GradeResponsiva resumo = new GradeResponsiva(220, 18, 3);
        resumo.add(new CartaoNumero(Icone.SACOLA, Tema.ACENTO, "Total gasto",
                Formatador.moeda(telaCliente.servico().totalGasto(cliente)), "Pedidos e gorjetas, sem os recusados"));
        resumo.add(new CartaoNumero(Icone.LISTA, Tema.VIOLETA, "Pedidos realizados", String.valueOf(pedidos.size()),
                "Desde que você entrou no RUFood"));
        resumo.add(new CartaoNumero(Icone.MOTO, Tema.INFO, "Em andamento", String.valueOf(emAndamento),
                "Pedidos que ainda não foram entregues"));
        resumo.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(Ui.espacoV(20));
        conteudo.add(resumo);

        // ---------- histórico de transações ----------
        conteudo.add(tituloSecao("Histórico de transações", "Tudo o que entrou e saiu do seu saldo", null));
        Cartao historico = cartao(null);
        historico.setLayout(new BoxLayout(historico, BoxLayout.Y_AXIS));
        historico.comMargem(6, 22, 6, 22);
        if (pedidos.isEmpty()) {
            historico.add(Ui.margem(Ui.texto("Nenhuma transação ainda.", Tema.CORPO, Tema.TEXTO_3), 14, 0, 14, 0));
        }
        for (Pedido p : pedidos) {
            historico.add(transacao("Pedido em " + p.getNomeRestaurante(), Formatador.numeroPedido(p.getId()) + "  ·  "
                    + Formatador.dataHora(p.getDataCriacao()), p.getTotal().negate(), Icone.SACOLA));
            if (p.getSituacao().getEtapa() < 0) {
                historico.add(transacao("Estorno", "Pedido " + Formatador.numeroPedido(p.getId())
                        + " recusado pelo restaurante", p.getTotal(), Icone.CARTEIRA));
            }
            if (p.foiAvaliado() && p.getAvaliacao().temGorjeta()) {
                historico.add(transacao("Gorjeta para " + p.getNomeMotoboy(), "Pedido "
                        + Formatador.numeroPedido(p.getId()), p.getGorjeta().negate(), Icone.PRESENTE));
            }
        }
        conteudo.add(Ui.esticar(historico));
    }

    /** Linha do histórico: ícone, descrição e valor (verde quando o dinheiro volta). */
    private JPanel transacao(String titulo, String detalhe, BigDecimal valor, String icone) {
        JPanel linha = Ui.painel(new BorderLayout(14, 0));
        linha.add(Ui.comIcone("", icone, Tema.TITULO_3, Tema.TEXTO_3), BorderLayout.WEST);
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.negrito(titulo, Tema.CORPO - 0.5f, Tema.TEXTO)));
        textos.add(Ui.espacoV(3));
        textos.add(Ui.esquerda(Ui.texto(detalhe, Tema.PEQUENO, Tema.TEXTO_3)));
        linha.add(textos, BorderLayout.CENTER);
        boolean entrada = valor.compareTo(BigDecimal.ZERO) > 0;
        linha.add(Ui.negrito((entrada ? "+ " : "") + Formatador.moeda(valor), Tema.CORPO,
                entrada ? Tema.SUCESSO : Tema.TEXTO), BorderLayout.EAST);
        linha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 0, 14, 0)));
        return Ui.esticar(linha);
    }

    private JPanel criarSaldo(Cliente cliente) {
        PainelAquarela painel = new PainelAquarela(new BorderLayout(), Tema.PIGMENTO_SALVIA, Tema.PIGMENTO_OCRE, 31);
        JPanel coluna = Ui.coluna();
        coluna.add(Ui.esquerda(Ui.comIcone("Seu saldo", Icone.CARTEIRA, Tema.CORPO, Tema.TEXTO_2)));
        coluna.add(Ui.espacoV(14));
        coluna.add(Ui.esquerda(Ui.titulo(Formatador.moeda(cliente.getSaldo()), 46f)));
        coluna.add(Ui.espacoV(14));
        coluna.add(Ui.esquerda(Ui.paragrafo("O valor do pedido é descontado daqui quando você confirma a compra. "
                + "Se o restaurante recusar, o dinheiro volta.", 330, Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
        painel.add(coluna, BorderLayout.CENTER);
        return painel;
    }

    private Cartao criarRecarga(Cliente cliente) {
        Cartao cartao = cartao(new BorderLayout());
        JPanel coluna = Ui.coluna();
        coluna.add(Ui.esquerda(Ui.titulo("Adicionar crédito", Tema.TITULO_2)));
        coluna.add(Ui.espacoV(4));
        coluna.add(Ui.esquerda(Ui.texto("Recarga de teste: nenhum valor real é cobrado.", Tema.PEQUENO, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(16));

        Formulario formulario = new Formulario();
        CampoFormulario valor = formulario.registrar(CampoFormulario.texto("Quanto você quer adicionar?", "R$ 0,00",
                Icone.CARTEIRA), "Valor da recarga");
        JPanel sugestoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        String[] valores = {"20,00", "50,00", "100,00", "200,00"};
        for (String v : valores) {
            Chip chip = new Chip("R$ " + v);
            chip.addActionListener(e -> valor.setTexto(v));
            sugestoes.add(chip);
            sugestoes.add(Ui.espacoH(8));
        }
        coluna.add(Ui.esticar(valor));
        coluna.add(Ui.esticar(sugestoes));
        coluna.add(Ui.espacoV(18));

        Botao adicionar = new Botao("Adicionar ao saldo", Icone.MAIS, Botao.PRIMARIO);
        Runnable recarregarSaldo = () -> {
            try {
                BigDecimal antes = cliente.getSaldo();
                telaCliente.servico().adicionarCredito(cliente, valor.getTexto());
                Notificacao.sucesso(this, Formatador.moeda(cliente.getSaldo().subtract(antes))
                        + " adicionados. Novo saldo: " + Formatador.moeda(cliente.getSaldo()) + ".");
                recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, this);
            }
        };
        adicionar.addActionListener(e -> recarregarSaldo.run());
        ((JTextField) valor.getCampo()).addActionListener(e -> recarregarSaldo.run());
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoes.add(adicionar);
        coluna.add(Ui.esticar(acoes));
        cartao.add(coluna, BorderLayout.CENTER);
        return cartao;
    }
}
