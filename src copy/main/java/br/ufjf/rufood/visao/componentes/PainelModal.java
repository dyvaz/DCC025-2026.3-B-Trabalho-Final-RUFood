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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Cartão padrão dos modais: cabeçalho com ícone, título e botão de fechar,
 * corpo livre e rodapé com os botões de ação alinhados à direita.
 */
public class PainelModal extends JPanel {

    private final int largura;
    private final JPanel rodape;
    private final JPanel corpo;
    private Modal modal;

    public PainelModal(String titulo, String subtitulo, String icone, Color corIcone, int largura) {
        super(new BorderLayout(0, 20));
        this.largura = largura;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));

        // cabeçalho
        JPanel cabecalho = Ui.painel(new BorderLayout(14, 0));
        if (icone != null) {
            JLabel chip = new JLabel(new Icone(icone, 22, corIcone)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    Tema.suavizar(g2);
                    g2.setColor(Tema.alfa(corIcone, 0.15f));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            chip.setPreferredSize(new Dimension(46, 46));
            chip.setHorizontalAlignment(JLabel.CENTER);
            cabecalho.add(chip, BorderLayout.WEST);
        }
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.titulo(titulo, Tema.TITULO_2)));
        if (subtitulo != null) {
            textos.add(Ui.espacoV(4));
            textos.add(Ui.esquerda(Ui.paragrafo(subtitulo, largura - 190, Tema.PEQUENO + 0.5f, Tema.TEXTO_2)));
        }
        cabecalho.add(textos, BorderLayout.CENTER);
        Botao fechar = new Botao("", Icone.X, Botao.FANTASMA).compacto();
        fechar.setToolTipText("Fechar (Esc)");
        fechar.addActionListener(e -> fechar());
        JPanel areaFechar = Ui.painel(new BorderLayout());
        areaFechar.add(fechar, BorderLayout.NORTH);
        cabecalho.add(areaFechar, BorderLayout.EAST);
        add(cabecalho, BorderLayout.NORTH);

        corpo = Ui.painel(new BorderLayout());
        add(corpo, BorderLayout.CENTER);

        rodape = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        add(rodape, BorderLayout.SOUTH);
    }

    public void setCorpo(JComponent componente) {
        corpo.removeAll();
        corpo.add(componente, BorderLayout.CENTER);
        corpo.revalidate();
        if (modal != null) {
            modal.reajustar();
        }
    }

    public Botao adicionarBotao(String texto, String icone, int estilo) {
        Botao botao = new Botao(texto, icone, estilo);
        rodape.add(botao);
        return botao;
    }

    /** Botão "Cancelar" que apenas fecha o modal. */
    public Botao adicionarCancelar() {
        Botao botao = adicionarBotao("Cancelar", null, Botao.FANTASMA);
        botao.addActionListener(e -> fechar());
        return botao;
    }

    void setModal(Modal modal) {
        this.modal = modal;
    }

    public void fechar() {
        if (modal != null) {
            modal.fechar();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(largura, d.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 32, 32);
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(forma);
        Aquarela.papel(g2, forma);
        g2.setColor(Tema.BORDA_FORTE);
        g2.draw(forma);
        g2.dispose();
    }
}
