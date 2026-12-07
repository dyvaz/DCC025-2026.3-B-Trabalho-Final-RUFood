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

import br.ufjf.rufood.util.Formatador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Fábrica de pequenos elementos de interface repetidos em todas as telas
 * (textos, espaçamentos, painéis transparentes). Evita repetir as mesmas
 * cinco linhas de configuração em cada lugar.
 */
public final class Ui {

    private Ui() {
        // classe utilitária
    }

    // ---------------- Textos ----------------

    public static JLabel texto(String texto, float tamanho, Color cor) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.fonte(tamanho));
        rotulo.setForeground(cor);
        return rotulo;
    }

    public static JLabel negrito(String texto, float tamanho, Color cor) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.negrito(tamanho));
        rotulo.setForeground(cor);
        return rotulo;
    }

    /** Título com a fonte serifada do tema. */
    public static JLabel titulo(String texto, float tamanho) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.titulo(tamanho));
        rotulo.setForeground(Tema.TEXTO);
        return rotulo;
    }

    /** Texto com ícone à esquerda. */
    public static JLabel comIcone(String texto, String icone, float tamanho, Color cor) {
        JLabel rotulo = texto(texto, tamanho, cor);
        rotulo.setIcon(new Icone(icone, Math.round(tamanho + 3), cor));
        rotulo.setIconTextGap(6);
        return rotulo;
    }

    /**
     * Parágrafo que quebra linha automaticamente dentro da largura informada.
     * O HTML do Swing converte "px" do CSS multiplicando por 96/72 (= 1,33),
     * por isso a largura é convertida antes para dar exatamente o valor pedido.
     */
    public static JLabel paragrafo(String texto, int largura, float tamanho, Color cor) {
        int larguraCss = Math.round(largura * 72f / 96f);
        JLabel rotulo = new JLabel("<html><div style='width:" + larguraCss + "px'>" + escaparHtml(texto) + "</div></html>");
        rotulo.setFont(Tema.fonte(tamanho));
        rotulo.setForeground(cor);
        return rotulo;
    }

    /** Evita que caracteres como "<" digitados pelo usuário sejam interpretados como HTML. */
    public static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    /** Nota média com estrela: "4,8 (12)" ou "Novo" se ainda não há avaliações. */
    public static JLabel nota(double media, int quantidade, float tamanho) {
        String texto = quantidade == 0 ? "Novo" : Formatador.umaCasa(media) + "  (" + quantidade + ")";
        JLabel rotulo = negrito(texto, tamanho, quantidade == 0 ? Tema.TEXTO_2 : Tema.TEXTO);
        rotulo.setIcon(new Icone(Icone.ESTRELA, Math.round(tamanho + 2), Tema.ALERTA));
        rotulo.setIconTextGap(5);
        return rotulo;
    }

    /** Linha divisória horizontal de 1 pixel. */
    public static JComponent separador() {
        JComponent linha = new JComponent() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(Tema.BORDA);
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        linha.setPreferredSize(new Dimension(10, 9));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        return linha;
    }

    // ---------------- Painéis ----------------

    /** Painel sem fundo (deixa ver o que está atrás). */
    public static JPanel painel(LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }

    /** Coluna: empilha os componentes de cima para baixo. */
    public static JPanel coluna() {
        JPanel painel = painel(null);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        return painel;
    }

    /** Linha: coloca os componentes lado a lado. */
    public static JPanel linha() {
        JPanel painel = painel(null);
        painel.setLayout(new BoxLayout(painel, BoxLayout.X_AXIS));
        return painel;
    }

    /** Linha com espaço fixo entre os itens (FlowLayout alinhado à esquerda). */
    public static JPanel fluxo(int espaco) {
        return painel(new FlowLayout(FlowLayout.LEFT, espaco, 0));
    }

    /** Linha com o primeiro componente à esquerda e o segundo à direita. */
    public static JPanel lados(Component esquerda, Component direita) {
        JPanel painel = painel(new BorderLayout(12, 0));
        if (esquerda != null) {
            painel.add(esquerda, BorderLayout.CENTER);
        }
        if (direita != null) {
            painel.add(direita, BorderLayout.EAST);
        }
        return painel;
    }

    /** Envolve o componente em um painel de largura fixa (a altura acompanha o conteúdo). */
    public static JPanel larguraFixa(JComponent componente, int largura) {
        JPanel painel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(largura, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        painel.setOpaque(false);
        painel.add(componente, BorderLayout.CENTER);
        return painel;
    }

    /**
     * Centraliza o componente na área disponível (horizontal e vertical),
     * usando BoxLayout com "molas" (glue) dos dois lados.
     */
    public static JPanel centralizar(JComponent componente) {
        JPanel linha = linha();
        componente.setAlignmentY(Component.CENTER_ALIGNMENT);
        linha.add(Box.createHorizontalGlue());
        linha.add(componente);
        linha.add(Box.createHorizontalGlue());
        return linha;
    }

    /** Adiciona margem interna a um componente. */
    public static <C extends JComponent> C margem(C componente, int cima, int esquerda, int baixo, int direita) {
        componente.setBorder(BorderFactory.createEmptyBorder(cima, esquerda, baixo, direita));
        return componente;
    }

    // ---------------- Espaçamentos ----------------

    public static Component espacoV(int altura) {
        return Box.createRigidArea(new Dimension(0, altura));
    }

    public static Component espacoH(int largura) {
        return Box.createRigidArea(new Dimension(largura, 0));
    }

    public static Component empurrar() {
        return Box.createHorizontalGlue();
    }

    /**
     * Dentro de uma coluna (BoxLayout), faz o componente ocupar toda a
     * largura sem esticar na altura, e alinha à esquerda.
     */
    public static <C extends JComponent> C esticar(C componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension preferido = componente.getPreferredSize();
        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferido.height));
        return componente;
    }

    /** Alinha à esquerda dentro de uma coluna, mantendo o tamanho preferido. */
    public static <C extends JComponent> C esquerda(C componente) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        // rótulos já limitam o tamanho máximo ao preferido (e o texto pode mudar depois)
        if (!(componente instanceof JLabel)) {
            componente.setMaximumSize(componente.getPreferredSize());
        }
        return componente;
    }
}
