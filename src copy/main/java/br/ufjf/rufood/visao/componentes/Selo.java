/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * Selo em formato de pílula para status: "Aberto", "Em entrega",
 * "Prato do dia"... Fundo bem claro na cor do status e texto na mesma cor.
 */
public class Selo extends JComponent {

    private String texto;
    private Color cor;
    private final String icone;

    public Selo(String texto, Color cor, String icone) {
        this.texto = texto;
        this.cor = cor;
        this.icone = icone;
        setFont(Tema.negrito(Tema.MINIMO + 0.5f));
    }

    public Selo(String texto, Color cor) {
        this(texto, cor, null);
    }

    public void definir(String texto, Color cor) {
        this.texto = texto;
        this.cor = cor;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(texto) + (icone != null ? 38 : 32), 26);
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.alfa(cor, 0.13f));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        g2.setColor(Tema.alfa(cor, 0.30f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h, h));

        int x = 11;
        if (icone != null) {
            Icone.desenhar(g2, icone, x - 1, (h - 15) / 2f, 15, cor);
            x += 18;
        } else {
            g2.setColor(cor);
            g2.fill(new Ellipse2D.Float(x, h / 2f - 3.5f, 7, 7));
            x += 14;
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.misturar(cor, Tema.TEXTO, 0.3f));
        g2.drawString(texto, x, (h - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
