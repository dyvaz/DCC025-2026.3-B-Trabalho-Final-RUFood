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
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Container que mostra um conteúdo por vez: ao trocar, o antigo sai e o
 * novo entra no lugar (login → tela do perfil, uma página → outra).
 */
public class PainelTroca extends JPanel {

    public PainelTroca() {
        super(new BorderLayout());
        setOpaque(false);
    }

    /** Substitui o conteúdo atual pelo novo. */
    public void trocar(JComponent novo) {
        removeAll();
        add(novo, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
