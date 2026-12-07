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

import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Aquarela;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Cupons de desconto do restaurante, exibidos como "ingressos" de papel.
 * Cupons vencidos continuam listados, mas esmaecidos.
 */
class PaginaCupons extends Pagina {

    private final TelaRestaurante telaRestaurante;

    PaginaCupons(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    public String getTitulo() {
        return "Cupons";
    }

    @Override
    public String getSubtitulo() {
        return "Descontos que só valem no seu restaurante e dentro da validade";
    }

    @Override
    protected void montar(JPanel conteudo) {
        List<Cupom> cupons = telaRestaurante.getRestaurante().getCupons();
        Botao novo = new Botao("Novo cupom", Icone.MAIS, Botao.PRIMARIO);
        novo.addActionListener(e -> new ModalCupom(telaRestaurante, this).abrir());
        if (cupons.isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.CUPOM, "Nenhum cupom criado",
                    "Crie cupons de valor fixo ou percentual para atrair clientes.", novo)));
            return;
        }
        conteudo.add(tituloSecao(cupons.size() + " cupom(ns)", "Clientes digitam o código no carrinho", novo));
        GradeResponsiva grade = new GradeResponsiva(300, 18, 3);
        for (Cupom cupom : cupons) {
            grade.add(new Ingresso(cupom));
        }
        grade.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(grade);
    }

    /**
     * Desenho do cupom: papel com recortes laterais, uma mancha de aquarela
     * do lado do desconto e linha pontilhada separando as duas partes.
     */
    private static class Ingresso extends JComponent {

        private final Cupom cupom;
        private final boolean valido;

        Ingresso(Cupom cupom) {
            this.cupom = cupom;
            this.valido = cupom.estaValidoEm(LocalDate.now());
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, 150);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            if (!valido) {
                // cupom vencido aparece desbotado
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
            }
            int w = getWidth();
            int h = getHeight() - 4;
            float corte = w * 0.64f;

            // forma com dois recortes semicirculares (efeito picote)
            Area forma = new Area(new RoundRectangle2D.Float(0, 0, w - 1, h, 28, 28));
            forma.subtract(new Area(new Ellipse2D.Float(corte - 12, -12, 24, 24)));
            forma.subtract(new Area(new Ellipse2D.Float(corte - 12, h - 12, 24, 24)));
            Aquarela.papel(g2, forma);

            // mancha de tinta no lado do desconto
            Color pigmento = valido ? Tema.PIGMENTO_TERRACOTA : Tema.TEXTO_3;
            Graphics2D tinta = (Graphics2D) g2.create();
            tinta.clip(forma);
            Aquarela.mancha(tinta, corte + (w - corte) / 2f, h / 2f, (w - corte) * 0.48f, h * 0.42f, pigmento, 0.8f,
                    cupom.getCodigo().hashCode());
            tinta.dispose();

            g2.setColor(Tema.BORDA_FORTE);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(forma);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3, 6}, 0));
            g2.draw(new Line2D.Float(corte, 16, corte, h - 16));

            // lado esquerdo: tipo, código e validade
            g2.setColor(Tema.TEXTO_3);
            g2.setFont(Tema.negrito(Tema.MINIMO));
            g2.drawString(cupom.getTipo().toUpperCase(), 22, 32);
            g2.setColor(Tema.TEXTO);
            g2.setFont(Tema.titulo(24f));
            FontMetrics fm = g2.getFontMetrics();
            String codigo = cupom.getCodigo();
            while (fm.stringWidth(codigo) > corte - 40 && codigo.length() > 4) {
                codigo = codigo.substring(0, codigo.length() - 2) + "…";
            }
            g2.drawString(codigo, 22, 72);
            g2.setFont(Tema.fonte(Tema.PEQUENO));
            g2.setColor(valido ? Tema.TEXTO_2 : Tema.PERIGO);
            g2.drawString((valido ? "Válido até " : "Expirou em ") + Formatador.data(cupom.getValidade()), 22, 104);

            // lado direito: valor do desconto
            g2.setColor(Tema.TEXTO);
            g2.setFont(Tema.titulo(Tema.TITULO_2));
            fm = g2.getFontMetrics();
            String desconto = cupom.getDescricaoDesconto().replace(" OFF", "");
            float centro = corte + (w - corte) / 2f;
            g2.drawString(desconto, centro - fm.stringWidth(desconto) / 2f, h / 2f + 2);
            g2.setFont(Tema.negrito(Tema.MINIMO));
            fm = g2.getFontMetrics();
            g2.drawString("de desconto", centro - fm.stringWidth("de desconto") / 2f, h / 2f + 22);
            g2.dispose();
        }
    }
}
