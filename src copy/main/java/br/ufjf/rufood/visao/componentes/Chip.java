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

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Pílula clicável para filtros e sugestões (tipos de comida, valores de
 * recarga, gorjeta). Quando escolhida, fica com a cor de destaque.
 */
public class Chip extends JButton {

    private boolean ativo;

    public Chip(String texto) {
        super(texto);
        setFont(Tema.negrito(Tema.PEQUENO));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
        repaint();
    }

    public boolean isAtivo() {
        return ativo;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 32, 36);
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
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h, h);
        if (ativo) {
            g2.setColor(Tema.ACENTO);
            g2.fill(forma);
        } else {
            g2.setColor(Tema.misturar(Tema.SUPERFICIE, Tema.SUPERFICIE_3, getModel().isRollover() ? 1f : 0f));
            g2.fill(forma);
            g2.setColor(Tema.BORDA_FORTE);
            g2.draw(forma);
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(ativo ? Tema.SUPERFICIE : Tema.TEXTO_2);
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
