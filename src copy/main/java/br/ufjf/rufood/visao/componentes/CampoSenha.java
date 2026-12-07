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

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPasswordField;

/**
 * Campo de senha com o mesmo visual do CampoTexto e um botão de "olho"
 * para mostrar/esconder o que foi digitado.
 */
public class CampoSenha extends JPasswordField implements CampoComErro {

    private static final char MASCARA = '•';

    private final String placeholder;
    private boolean erro;
    private final JLabel olho = new JLabel();
    private boolean visivel;

    public CampoSenha(String placeholder) {
        this.placeholder = placeholder;
        PintorCampo.configurar(this);
        setEchoChar(MASCARA);
        setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 46));
        setLayout(new BorderLayout());

        // botão de olho dentro do campo, à direita
        olho.setIcon(new Icone(Icone.OLHO, 18, Tema.TEXTO_3));
        olho.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        olho.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        olho.setToolTipText("Mostrar/ocultar senha");
        olho.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                alternarVisibilidade();
            }
        });
        add(olho, BorderLayout.EAST);

    }

    private void alternarVisibilidade() {
        visivel = !visivel;
        setEchoChar(visivel ? (char) 0 : MASCARA);
        olho.setIcon(new Icone(visivel ? Icone.OLHO_FECHADO : Icone.OLHO, 18,
                visivel ? Tema.acento() : Tema.TEXTO_3));
        requestFocusInWindow();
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
        PintorCampo.pintarFundo(g2, this, erro, Icone.CADEADO);
        PintorCampo.pintarPlaceholder(g2, this, placeholder);
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public void setErro(boolean temErro) {
        erro = temErro;
        repaint();
    }

    /** Texto digitado (o JPasswordField guarda em char[] por segurança). */
    @Override
    public String getTexto() {
        return new String(getPassword());
    }

    @Override
    public void setTexto(String texto) {
        setText(texto);
    }
}
