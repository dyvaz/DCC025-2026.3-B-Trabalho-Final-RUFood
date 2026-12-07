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

import br.ufjf.rufood.util.Formatador;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import javax.swing.JComponent;

/**
 * Gráfico de barras simples (ganhos por dia no extrato do motoboy): uma
 * barra por dia, com o valor em cima e o nome do dia embaixo. A última
 * barra (hoje) fica na cor de destaque.
 */
public class GraficoBarras extends JComponent {

    private final String[] rotulos;
    private final BigDecimal[] valores;

    public GraficoBarras(String[] rotulos, BigDecimal[] valores) {
        this.rotulos = rotulos;
        this.valores = valores;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(400, 190);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        double maior = 1;
        for (BigDecimal v : valores) {
            maior = Math.max(maior, v.doubleValue());
        }
        g2.setFont(Tema.fonte(Tema.MINIMO));
        FontMetrics fm = g2.getFontMetrics();
        float topo = 22;
        float base = h - 26;
        float coluna = w / (float) valores.length;
        float largura = Math.min(46, coluna * 0.55f);

        g2.setColor(Tema.BORDA);
        g2.draw(new Line2D.Float(0, base, w, base));
        for (int i = 0; i < valores.length; i++) {
            float x = i * coluna + (coluna - largura) / 2f;
            float altura = (float) (valores[i].doubleValue() / maior * (base - topo));
            boolean hoje = i == valores.length - 1;
            if (altura > 0) {
                g2.setColor(hoje ? Tema.ACENTO : Tema.alfa(Tema.PIGMENTO_SALVIA, 0.9f));
                g2.fill(new RoundRectangle2D.Float(x, base - altura, largura, altura, 10, 10));
                String texto = Formatador.moeda(valores[i]).replace("R$ ", "");
                g2.setColor(Tema.TEXTO_2);
                g2.drawString(texto, x + (largura - fm.stringWidth(texto)) / 2f, base - altura - 6);
            }
            g2.setColor(hoje ? Tema.TEXTO : Tema.TEXTO_3);
            g2.drawString(rotulos[i], i * coluna + (coluna - fm.stringWidth(rotulos[i])) / 2f, h - 8);
        }
        g2.dispose();
    }
}
