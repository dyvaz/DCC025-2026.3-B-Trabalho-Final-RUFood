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
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Agrupa rótulo + campo + mensagem de erro. Quando a validação falha, o
 * campo fica vermelho e a mensagem aparece logo abaixo dele.
 */
public class CampoFormulario extends JPanel {

    private final JLabel rotulo;
    private final JComponent campo;
    private final JLabel mensagem;

    /** @param campo um CampoTexto ou CampoSenha */
    public CampoFormulario(String titulo, JComponent campo) {
        super(new BorderLayout(0, 7));
        setOpaque(false);
        this.campo = campo;
        rotulo = Ui.negrito(titulo, Tema.PEQUENO, Tema.TEXTO_2);
        mensagem = Ui.texto(" ", Tema.MINIMO + 0.5f, Tema.PERIGO);
        mensagem.setIcon(new Icone(Icone.ALERTA, 13, Tema.PERIGO));
        mensagem.setIconTextGap(5);
        mensagem.setVerticalTextPosition(JLabel.TOP);
        mensagem.setVerticalAlignment(JLabel.TOP);
        mensagem.setVisible(false);
        add(rotulo, BorderLayout.NORTH);
        // o campo fica sempre no topo com altura fixa; a mensagem de erro vem logo abaixo
        JPanel corpo = new JPanel(new BorderLayout(0, 6));
        corpo.setOpaque(false);
        corpo.add(campo, BorderLayout.NORTH);
        corpo.add(mensagem, BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        // ao digitar de novo, o erro some
        campo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                limparErro();
            }
        });
    }

    /** Atalho: cria o grupo já com um CampoTexto. */
    public static CampoFormulario texto(String titulo, String placeholder, String icone) {
        return new CampoFormulario(titulo, new CampoTexto(placeholder, icone));
    }

    public String getTexto() {
        return ((CampoComErro) campo).getTexto();
    }

    public void setTexto(String texto) {
        ((CampoComErro) campo).setTexto(texto);
    }

    public JComponent getCampo() {
        return campo;
    }

    public void mostrarErro(String texto) {
        ((CampoComErro) campo).setErro(true);
        // quebra a mensagem na largura do campo para não ser cortada
        int largura = Math.max(120, campo.getWidth() - 24);
        mensagem.setText("<html><div style='width:" + Math.round(largura * 72f / 96f) + "px'>"
                + Ui.escaparHtml(texto) + "</div></html>");
        mensagem.setVisible(true);
        revalidate();
        reajustarModal();
    }

    public void limparErro() {
        if (mensagem.isVisible()) {
            ((CampoComErro) campo).setErro(false);
            mensagem.setVisible(false);
            revalidate();
            reajustarModal();
        }
    }

    /** Se o campo estiver dentro de um modal, o modal cresce/encolhe junto com a mensagem. */
    private void reajustarModal() {
        javax.swing.SwingUtilities.invokeLater(() -> {
            java.awt.Container modal = javax.swing.SwingUtilities.getAncestorOfClass(Modal.class, this);
            if (modal != null) {
                ((Modal) modal).reajustar();
            }
        });
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
