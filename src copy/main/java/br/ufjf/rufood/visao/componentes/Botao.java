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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * Botão do sistema, desenhado sobre o JButton (herança): mantém todo o
 * comportamento de botão (ActionListener, teclado, foco) e troca só a
 * aparência. Botões grandes, com texto claro e ícone, para serem fáceis de
 * achar e de clicar.
 */
public class Botao extends JButton {

    public static final int PRIMARIO = 0;
    public static final int SECUNDARIO = 1;
    public static final int FANTASMA = 2;
    public static final int PERIGO = 3;
    public static final int SUCESSO = 4;
    public static final int SUAVE = 5;

    private final int estilo;
    private final String icone;
    private boolean compacto;

    public Botao(String texto, String icone, int estilo) {
        super(texto);
        this.estilo = estilo;
        this.icone = icone;
        setFont(Tema.negrito(Tema.CORPO));
        setForeground(Tema.TEXTO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true); // o próprio JButton avisa quando o mouse está em cima
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public Botao(String texto, int estilo) {
        this(texto, null, estilo);
    }

    /** Versão menor, para ações dentro de cartões. */
    public Botao compacto() {
        this.compacto = true;
        setFont(Tema.negrito(Tema.PEQUENO));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        FontMetrics fm = getFontMetrics(getFont());
        String texto = getText() == null ? "" : getText();
        int tamanhoIcone = compacto ? 16 : 18;
        int largura = fm.stringWidth(texto) + (compacto ? 28 : 40);
        if (icone != null) {
            largura += tamanhoIcone + (texto.isEmpty() ? 0 : 8);
        }
        if (texto.isEmpty()) {
            largura = compacto ? 36 : 44;
        }
        return new Dimension(largura, compacto ? 36 : 46);
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        // estado do botão vem do modelo do JButton: mouse em cima e pressionado
        float h0 = 0;
        if (isEnabled() && getModel().isRollover()) {
            h0 = getModel().isPressed() ? 1.6f : 1f;
        }
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }

        float raio = compacto ? 18 : 22;
        RoundRectangle2D forma = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, raio, raio);
        Color corTexto = getForeground();

        switch (estilo) {
            case PRIMARIO:
                g2.setColor(Tema.misturar(Tema.ACENTO, Tema.TEXTO, 0.15f * h0));
                g2.fill(forma);
                Aquarela.papel(g2, forma);
                corTexto = Tema.SUPERFICIE;
                break;
            case SECUNDARIO:
                g2.setColor(Tema.misturar(Tema.SUPERFICIE, Tema.SUPERFICIE_3, Math.min(1f, h0)));
                g2.fill(forma);
                g2.setColor(Tema.BORDA_FORTE);
                g2.draw(forma);
                break;
            case FANTASMA:
                g2.setColor(Tema.alfa(Tema.TEXTO, 0.06f * h0));
                g2.fill(forma);
                // se quem criou o botão escolheu uma cor, ela é mantida (ex.: links)
                corTexto = Tema.TEXTO.equals(getForeground()) ? Tema.TEXTO_2 : getForeground();
                break;
            case PERIGO:
                pintarTingido(g2, forma, Tema.PERIGO, h0);
                corTexto = Tema.PERIGO;
                break;
            case SUCESSO:
                pintarTingido(g2, forma, Tema.SUCESSO, h0);
                corTexto = Tema.SUCESSO;
                break;
            default: // SUAVE: tom claro da cor de destaque
                pintarTingido(g2, forma, Tema.ACENTO, h0);
                corTexto = Tema.ACENTO;
        }

        // contorno de foco para quem usa o teclado (Tab)
        if (isFocusOwner() && isEnabled()) {
            g2.setColor(Tema.alfa(Tema.ACENTO, 0.5f));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, raio, raio));
        }
        pintarConteudo(g2, corTexto, w, h);
        g2.dispose();
    }

    private void pintarTingido(Graphics2D g2, RoundRectangle2D forma, Color cor, float h0) {
        g2.setColor(Tema.alfa(cor, 0.10f + 0.08f * h0));
        g2.fill(forma);
        g2.setColor(Tema.alfa(cor, 0.30f));
        g2.draw(forma);
    }

    /** Ícone + texto centralizados. */
    private void pintarConteudo(Graphics2D g2, Color cor, int w, int h) {
        String texto = getText() == null ? "" : getText();
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tamanhoIcone = compacto ? 16 : 18;
        int larguraTotal = fm.stringWidth(texto) + (icone != null ? tamanhoIcone + (texto.isEmpty() ? 0 : 8) : 0);
        float x = (w - larguraTotal) / 2f;
        if (icone != null) {
            Icone.desenhar(g2, icone, x, (h - tamanhoIcone) / 2f, tamanhoIcone, cor);
            x += tamanhoIcone + 8;
        }
        g2.setColor(cor);
        g2.drawString(texto, x, (h - fm.getHeight()) / 2f + fm.getAscent());
    }
}
