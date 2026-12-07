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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.geom.Line2D;
import javax.swing.JPanel;

/**
 * Ilustração em aquarela da tela de entrada: uma "mesa" vista de cima com
 * vários pratos (pizza, hambúrguer, sushi, suco, salada e sobremesa),
 * folhas e respingos de tinta. É uma pintura fixa, sem animação, feita com
 * os desenhos da classe DesenhoComida.
 */
public class IlustracaoAquarela extends JPanel {

    public IlustracaoAquarela(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(Tema.FUNDO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.FUNDO);
        g2.fillRect(0, 0, w, h);
        Aquarela.papel(g2, new Rectangle(0, 0, w, h));

        // a área dos pratos fica acima do texto (que ocupa o rodapé)
        float s = Math.min(w, h * 0.78f);
        float ox = (w - s) / 2f;
        float oy = h * 0.04f;

        // manchas de fundo, bem suaves, como uma toalha pintada
        Aquarela.mancha(g2, ox + s * 0.45f, oy + s * 0.42f, s * 0.42f, s * 0.36f, Tema.PIGMENTO_OCRE, 0.35f, 101);
        Aquarela.mancha(g2, ox + s * 0.95f, oy + s * 0.75f, s * 0.20f, s * 0.22f, Tema.PIGMENTO_ROSA, 0.35f, 102);
        Aquarela.mancha(g2, ox + s * 0.02f, oy + s * 0.05f, s * 0.20f, s * 0.16f, Tema.PIGMENTO_SALVIA, 0.35f, 103);

        DesenhoComida.desenhar(g2, DesenhoComida.PIZZA, ox + s * 0.44f, oy + s * 0.44f, s * 0.46f, false);
        DesenhoComida.desenhar(g2, DesenhoComida.HAMBURGUER, ox + s * 0.84f, oy + s * 0.20f, s * 0.26f, false);
        DesenhoComida.desenhar(g2, DesenhoComida.SUSHI, ox + s * 0.12f, oy + s * 0.16f, s * 0.24f, false);
        DesenhoComida.desenhar(g2, DesenhoComida.BEBIDA, ox + s * 0.86f, oy + s * 0.60f, s * 0.24f, false);
        DesenhoComida.desenhar(g2, DesenhoComida.SALADA, ox + s * 0.10f, oy + s * 0.62f, s * 0.24f, false);
        DesenhoComida.desenhar(g2, DesenhoComida.SOBREMESA, ox + s * 0.62f, oy + s * 0.86f, s * 0.17f, false);

        // folhas soltas e respingos
        folha(g2, ox + s * 0.70f, oy + s * 0.06f, s * 0.05f, 0.8, 3);
        folha(g2, ox + s * 0.28f, oy + s * 0.84f, s * 0.05f, -0.4, 4);
        folha(g2, ox + s * 0.33f, oy + s * 0.88f, s * 0.04f, 0.6, 5);
        Aquarela.mancha(g2, ox + s * 0.62f, oy + s * 0.12f, s * 0.012f, Tema.PIGMENTO_TERRACOTA, 1.6f, 9);
        Aquarela.mancha(g2, ox + s * 0.20f, oy + s * 0.40f, s * 0.010f, Tema.PIGMENTO_SALVIA, 1.6f, 10);
        Aquarela.mancha(g2, ox + s * 0.75f, oy + s * 0.40f, s * 0.012f, Tema.PIGMENTO_AZUL, 1.6f, 11);
        g2.dispose();
    }

    /** Folha: mancha verde alongada, girada no ângulo informado, com a nervura central. */
    private void folha(Graphics2D g, float cx, float cy, float tamanho, double angulo, long semente) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(angulo, cx, cy);
        Aquarela.mancha(g2, cx, cy, tamanho, tamanho * 0.42f, Tema.PIGMENTO_SALVIA, 1.6f, semente);
        g2.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(cx - tamanho * 0.85f, cy, cx + tamanho * 0.85f, cy));
        g2.dispose();
    }
}
