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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Painel de destaque pintado em aquarela: uma folha de papel com manchas
 * suaves da cor escolhida no canto direito. Usado no topo do início, no
 * cardápio do restaurante e na carteira. O texto por cima fica na cor da
 * tinta (escuro), sempre legível.
 */
public class PainelAquarela extends JPanel {

    private final Color pigmento;
    private final Color pigmentoApoio;
    private final long semente;

    public PainelAquarela(LayoutManager layout, Color pigmento, Color pigmentoApoio, long semente) {
        super(layout);
        this.pigmento = pigmento;
        this.pigmentoApoio = pigmentoApoio;
        this.semente = semente;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 2, Tema.RAIO * 2, Tema.RAIO * 2);
        g2.setColor(new Color(90, 70, 50, 14));
        g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, h - 3, Tema.RAIO * 2, Tema.RAIO * 2));
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(forma);
        g2.clip(forma);

        // manchas: uma grande do pigmento principal e uma menor de apoio
        Aquarela.mancha(g2, w * 0.86f, h * 0.45f, Math.max(h * 0.9f, 120), h * 0.8f, pigmento, 0.9f, semente);
        Aquarela.mancha(g2, w * 0.70f, h * 0.95f, h * 0.55f, h * 0.45f, pigmentoApoio, 0.7f, semente + 11);
        Aquarela.papel(g2, forma);
        g2.dispose();

        Graphics2D g3 = (Graphics2D) g.create();
        Tema.suavizar(g3);
        g3.setColor(Tema.BORDA);
        g3.draw(forma);
        g3.dispose();
    }
}
