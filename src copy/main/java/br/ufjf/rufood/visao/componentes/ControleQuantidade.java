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
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Seletor de quantidade [ - ] 2 [ + ]. Avisa o ouvinte a cada clique;
 * quantidade zero significa "remover do carrinho".
 */
public class ControleQuantidade extends JPanel {

    /** Avisado com a nova quantidade escolhida. */
    public interface Ouvinte {
        void alterado(int quantidade);
    }

    private int quantidade;
    private final JLabel rotulo;

    public ControleQuantidade(int inicial, Ouvinte ouvinte) {
        super(new FlowLayout(FlowLayout.CENTER, 2, 3));
        setOpaque(false);
        quantidade = inicial;
        Botao menos = new Botao("", Icone.MENOS, Botao.FANTASMA).compacto();
        Botao mais = new Botao("", Icone.MAIS, Botao.FANTASMA).compacto();
        menos.setPreferredSize(new Dimension(30, 30));
        mais.setPreferredSize(new Dimension(30, 30));
        rotulo = Ui.negrito(String.valueOf(quantidade), Tema.CORPO, Tema.TEXTO);
        rotulo.setHorizontalAlignment(SwingConstants.CENTER);
        rotulo.setPreferredSize(new Dimension(26, 30));
        menos.addActionListener(e -> {
            quantidade = Math.max(0, quantidade - 1);
            rotulo.setText(String.valueOf(quantidade));
            ouvinte.alterado(quantidade);
        });
        mais.addActionListener(e -> {
            quantidade++;
            rotulo.setText(String.valueOf(quantidade));
            ouvinte.alterado(quantidade);
        });
        add(menos);
        add(rotulo);
        add(mais);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, 36);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.setColor(Tema.SUPERFICIE_2);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
        g2.setColor(Tema.BORDA);
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 18, 18));
        g2.dispose();
    }
}
