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

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * Código de entrega que o cliente mostra ao motoboy. Cada dígito fica em
 * uma casinha grande, fácil de ler em voz alta.
 */
public class TicketCodigo extends JComponent {

    private final String codigo;

    public TicketCodigo(String codigo) {
        this.codigo = codigo;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(190 + codigo.length() * 40, 58);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, h - 1, 22, 22);
        g2.setColor(Tema.SUPERFICIE_2);
        g2.fill(forma);
        g2.setColor(Tema.BORDA_FORTE);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4, 4}, 0));
        g2.draw(forma);

        g2.setFont(Tema.negrito(Tema.PEQUENO));
        g2.setColor(Tema.TEXTO);
        g2.drawString("Código de entrega", 16, 25);
        g2.setFont(Tema.fonte(Tema.MINIMO));
        g2.setColor(Tema.TEXTO_3);
        g2.drawString("Informe ao motoboy", 16, 42);

        g2.setFont(Tema.titulo(24f));
        FontMetrics fm = g2.getFontMetrics();
        float x = 180;
        for (int i = 0; i < codigo.length(); i++) {
            g2.setColor(Tema.SUPERFICIE);
            g2.fill(new RoundRectangle2D.Float(x, 8, 34, h - 16, 10, 10));
            g2.setColor(Tema.BORDA);
            g2.draw(new RoundRectangle2D.Float(x, 8, 34, h - 16, 10, 10));
            String digito = String.valueOf(codigo.charAt(i));
            g2.setColor(Tema.TEXTO);
            g2.drawString(digito, x + (34 - fm.stringWidth(digito)) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
            x += 40;
        }
        g2.dispose();
    }
}
