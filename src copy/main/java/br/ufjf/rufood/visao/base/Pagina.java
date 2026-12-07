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

import br.ufjf.rufood.servico.Sistema;
import br.ufjf.rufood.visao.componentes.Acao;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.Dialogos;
import br.ufjf.rufood.visao.componentes.Rolagem;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Página do painel de um perfil (classe abstrata - padrão "template").
 *
 * A TelaUsuario cuida do menu e do cabeçalho; cada página só precisa
 * dizer o seu título e montar o conteúdo no método abstrato montar().
 * O conteúdo fica dentro de uma área de rolagem e é reconstruído sempre que
 * a página é exibida, então os dados mostrados estão sempre atualizados.
 */
public abstract class Pagina extends JPanel {

    protected final TelaUsuario tela;
    private final Rolagem.Conteudo conteudo;
    private final Rolagem rolagem;
    private JComponent lateralAtual;

    protected Pagina(TelaUsuario tela) {
        super(new BorderLayout());
        this.tela = tela;
        setOpaque(false);
        conteudo = new Rolagem.Conteudo(null);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBorder(BorderFactory.createEmptyBorder(6, 36, 40, 36));
        rolagem = new Rolagem(conteudo);
        add(rolagem, BorderLayout.CENTER);
    }

    /** Título exibido no cabeçalho. */
    public abstract String getTitulo();

    /** Subtítulo exibido abaixo do título. */
    public String getSubtitulo() {
        return "";
    }

    /** Monta o conteúdo da página (chamado a cada exibição). */
    protected abstract void montar(JPanel conteudo);

    /** Painel fixo à direita (ex.: carrinho). Por padrão não há. */
    protected JComponent criarLateral() {
        return null;
    }

    /** Reconstrói a página e volta ao topo (ao navegar até ela). */
    public void exibir() {
        reconstruir();
        rolagem.irParaTopo();
    }

    /** Reconstrói sem mexer na rolagem (depois de uma ação). */
    public void recarregar() {
        reconstruir();
        tela.atualizarIndicadores();
    }

    private void reconstruir() {
        conteudo.removeAll();
        montar(conteudo);
        if (lateralAtual != null) {
            remove(lateralAtual);
        }
        lateralAtual = criarLateral();
        if (lateralAtual != null) {
            add(lateralAtual, BorderLayout.EAST);
        }
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------
    // Auxiliares para as subclasses
    // ------------------------------------------------------------------

    protected Cartao cartao(LayoutManager layout) {
        return new Cartao(layout);
    }

    /** Título de seção com texto de apoio opcional e ação à direita. */
    protected JPanel tituloSecao(String titulo, String apoio, JComponent direita) {
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.titulo(titulo, Tema.TITULO_2)));
        if (apoio != null) {
            textos.add(Ui.espacoV(4));
            textos.add(Ui.esquerda(Ui.texto(apoio, Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        }
        JPanel linha = Ui.lados(textos, direita);
        linha.setBorder(BorderFactory.createEmptyBorder(24, 0, 14, 0));
        return Ui.esticar(linha);
    }

    /** Executa uma ação de negócio; em caso de sucesso recarrega a página. */
    protected boolean executar(Acao acao) {
        boolean ok = Dialogos.executar(this, acao);
        if (ok) {
            recarregar();
        }
        return ok;
    }

    protected Sistema sistema() {
        return tela.getSistema();
    }
}
