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

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Mensagem para listas vazias ("Nenhum pedido ainda"): ícone sobre uma
 * mancha de aquarela, explicação curta e, se fizer sentido, um botão com
 * o próximo passo.
 */
public class EstadoVazio extends JPanel {

    public EstadoVazio(String icone, String titulo, String descricao, Botao acao) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(34, 20, 34, 20));

        JComponent simbolo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Aquarela.mancha(g2, 40, 40, 36, Tema.PIGMENTO_OCRE, 1f, icone.hashCode());
                Icone.desenhar(g2, icone, 24, 24, 32, Tema.TEXTO_2);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(80, 80);
        simbolo.setPreferredSize(d);
        simbolo.setMaximumSize(d);
        simbolo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(simbolo);
        add(Ui.espacoV(14));

        JLabel rotuloTitulo = Ui.titulo(titulo, Tema.TITULO_3 + 2);
        rotuloTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(rotuloTitulo);
        add(Ui.espacoV(6));
        JLabel rotuloDescricao = Ui.paragrafo(descricao, 380, Tema.CORPO - 0.5f, Tema.TEXTO_2);
        rotuloDescricao.setHorizontalAlignment(SwingConstants.CENTER);
        rotuloDescricao.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(rotuloDescricao);
        if (acao != null) {
            add(Ui.espacoV(18));
            acao.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(acao);
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
