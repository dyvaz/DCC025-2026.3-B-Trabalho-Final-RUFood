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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.event.ActionEvent;

/**
 * Janela modal desenhada dentro da própria janela principal (overlay).
 *
 * Escurece o fundo e centraliza o conteúdo. Bloqueia cliques no que está
 * atrás, fecha com ESC e mantém o Tab dentro do modal (focus cycle root).
 * Por ser um componente da própria janela, funciona igual no Windows e no
 * Linux, sem depender de transparência de janelas do sistema.
 */
public class Modal extends JComponent {

    private final JLayeredPane camada;
    private final JComponent conteudo;
    private final ComponentAdapter ouvinteTamanho;
    private Runnable aoFechar;
    private boolean fechado;

    private Modal(JLayeredPane camada, JComponent conteudo) {
        this.camada = camada;
        this.conteudo = conteudo;
        setLayout(null);
        add(conteudo);
        setFocusCycleRoot(true);
        setFocusable(true);

        // consome os cliques para não "vazarem" para a tela de trás
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!conteudo.getBounds().contains(e.getPoint())) {
                    fechar();
                }
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fecharModal");
        getActionMap().put("fecharModal", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (camada.getComponentCountInLayer(JLayeredPane.MODAL_LAYER) > 0
                        && camada.getComponentsInLayer(JLayeredPane.MODAL_LAYER)[0] == Modal.this) {
                    fechar();
                }
            }
        });

        ouvinteTamanho = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustar();
            }
        };
    }

    /** Abre um modal com o conteúdo informado (normalmente um PainelModal). */
    public static Modal abrir(Component origem, JComponent conteudo) {
        JRootPane raiz = SwingUtilities.getRootPane(origem);
        Modal modal = new Modal(raiz.getLayeredPane(), conteudo);
        if (conteudo instanceof PainelModal) {
            ((PainelModal) conteudo).setModal(modal);
        }
        modal.mostrar();
        return modal;
    }

    private void mostrar() {
        camada.add(this, JLayeredPane.MODAL_LAYER);
        camada.moveToFront(this);
        camada.addComponentListener(ouvinteTamanho);
        ajustar();
        // foca o primeiro campo de texto do modal (ou o próprio modal)
        SwingUtilities.invokeLater(() -> {
            if (!focarPrimeiroCampo(conteudo)) {
                requestFocusInWindow();
            }
        });
    }

    /** Procura (recursivamente) o primeiro campo de texto e dá foco a ele. */
    private static boolean focarPrimeiroCampo(java.awt.Container container) {
        for (Component filho : container.getComponents()) {
            if (filho instanceof javax.swing.text.JTextComponent && filho.isShowing()) {
                filho.requestFocusInWindow();
                return true;
            }
            if (filho instanceof java.awt.Container && focarPrimeiroCampo((java.awt.Container) filho)) {
                return true;
            }
        }
        return false;
    }

    public void setAoFechar(Runnable aoFechar) {
        this.aoFechar = aoFechar;
    }

    /** Remove o overlay da janela. */
    public void fechar() {
        if (fechado) {
            return;
        }
        fechado = true;
        camada.removeComponentListener(ouvinteTamanho);
        camada.remove(this);
        camada.repaint();
        if (aoFechar != null) {
            aoFechar.run();
        }
    }

    /** Ocupa toda a janela e centraliza o conteúdo. */
    private void ajustar() {
        setBounds(0, 0, camada.getWidth(), camada.getHeight());
        Dimension d = conteudo.getPreferredSize();
        int largura = Math.min(d.width, getWidth() - 40);
        int altura = Math.min(d.height, getHeight() - 40);
        conteudo.setBounds((getWidth() - largura) / 2, (getHeight() - altura) / 2, largura, altura);
        conteudo.revalidate();
        repaint();
    }

    /** Recalcula o tamanho quando o conteúdo do modal muda. */
    public void reajustar() {
        ajustar();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(new Color(58, 46, 40, 110));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
