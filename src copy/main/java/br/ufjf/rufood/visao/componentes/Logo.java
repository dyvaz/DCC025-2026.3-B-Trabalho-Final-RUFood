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
import java.awt.Image;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

/**
 * Marca do RUFood: uma tigela fumegante desenhada a traço sobre uma mancha
 * de aquarela terracota, seguida do nome. Também gera os ícones da janela.
 */
public class Logo extends JComponent {

    private final int tamanho;
    private final boolean comNome;

    public Logo(int tamanho, boolean comNome) {
        this.tamanho = tamanho;
        this.comNome = comNome;
    }

    @Override
    public Dimension getPreferredSize() {
        if (!comNome) {
            return new Dimension(tamanho, tamanho);
        }
        FontMetrics fm = getFontMetrics(Tema.titulo(tamanho * 0.62f));
        return new Dimension(tamanho + 10 + fm.stringWidth("RUFood") + 4, tamanho);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        desenharSimbolo(g2, 0, 0, tamanho, true);
        if (comNome) {
            g2.setFont(Tema.titulo(tamanho * 0.62f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.TEXTO);
            g2.drawString("RUFood", tamanho + 10, (tamanho - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }

    /** Desenha o símbolo em qualquer posição e tamanho. */
    public static void desenharSimbolo(Graphics2D g, float x, float y, float s, boolean comMancha) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.translate(x, y);
        if (comMancha) {
            Aquarela.mancha(g2, s / 2, s / 2, s * 0.48f, Tema.PIGMENTO_TERRACOTA, 1.5f, 42);
        }
        g2.setColor(Tema.TEXTO);
        g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.055f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // tigela
        g2.draw(new Arc2D.Float(s * 0.22f, s * 0.30f, s * 0.56f, s * 0.46f, 180, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(s * 0.18f, s * 0.53f, s * 0.82f, s * 0.53f));
        // vapor
        for (int i = 0; i < 2; i++) {
            float bx = s * (0.42f + i * 0.17f);
            Path2D.Float vapor = new Path2D.Float();
            vapor.moveTo(bx, s * 0.44f);
            vapor.curveTo(bx - s * 0.07f, s * 0.36f, bx + s * 0.07f, s * 0.30f, bx, s * 0.20f);
            g2.draw(vapor);
        }
        g2.dispose();
    }

    /** Ícones da janela/barra de tarefas em vários tamanhos. */
    public static List<Image> iconesJanela() {
        List<Image> icones = new ArrayList<>();
        int[] tamanhos = {16, 24, 32, 48, 64, 128};
        for (int t : tamanhos) {
            BufferedImage imagem = new BufferedImage(t, t, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = imagem.createGraphics();
            desenharSimbolo(g2, 0, 0, t, true);
            g2.dispose();
            icones.add(imagem);
        }
        return icones;
    }
}
