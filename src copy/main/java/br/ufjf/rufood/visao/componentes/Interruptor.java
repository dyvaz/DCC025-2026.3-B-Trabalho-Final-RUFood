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
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * Chave liga/desliga. Verde quando ligada, cinza quando desligada.
 * Usada para "Aberto/Fechado", "Disponível" e opções dos itens do cardápio.
 */
public class Interruptor extends JComponent {

    /** Avisado quando o usuário muda o estado. */
    public interface Ouvinte {
        void alterado(boolean ligado);
    }

    private boolean ligado;
    private Ouvinte ouvinte;

    public Interruptor(boolean ligado) {
        this.ligado = ligado;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    alternar();
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE && isEnabled()) {
                    alternar();
                }
            }
        });
    }

    public void setOuvinte(Ouvinte ouvinte) {
        this.ouvinte = ouvinte;
    }

    private void alternar() {
        setLigado(!ligado);
        if (ouvinte != null) {
            ouvinte.alterado(ligado);
        }
    }

    /** Muda o estado sem avisar o ouvinte (usado para desfazer em caso de erro). */
    public void setLigado(boolean ligado) {
        this.ligado = ligado;
        repaint();
    }

    public boolean isLigado() {
        return ligado;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(50, 28);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        float p = ligado ? 1f : 0f;
        g2.setColor(Tema.misturar(Tema.BORDA_FORTE, Tema.SUCESSO, p));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        float diametro = h - 6;
        float x = 3 + p * (w - diametro - 6);
        g2.setColor(new Color(60, 40, 30, 40));
        g2.fill(new Ellipse2D.Float(x, 4, diametro, diametro));
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(new Ellipse2D.Float(x, 3, diametro, diametro));
        g2.dispose();
    }
}
