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
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.CartaoNumero;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.GraficoBarras;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Extrato de entregas: gráfico dos últimos 7 dias, totais e a lista de
 * entregas agrupada por dia, com frete, gorjeta e total diário (ganho diário).
 */
class PaginaExtrato extends Pagina {

    private static final String[] DIAS = {"seg", "ter", "qua", "qui", "sex", "sáb", "dom"};

    private final TelaMotoboy telaMotoboy;

    PaginaExtrato(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    public String getTitulo() {
        return "Extrato";
    }

    @Override
    public String getSubtitulo() {
        return "Frete e gorjeta de cada entrega realizada";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Motoboy motoboy = telaMotoboy.getMotoboy();
        ServicoMotoboy servico = telaMotoboy.servico();
        Map<LocalDate, List<Pedido>> porDia = servico.extratoPorDia(motoboy);
        List<Pedido> todas = servico.extrato(motoboy);
        LocalDate hoje = LocalDate.now();

        // ---------- gráfico dos últimos 7 dias ----------
        String[] rotulos = new String[7];
        BigDecimal[] valores = new BigDecimal[7];
        BigDecimal semana = BigDecimal.ZERO.setScale(2);
        for (int i = 0; i < 7; i++) {
            LocalDate dia = hoje.minusDays(6 - i);
            rotulos[i] = i == 6 ? "hoje" : DIAS[dia.getDayOfWeek().getValue() - 1];
            valores[i] = servico.ganhoDoDia(motoboy, dia);
            semana = semana.add(valores[i]);
        }
        Cartao grafico = cartao(new BorderLayout(0, 14));
        grafico.add(Ui.lados(Ui.titulo("Ganhos dos últimos 7 dias", Tema.TITULO_3),
                Ui.titulo(Formatador.moeda(semana), Tema.TITULO_3)), BorderLayout.NORTH);
        grafico.add(new GraficoBarras(rotulos, valores), BorderLayout.CENTER);
        conteudo.add(Ui.esticar(grafico));
        conteudo.add(Ui.espacoV(18));

        // ---------- totais ----------
        BigDecimal gorjetas = BigDecimal.ZERO.setScale(2);
        for (Pedido p : todas) {
            gorjetas = gorjetas.add(p.getGorjeta());
        }
        GradeResponsiva totais = new GradeResponsiva(210, 18, 3);
        totais.add(new CartaoNumero(Icone.RAIO, Tema.ACENTO, "Ganho de hoje",
                Formatador.moeda(servico.ganhoDoDia(motoboy, hoje)), Formatador.data(hoje)));
        totais.add(new CartaoNumero(Icone.CARTEIRA, Tema.SUCESSO, "Total recebido",
                Formatador.moeda(servico.somarGanhos(todas)), todas.size() + " entrega(s)"));
        totais.add(new CartaoNumero(Icone.PRESENTE, Tema.ALERTA, "Em gorjetas", Formatador.moeda(gorjetas),
                "Dadas pelos clientes"));
        totais.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(totais);

        // ---------- lista por dia ----------
        if (todas.isEmpty()) {
            conteudo.add(Ui.espacoV(10));
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.GRAFICO, "Seu extrato está vazio",
                    "As entregas concluídas aparecem aqui com o frete e a gorjeta.", null)));
            return;
        }
        List<LocalDate> dias = new ArrayList<>(porDia.keySet());
        Collections.sort(dias, Collections.reverseOrder());
        for (LocalDate dia : dias) {
            List<Pedido> entregas = porDia.get(dia);
            String nomeDia = dia.equals(hoje) ? "Hoje" : (dia.equals(hoje.minusDays(1)) ? "Ontem" : Formatador.data(dia));
            conteudo.add(tituloSecao(nomeDia, entregas.size() + " entrega(s)", Ui.titulo(
                    "Total do dia: " + Formatador.moeda(servico.somarGanhos(entregas)), Tema.TITULO_3)));
            Cartao lista = cartao(null);
            lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
            lista.comMargem(6, 22, 6, 22);
            boolean primeira = true;
            for (Pedido p : entregas) {
                lista.add(linha(p, primeira));
                primeira = false;
            }
            conteudo.add(Ui.esticar(lista));
        }
    }

    private JPanel linha(Pedido pedido, boolean primeira) {
        JPanel linha = Ui.painel(new BorderLayout(16, 0));
        linha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(primeira ? 0 : 1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 0, 14, 0)));
        linha.add(Ui.comIcone("", Icone.ROTA, Tema.TITULO_3, Tema.TEXTO_3), BorderLayout.WEST);
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.negrito(pedido.getNomeRestaurante() + "  →  " + pedido.getNomeCliente(),
                Tema.CORPO - 0.5f, Tema.TEXTO)));
        textos.add(Ui.espacoV(3));
        textos.add(Ui.esquerda(Ui.texto(Formatador.numeroPedido(pedido.getId()) + "  ·  "
                + Formatador.hora(pedido.getDataEntrega()) + "  ·  " + Formatador.distancia(pedido.getDistancia())
                + "  ·  frete " + Formatador.moeda(pedido.getFrete()) + "  ·  gorjeta "
                + Formatador.moeda(pedido.getGorjeta()), Tema.PEQUENO, Tema.TEXTO_3)));
        linha.add(textos, BorderLayout.CENTER);
        linha.add(Ui.negrito("+ " + Formatador.moeda(pedido.getGanhoMotoboy()), Tema.CORPO, Tema.SUCESSO),
                BorderLayout.EAST);
        return Ui.esticar(linha);
    }
}
