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

import br.ufjf.rufood.modelo.pedido.situacao.SituacaoPedido;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import javax.swing.JComponent;

/**
 * Linha do tempo do pedido: Aguardando aceite -> Em preparo -> Em entrega
 * -> Entregue. As etapas já concluídas ficam marcadas, a atual fica em
 * negrito. Pedidos recusados mostram um X vermelho na primeira etapa.
 */
public class LinhaDoTempo extends JComponent {

    private static final String[] ETAPAS = {"Aguardando aceite", "Em preparo", "Em entrega", "Entregue"};

    private final int etapa;
    private final boolean recusado;

    public LinhaDoTempo(SituacaoPedido situacao) {
        this.etapa = situacao.getEtapa();
        this.recusado = etapa < 0;
        setFont(Tema.fonte(Tema.MINIMO + 0.5f));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(420, 58);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 58);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        // margem suficiente para o primeiro e o último rótulo não serem cortados
        float margem = Math.max(fm.stringWidth(ETAPAS[0]), fm.stringWidth(ETAPAS[3])) / 2f + 4;
        float y = 14;
        float passo = (w - margem * 2) / 3f;

        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Tema.SUPERFICIE_3);
        g2.draw(new Line2D.Float(margem, y, w - margem, y));
        if (!recusado && etapa > 0) {
            g2.setColor(Tema.ACENTO);
            g2.draw(new Line2D.Float(margem, y, margem + passo * etapa, y));
        }

        for (int i = 0; i < 4; i++) {
            float cx = margem + passo * i;
            boolean feito = !recusado && i <= etapa;
            boolean atual = !recusado && i == etapa;
            Color corTexto = Tema.TEXTO_3;
            if (recusado && i == 0) {
                g2.setColor(Tema.PERIGO);
                g2.fill(new Ellipse2D.Float(cx - 10, y - 10, 20, 20));
                Icone.desenhar(g2, Icone.X, cx - 6.5f, y - 6.5f, 13, Tema.SUPERFICIE);
                corTexto = Tema.PERIGO;
            } else if (feito) {
                g2.setColor(Tema.ACENTO);
                g2.fill(new Ellipse2D.Float(cx - 10, y - 10, 20, 20));
                Icone.desenhar(g2, Icone.CHECK, cx - 6.5f, y - 6.5f, 13, Tema.SUPERFICIE);
                corTexto = atual ? Tema.TEXTO : Tema.TEXTO_2;
            } else {
                g2.setColor(Tema.SUPERFICIE);
                g2.fill(new Ellipse2D.Float(cx - 9, y - 9, 18, 18));
                g2.setColor(Tema.BORDA_FORTE);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new Ellipse2D.Float(cx - 8, y - 8, 16, 16));
            }
            String rotulo = (recusado && i == 0) ? "Recusado" : ETAPAS[i];
            g2.setFont(atual || (recusado && i == 0) ? Tema.negrito(Tema.MINIMO + 0.5f) : getFont());
            FontMetrics f = g2.getFontMetrics();
            g2.setColor(corTexto);
            g2.drawString(rotulo, cx - f.stringWidth(rotulo) / 2f, y + 34);
        }
        g2.dispose();
    }
}
