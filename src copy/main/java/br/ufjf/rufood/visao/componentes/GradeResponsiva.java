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

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Grade de cartões que ajusta o número de colunas à largura da janela
 * (layout responsivo): com a janela maximizada cabem 4 cartões por linha,
 * em uma janela menor, 2 ou 3. Usa um GridLayout cujo número de colunas é
 * recalculado sempre que o painel muda de tamanho.
 */
public class GradeResponsiva extends JPanel {

    private final GridLayout grade;
    private final int larguraMinima;
    private final int espaco;
    private final int maximoColunas;

    public GradeResponsiva(int larguraMinima, int espaco, int maximoColunas) {
        this.grade = new GridLayout(0, 1, espaco, espaco);
        this.larguraMinima = larguraMinima;
        this.espaco = espaco;
        this.maximoColunas = maximoColunas;
        setLayout(grade);
        setOpaque(false);
    }

    /** Recalcula as colunas; devolve true se o número mudou. */
    private boolean ajustarColunas(int largura) {
        if (largura <= 0) {
            return false;
        }
        int colunas = Math.max(1, Math.min(maximoColunas, (largura + espaco) / (larguraMinima + espaco)));
        if (colunas != grade.getColumns()) {
            grade.setColumns(colunas);
            return true;
        }
        return false;
    }

    @Override
    public Dimension getPreferredSize() {
        int largura = getWidth();
        if (largura <= 0) {
            // ainda não foi posicionada: estima pela largura do primeiro "ancestral" já medido
            Container c = getParent();
            int descontos = 0;
            while (c != null && c.getWidth() <= 0) {
                descontos += c.getInsets().left + c.getInsets().right;
                c = c.getParent();
            }
            if (c != null) {
                largura = c.getWidth() - c.getInsets().left - c.getInsets().right - descontos;
            }
        }
        ajustarColunas(largura);
        return super.getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    public void doLayout() {
        if (ajustarColunas(getWidth())) {
            // a altura preferida mudou: invalida toda a hierarquia e recalcula
            SwingUtilities.invokeLater(() -> {
                for (Container c = this; c != null; c = c.getParent()) {
                    c.invalidate();
                }
                Container raiz = SwingUtilities.getRootPane(this);
                if (raiz != null) {
                    raiz.validate();
                    raiz.repaint();
                }
            });
        }
        super.doLayout();
    }
}
