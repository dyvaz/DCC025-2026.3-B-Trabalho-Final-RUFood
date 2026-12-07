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
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Notificação flutuante (toast) no canto superior direito da janela.
 * Aparece, fica alguns segundos e some sozinha; clicar nela fecha na hora.
 * Várias notificações ficam empilhadas uma embaixo da outra.
 *
 * Fica na camada POPUP do JLayeredPane, acima de todo o conteúdo.
 */
public class Notificacao extends JComponent {

    private static final int LARGURA = 370;
    private static final int DURACAO = 4200;
    private static final List<Notificacao> ATIVAS = new ArrayList<>();

    private final String titulo;
    private final List<String> linhas;
    private final Color cor;
    private final String icone;
    private final JLayeredPane camada;
    private Timer relogio;

    private Notificacao(JLayeredPane camada, String titulo, String mensagem, Color cor, String icone) {
        this.camada = camada;
        this.titulo = titulo;
        this.cor = cor;
        this.icone = icone;
        setFont(Tema.fonte(Tema.PEQUENO + 0.5f));
        this.linhas = quebrar(mensagem, getFontMetrics(getFont()), LARGURA - 86);
        setSize(LARGURA, 58 + linhas.size() * 18);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                sair();
            }
        });
    }

    // ---------------- Atalhos ----------------

    public static void sucesso(Component origem, String mensagem) {
        mostrar(origem, "Tudo certo", mensagem, Tema.SUCESSO, Icone.CHECK);
    }

    public static void erro(Component origem, String mensagem) {
        mostrar(origem, "Não foi possível concluir", mensagem, Tema.PERIGO, Icone.ALERTA);
    }

    public static void info(Component origem, String titulo, String mensagem) {
        mostrar(origem, titulo, mensagem, Tema.INFO, Icone.INFO);
    }

    public static void mostrar(Component origem, String titulo, String mensagem, Color cor, String icone) {
        JRootPane raiz = origem == null ? null : SwingUtilities.getRootPane(origem);
        if (raiz == null) {
            return;
        }
        Notificacao n = new Notificacao(raiz.getLayeredPane(), titulo, mensagem, cor, icone);
        n.entrar();
    }

    // ---------------- Ciclo de vida ----------------

    private void entrar() {
        camada.add(this, JLayeredPane.POPUP_LAYER);
        ATIVAS.add(this);
        reposicionar();
        // um único Timer do Swing, que dispara uma vez só depois do tempo de exibição
        relogio = new Timer(DURACAO, e -> sair());
        relogio.setRepeats(false);
        relogio.start();
    }

    private void sair() {
        if (!ATIVAS.contains(this)) {
            return;
        }
        relogio.stop();
        camada.remove(this);
        camada.repaint();
        ATIVAS.remove(this);
        reposicionar();
    }

    /** Empilha as notificações ativas a partir do topo da janela. */
    private static void reposicionar() {
        int y = 22;
        for (Notificacao n : ATIVAS) {
            n.setLocation(n.camada.getWidth() - LARGURA - 22, y);
            y += n.getHeight() + 10;
        }
    }

    // ---------------- Desenho ----------------

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(90, 70, 50, 40));
        g2.fill(new RoundRectangle2D.Float(2, 4, w - 4, h - 4, 30, 30));
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, w - 1, h - 3, 28, 28);
        g2.setColor(Tema.SUPERFICIE);
        g2.fill(forma);
        Aquarela.papel(g2, forma);
        g2.setColor(Tema.alfa(cor, 0.35f));
        g2.draw(forma);

        // ícone em círculo tingido
        g2.setColor(Tema.alfa(cor, 0.16f));
        g2.fill(new Ellipse2D.Float(16, 16, 38, 38));
        Icone.desenhar(g2, icone, 25, 25, 20, cor);

        g2.setFont(Tema.negrito(Tema.CORPO));
        g2.setColor(Tema.TEXTO);
        g2.drawString(titulo, 68, 32);
        g2.setFont(getFont());
        g2.setColor(Tema.TEXTO_2);
        int y = 52;
        for (String linha : linhas) {
            g2.drawString(linha, 68, y);
            y += 18;
        }
        g2.dispose();
    }

    /** Quebra o texto em linhas que cabem na largura (no máximo 4). */
    private static List<String> quebrar(String texto, FontMetrics fm, int largura) {
        List<String> linhas = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (String palavra : texto.split(" ")) {
            String teste = atual.length() == 0 ? palavra : atual + " " + palavra;
            if (fm.stringWidth(teste) > largura && atual.length() > 0) {
                linhas.add(atual.toString());
                atual = new StringBuilder(palavra);
            } else {
                atual = new StringBuilder(teste);
            }
        }
        if (atual.length() > 0) {
            linhas.add(atual.toString());
        }
        while (linhas.size() > 4) {
            linhas.remove(linhas.size() - 1);
        }
        return linhas;
    }
}
