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
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Painel de rolagem com barra fina e arredondada, sem as setas, e um passo
 * de rolagem maior que o padrão do Swing (que é lento demais na roda).
 */
public class Rolagem extends JScrollPane {

    public Rolagem(JComponent conteudo) {
        super(conteudo);
        setBorder(BorderFactory.createEmptyBorder());
        setViewportBorder(null);
        setOpaque(false);
        getViewport().setOpaque(false);
        setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
        getVerticalScrollBar().setUI(new BarraFina());
        getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        getVerticalScrollBar().setOpaque(false);
        getVerticalScrollBar().setUnitIncrement(24);
    }

    /** Volta ao topo (usado ao trocar de página). */
    public void irParaTopo() {
        getVerticalScrollBar().setValue(0);
    }

    /** Barra de rolagem fina, sem setas, com o "polegar" arredondado. */
    private static class BarraFina extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = Tema.BORDA_FORTE;
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        @Override
        protected JButton createIncreaseButton(int orientacao) {
            return botaoInvisivel();
        }

        private JButton botaoInvisivel() {
            JButton botao = new JButton();
            botao.setPreferredSize(new Dimension(0, 0));
            botao.setMinimumSize(new Dimension(0, 0));
            botao.setMaximumSize(new Dimension(0, 0));
            return botao;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle limites) {
            // trilho transparente
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle limites) {
            if (limites.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            g2.setColor(isThumbRollover() || isDragging ? Tema.TEXTO_3 : Tema.BORDA_FORTE);
            g2.fill(new RoundRectangle2D.Float(limites.x + 3, limites.y + 2, limites.width - 6, limites.height - 4, 6, 6));
            g2.dispose();
        }
    }

    /**
     * Painel para ser o conteúdo de uma Rolagem: acompanha a largura da
     * área visível (sem rolagem horizontal) e, opcionalmente, estica para
     * preencher a altura quando o conteúdo é menor que a área visível.
     */
    public static class Conteudo extends javax.swing.JPanel implements javax.swing.Scrollable {

        private final boolean preencherAltura;

        /** @param preencherAltura se true, estica para ocupar toda a altura visível */
        public Conteudo(java.awt.LayoutManager layout, boolean preencherAltura) {
            super(layout);
            this.preencherAltura = preencherAltura;
            setOpaque(false);
        }

        public Conteudo(java.awt.LayoutManager layout) {
            this(layout, false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
            return visivel.height - 40;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return preencherAltura && getParent() instanceof JViewport
                    && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
