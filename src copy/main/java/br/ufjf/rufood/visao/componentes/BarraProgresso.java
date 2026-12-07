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

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * Barra simples de "quanto já foi usado" (ex.: pedidos em andamento em
 * relação ao limite). Fica na cor de alerta quando chega ao máximo.
 */
public class BarraProgresso extends JComponent {

    private final int valor;
    private final int maximo;

    public BarraProgresso(int valor, int maximo) {
        this.valor = valor;
        this.maximo = Math.max(1, maximo);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 10);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.SUPERFICIE_3);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        float proporcao = Math.min(1f, valor / (float) maximo);
        if (proporcao > 0) {
            g2.setColor(proporcao >= 1f ? Tema.ALERTA : Tema.SUCESSO);
            g2.fill(new RoundRectangle2D.Float(0, 0, Math.max(h, w * proporcao), h, h, h));
        }
        g2.dispose();
    }
}
