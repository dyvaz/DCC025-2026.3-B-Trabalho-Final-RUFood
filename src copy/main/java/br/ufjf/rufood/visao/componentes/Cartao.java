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
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Cartão: uma "folha de papel" arredondada com textura, sombra leve e borda
 * fina. É o bloco básico de todas as telas. Quando é clicável, escurece de
 * leve ao passar o mouse, para a pessoa perceber que pode clicar.
 */
public class Cartao extends JPanel {

    private Color fundo = Tema.SUPERFICIE;
    private Color corDestaque;
    private Runnable aoClicar;
    private boolean mouseEmCima;

    public Cartao(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
    }

    /** Torna o cartão clicável (cursor de mão + realce ao passar o mouse). */
    public Cartao clicavel(Runnable acao) {
        this.aoClicar = acao;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseEmCima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // o mouse pode ter apenas passado para um componente de dentro do cartão
                Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), Cartao.this);
                if (!contains(p)) {
                    mouseEmCima = false;
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (aoClicar != null && SwingUtilities.isLeftMouseButton(e)) {
                    aoClicar.run();
                }
            }
        });
        return this;
    }

    public Cartao comFundo(Color cor) {
        this.fundo = cor;
        return this;
    }

    /** Borda colorida mais forte (ex.: pratos do dia, avisos). */
    public Cartao comDestaque(Color cor) {
        this.corDestaque = cor;
        return this;
    }

    public Cartao comMargem(int cima, int esquerda, int baixo, int direita) {
        setBorder(BorderFactory.createEmptyBorder(cima, esquerda, baixo, direita));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        float d = Tema.RAIO * 2f;
        float hv = mouseEmCima ? 1f : 0f;

        // sombra discreta (papel apoiado na mesa)
        g2.setColor(new Color(90, 70, 50, 16 + Math.round(10 * hv)));
        g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, h - 3, d, d));

        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 3, d, d);
        g2.setColor(Tema.misturar(fundo, Tema.SUPERFICIE_2, hv));
        g2.fill(forma);
        Aquarela.papel(g2, forma);

        if (corDestaque != null) {
            g2.setColor(Tema.alfa(corDestaque, 0.55f));
            g2.setStroke(new BasicStroke(1.6f));
        } else {
            g2.setColor(Tema.misturar(Tema.BORDA, Tema.BORDA_FORTE, hv));
        }
        g2.draw(forma);
        g2.dispose();
    }
}
