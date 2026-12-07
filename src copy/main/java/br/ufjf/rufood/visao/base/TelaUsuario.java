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
import br.ufjf.rufood.servico.Sistema;
import br.ufjf.rufood.visao.JanelaPrincipal;
import br.ufjf.rufood.visao.componentes.Aquarela;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.PainelTroca;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Estrutura comum às telas dos três perfis (classe abstrata):
 * menu lateral à esquerda, cabeçalho com título e ações, e a área central
 * onde as páginas são trocadas.
 *
 * TelaCliente, TelaRestaurante e TelaMotoboy herdam desta classe e apenas
 * registram as suas páginas e os contadores de pendências do menu.
 */
public abstract class TelaUsuario extends JPanel {

    protected final JanelaPrincipal janela;
    private final Usuario usuario;
    private final BarraLateral barra;
    private final PainelTroca area = new PainelTroca();
    private final Map<String, Pagina> paginas = new HashMap<>();
    private final JLabel titulo = Ui.titulo("", Tema.TITULO_1 + 2);
    private final JLabel subtitulo = Ui.texto("", Tema.CORPO, Tema.TEXTO_2);
    private final JPanel areaVoltar = Ui.painel(new BorderLayout());
    protected final JPanel acoesCabecalho = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    private String idAtual;
    private Pagina paginaAtual;

    protected TelaUsuario(JanelaPrincipal janela, Usuario usuario) {
        super(new BorderLayout());
        this.janela = janela;
        this.usuario = usuario;
        setBackground(Tema.FUNDO);

        barra = new BarraLateral(usuario, janela::sair);
        add(barra, BorderLayout.WEST);

        JPanel centro = Ui.painel(new BorderLayout());
        JPanel cabecalho = Ui.painel(new BorderLayout(16, 0));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(28, 36, 14, 36));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(titulo));
        textos.add(Ui.espacoV(4));
        textos.add(Ui.esquerda(subtitulo));
        cabecalho.add(areaVoltar, BorderLayout.WEST);
        cabecalho.add(textos, BorderLayout.CENTER);
        cabecalho.add(acoesCabecalho, BorderLayout.EAST);
        centro.add(cabecalho, BorderLayout.NORTH);
        centro.add(area, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    /** Fundo de papel com duas manchas de aquarela bem suaves nos cantos. */
    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        Aquarela.mancha(g2, w - 90, 30, 230, 120, Tema.PIGMENTO_SALVIA, 0.35f, 5);
        Aquarela.mancha(g2, w - 40, h - 20, 200, 140, Tema.PIGMENTO_ROSA, 0.25f, 6);
        Aquarela.papel(g2, new java.awt.Rectangle(0, 0, w, h));
        g2.dispose();
    }

    /** Registra uma página e o seu item no menu lateral. */
    protected void registrar(String id, String icone, String rotulo, Pagina pagina) {
        paginas.put(id, pagina);
        barra.adicionarItem(id, icone, rotulo, () -> navegar(id));
    }

    /** Vai para uma página do menu. */
    public void navegar(String id) {
        Pagina pagina = paginas.get(id);
        if (pagina == null) {
            return;
        }
        idAtual = id;
        barra.selecionar(id);
        areaVoltar.removeAll();
        mostrar(pagina);
    }

    /**
     * Abre uma página que não está no menu (ex.: cardápio de um
     * restaurante). O cabeçalho ganha um botão de voltar.
     */
    public void abrirSubpagina(Pagina pagina) {
        areaVoltar.removeAll();
        Botao voltar = new Botao("", Icone.SETA_ESQUERDA, Botao.SECUNDARIO);
        voltar.setToolTipText("Voltar");
        String destino = idAtual;
        voltar.addActionListener(e -> navegar(destino));
        areaVoltar.add(voltar, BorderLayout.CENTER);
        mostrar(pagina);
    }

    private void mostrar(Pagina pagina) {
        paginaAtual = pagina;
        pagina.exibir();
        titulo.setText(pagina.getTitulo());
        subtitulo.setText(pagina.getSubtitulo());
        area.trocar(pagina);
        atualizarIndicadores();
        revalidate();
        repaint();
    }

    /** Recarrega a página atual (ex.: depois de mudar algo no cabeçalho). */
    public void recarregarPaginaAtual() {
        if (paginaAtual != null) {
            paginaAtual.recarregar();
            subtitulo.setText(paginaAtual.getSubtitulo());
        }
    }

    /**
     * Atualiza contadores do menu e ações do cabeçalho. Cada perfil sabe
     * o que contar (pedidos novos, entregas pendentes...).
     */
    public abstract void atualizarIndicadores();

    /** Reflete no menu lateral uma alteração de nome feita no perfil. */
    public void atualizarDadosUsuario() {
        barra.atualizarUsuario();
    }

    protected void definirContador(String id, int valor) {
        barra.definirContador(id, valor);
    }

    public Sistema getSistema() {
        return janela.getSistema();
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public JanelaPrincipal getJanela() {
        return janela;
    }
}
