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
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

/**
 * Campo de texto com cantos arredondados, ícone opcional, texto de exemplo
 * (placeholder) e borda que acende com a cor do acento ao receber o foco.
 */
public class CampoTexto extends JTextField implements CampoComErro {

    private final String placeholder;
    private final String icone;
    private boolean erro;

    public CampoTexto(String placeholder, String icone) {
        this.placeholder = placeholder;
        this.icone = icone;
        PintorCampo.configurar(this);
        setBorder(BorderFactory.createEmptyBorder(0, icone != null ? 44 : 16, 0, 16));
    }

    public CampoTexto(String placeholder) {
        this(placeholder, null);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Math.max(120, super.getPreferredSize().width), PintorCampo.ALTURA);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, PintorCampo.ALTURA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        PintorCampo.pintarFundo(g2, this, erro, icone);
        PintorCampo.pintarPlaceholder(g2, this, placeholder);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public void setErro(boolean temErro) {
        erro = temErro;
        repaint();
    }

    @Override
    public String getTexto() {
        return getText();
    }

    @Override
    public void setTexto(String texto) {
        setText(texto);
    }
}
