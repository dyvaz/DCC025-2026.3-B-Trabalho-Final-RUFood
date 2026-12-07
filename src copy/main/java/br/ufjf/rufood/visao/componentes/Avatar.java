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
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/**
 * Avatar: as iniciais do nome pintadas sobre uma mancha de aquarela.
 * Cada nome tem o seu pigmento, sempre o mesmo.
 */
public class Avatar extends JComponent {

    private final String iniciais;
    private final String nome;
    private final int tamanho;

    public Avatar(String iniciais, String nome, int tamanho) {
        this.iniciais = iniciais;
        this.nome = nome;
        this.tamanho = tamanho;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(tamanho, tamanho);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        float r = tamanho / 2f;
        Aquarela.mancha(g2, r, r, r * 0.92f, Tema.pigmentoDe(nome), 1.6f, nome.hashCode());
        g2.setFont(Tema.titulo(tamanho * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO);
        g2.drawString(iniciais, (tamanho - fm.stringWidth(iniciais)) / 2f, (tamanho - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }
}
