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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;

/**
 * Avaliação de 1 a 5 estrelas. As estrelas acendem ao passar o mouse e
 * ficam acesas até a escolhida depois do clique.
 */
public class SeletorEstrelas extends JComponent {

    private static final int TAMANHO = 34;
    private static final int ESPACO = 6;

    private int valor;
    private int previa;

    public SeletorEstrelas() {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                previa = estrelaEm(e.getX());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                previa = 0;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                valor = estrelaEm(e.getX());
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private int estrelaEm(int x) {
        return Math.max(1, Math.min(5, x / (TAMANHO + ESPACO) + 1));
    }

    public int getValor() {
        return valor;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(5 * TAMANHO + 4 * ESPACO + 8, TAMANHO + 10);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int ativo = previa > 0 ? previa : valor;
        for (int i = 0; i < 5; i++) {
            float s = TAMANHO;
            float x = i * (TAMANHO + ESPACO) + 4;
            float y = (getHeight() - s) / 2f;
            boolean aceso = i < ativo;
            Icone.desenhar(g2, aceso ? Icone.ESTRELA : Icone.ESTRELA_VAZIA, x, y, s,
                    aceso ? Tema.ALERTA : Tema.BORDA_FORTE);
        }
        g2.dispose();
    }
}
