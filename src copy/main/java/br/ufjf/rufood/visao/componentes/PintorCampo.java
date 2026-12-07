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
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.text.JTextComponent;

/**
 * Desenha o fundo, a borda, o ícone e o texto de exemplo (placeholder)
 * dos campos de texto. CampoTexto e CampoSenha herdam de classes Swing
 * diferentes (JTextField e JPasswordField), então em vez de herança usamos
 * composição/delegação: os dois chamam este mesmo pintor.
 */
final class PintorCampo {

    static final int ALTURA = 48;

    private PintorCampo() {
    }

    static void pintarFundo(Graphics2D g2, JTextComponent campo, boolean comErro, String icone) {
        Tema.suavizar(g2);
        float foco = campo.isFocusOwner() ? 1f : 0f;
        float erro = comErro ? 1f : 0f;
        int w = campo.getWidth();
        int h = campo.getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 24, 24);

        g2.setColor(Tema.SUPERFICIE);
        g2.fill(forma);

        Color borda = Tema.misturar(Tema.BORDA_FORTE, Tema.acento(), foco);
        borda = Tema.misturar(borda, Tema.PERIGO, erro);
        g2.setColor(borda);
        g2.setStroke(new BasicStroke(1.2f + 0.3f * foco));
        g2.draw(forma);

        if (icone != null) {
            Color corIcone = Tema.misturar(Tema.TEXTO_3, Tema.acento(), foco);
            corIcone = Tema.misturar(corIcone, Tema.PERIGO, erro);
            Icone.desenhar(g2, icone, 15, (h - 18) / 2f, 18, corIcone);
        }
    }

    static void pintarPlaceholder(Graphics2D g2, JTextComponent campo, String placeholder) {
        if (placeholder == null || campo.getDocument().getLength() > 0) {
            return;
        }
        Tema.suavizar(g2);
        Insets insets = campo.getInsets();
        g2.setFont(campo.getFont());
        g2.setColor(Tema.TEXTO_3);
        FontMetrics fm = g2.getFontMetrics();
        int y = (campo.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(placeholder, insets.left, y);
    }

    /** Configuração comum de cores, fonte e cursor de texto. */
    static void configurar(JTextComponent campo) {
        campo.setOpaque(false);
        campo.setFont(Tema.fonte(Tema.CORPO));
        campo.setForeground(Tema.TEXTO);
        campo.setCaretColor(Tema.acento());
        campo.setSelectionColor(Tema.alfa(Tema.acento(), 0.25f));
        campo.setSelectedTextColor(Tema.TEXTO);
        campo.setDisabledTextColor(Tema.TEXTO_3);
        // a borda muda de cor com o foco: basta redesenhar quando ele muda
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
    }
}
