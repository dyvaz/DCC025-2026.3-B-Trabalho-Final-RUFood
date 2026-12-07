/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.base;

import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.visao.componentes.Aquarela;
import br.ufjf.rufood.visao.componentes.Avatar;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Menu lateral: cartão do usuário no topo, itens de navegação e o botão
 * de sair. O item da página aberta fica destacado em uma "folha" clara.
 */
class BarraLateral extends JPanel {

    private final JPanel itens = Ui.coluna();
    private final Map<String, ItemMenu> porId = new HashMap<>();
    private ItemMenu selecionado;
    private final Usuario usuario;
    private final javax.swing.JLabel rotuloNome;

    BarraLateral(Usuario usuario, Runnable aoSair) {
        super(new BorderLayout());
        this.usuario = usuario;
        setBackground(Tema.FUNDO_LATERAL);
        setPreferredSize(new Dimension(252, 10));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDA),
                BorderFactory.createEmptyBorder(22, 14, 18, 14)));

        // cartão do usuário
        JPanel perfil = Ui.painel(new BorderLayout(12, 0));
        perfil.add(new Avatar(usuario.getIniciais(), usuario.getNome(), 44),
                BorderLayout.WEST);
        JPanel nomes = Ui.coluna();
        rotuloNome = Ui.negrito(abreviar(usuario.getNome()), Tema.CORPO, Tema.TEXTO);
        nomes.add(rotuloNome);
        nomes.add(Ui.espacoV(3));
        nomes.add(Ui.esquerda(Ui.texto(usuario.getTipo(), Tema.PEQUENO, Tema.TEXTO_3)));
        perfil.add(nomes, BorderLayout.CENTER);
        perfil.setBorder(BorderFactory.createEmptyBorder(0, 6, 26, 0));

        JPanel topo = Ui.coluna();
        topo.add(Ui.esticar(perfil));
        JPanel rotuloMenu = Ui.painel(new BorderLayout());
        rotuloMenu.add(Ui.negrito("MENU", Tema.MINIMO, Tema.TEXTO_3), BorderLayout.WEST);
        rotuloMenu.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 0));
        topo.add(Ui.esticar(rotuloMenu));
        topo.add(itens);
        add(topo, BorderLayout.NORTH);

        ItemMenu sair = new ItemMenu(Icone.SAIR, "Sair da conta", aoSair);
        add(sair, BorderLayout.SOUTH);
    }

    private static String abreviar(String nome) {
        return nome.length() > 20 ? nome.substring(0, 19) + "…" : nome;
    }

    /** Atualiza o nome exibido depois de uma edição de perfil. */
    void atualizarUsuario() {
        rotuloNome.setText(abreviar(usuario.getNome()));
    }

    void adicionarItem(String id, String icone, String rotulo, Runnable acao) {
        ItemMenu item = new ItemMenu(icone, rotulo, acao);
        porId.put(id, item);
        itens.add(Ui.esticar(item));
        itens.add(Ui.espacoV(4));
    }

    /** Marca o item da página aberta. */
    void selecionar(String id) {
        ItemMenu novo = porId.get(id);
        if (novo == null) {
            return;
        }
        if (selecionado != null) {
            selecionado.setSelecionado(false);
        }
        selecionado = novo;
        novo.setSelecionado(true);
    }

    /** Número exibido ao lado do item (pedidos aguardando ação). */
    void definirContador(String id, int valor) {
        ItemMenu item = porId.get(id);
        if (item != null) {
            item.setContador(valor);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // papel com uma mancha suave de aquarela atrás do nome do usuário
        Graphics2D fundo = (Graphics2D) g.create();
        Aquarela.mancha(fundo, 80, 52, 120, 62, Tema.PIGMENTO_OCRE, 0.55f, 77);
        Aquarela.papel(fundo, new Rectangle(0, 0, getWidth(), getHeight()));
        fundo.dispose();
    }

    /** Item de navegação: ícone, texto e contador opcional. */
    private static class ItemMenu extends JComponent {

        private final String icone;
        private final String rotulo;
        private boolean selecionado;
        private int contador;
        private boolean mouseEmCima;

        ItemMenu(String icone, String rotulo, Runnable acao) {
            this.icone = icone;
            this.rotulo = rotulo;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mouseEmCima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mouseEmCima = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    acao.run();
                }
            });
        }

        void setSelecionado(boolean selecionado) {
            this.selecionado = selecionado;
            repaint();
        }

        void setContador(int contador) {
            this.contador = contador;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(200, 48);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            int w = getWidth();
            int h = getHeight();
            if (selecionado) {
                // item escolhido: "folha" clara com uma marca de cor à esquerda
                g2.setColor(Tema.SUPERFICIE);
                g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 4, 22, 22));
                g2.setColor(Tema.BORDA_FORTE);
                g2.draw(new RoundRectangle2D.Float(0.5f, 2.5f, w - 1, h - 5, 22, 22));
                g2.setColor(Tema.ACENTO);
                g2.fill(new RoundRectangle2D.Float(6, 15, 4, h - 30, 4, 4));
            } else if (mouseEmCima) {
                g2.setColor(Tema.alfa(Tema.TEXTO, 0.05f));
                g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 4, 22, 22));
            }
            Color corIcone = selecionado ? Tema.ACENTO : (mouseEmCima ? Tema.TEXTO_2 : Tema.TEXTO_3);
            Icone.desenhar(g2, icone, 20, (h - 19) / 2f, 19, corIcone);
            g2.setFont(selecionado ? Tema.negrito(Tema.CORPO) : Tema.fonte(Tema.CORPO));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(selecionado || mouseEmCima ? Tema.TEXTO : Tema.TEXTO_2);
            g2.drawString(rotulo, 52, (h - fm.getHeight()) / 2f + fm.getAscent());

            if (contador > 0) {
                String texto = contador > 99 ? "99+" : String.valueOf(contador);
                g2.setFont(Tema.negrito(Tema.MINIMO));
                FontMetrics fc = g2.getFontMetrics();
                float largura = Math.max(22, fc.stringWidth(texto) + 12);
                float x = w - largura - 10;
                g2.setColor(Tema.ACENTO);
                g2.fill(new RoundRectangle2D.Float(x, (h - 22) / 2f, largura, 22, 22, 22));
                g2.setColor(Tema.SUPERFICIE);
                g2.drawString(texto, x + (largura - fc.stringWidth(texto)) / 2f, (h - fc.getHeight()) / 2f + fc.getAscent());
            }
            g2.dispose();
        }
    }
}
