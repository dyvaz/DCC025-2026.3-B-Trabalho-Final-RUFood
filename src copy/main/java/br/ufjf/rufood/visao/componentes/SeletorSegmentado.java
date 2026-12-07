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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

/**
 * Abas em pílula: a opção escolhida fica destacada. Usado para escolher o perfil no cadastro e para filtrar listas.
 */
public class SeletorSegmentado extends JComponent {

    /** Avisado quando outra opção é escolhida. */
    public interface Ouvinte {
        void selecionado(int indice);
    }

    private final String[] opcoes;
    private int selecionado;
    private Ouvinte ouvinte;

    public SeletorSegmentado(String[] opcoes, int inicial) {
        this.opcoes = opcoes;
        this.selecionado = inicial;
        setFont(Tema.negrito(Tema.PEQUENO));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int indice = indiceEm(e.getX());
                if (indice != selecionado) {
                    selecionar(indice);
                    if (ouvinte != null) {
                        ouvinte.selecionado(indice);
                    }
                }
            }
        });
    }

    public void setOuvinte(Ouvinte ouvinte) {
        this.ouvinte = ouvinte;
    }

    public void selecionar(int indice) {
        selecionado = indice;
        repaint();
    }

    public int getSelecionado() {
        return selecionado;
    }

    private int indiceEm(int x) {
        int largura = Math.max(1, getWidth() / opcoes.length);
        return Math.max(0, Math.min(opcoes.length - 1, x / largura));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int maior = 0;
        for (String opcao : opcoes) {
            maior = Math.max(maior, fm.stringWidth(opcao));
        }
        return new Dimension((maior + 36) * opcoes.length + 8, 44);
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : new Dimension(Integer.MAX_VALUE, 44);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.SUPERFICIE_3);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

        float largura = (w - 8) / (float) opcoes.length;
        float x = 4 + selecionado * largura;
        RoundRectangle2D indicador = new RoundRectangle2D.Float(x, 4, largura, h - 8, h - 8, h - 8);
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(indicador);
        g2.setColor(Tema.BORDA_FORTE);
        g2.draw(indicador);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < opcoes.length; i++) {
            float centro = 4 + i * largura + largura / 2f;
            g2.setColor(i == selecionado ? Tema.TEXTO : Tema.TEXTO_3);
            g2.drawString(opcoes[i], centro - fm.stringWidth(opcoes[i]) / 2f, (h - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}
