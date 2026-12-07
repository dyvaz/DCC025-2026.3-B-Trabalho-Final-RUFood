/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.acesso;

import br.ufjf.rufood.visao.JanelaPrincipal;
import br.ufjf.rufood.visao.componentes.IlustracaoAquarela;
import br.ufjf.rufood.visao.componentes.PainelTroca;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Tela de acesso: à esquerda a ilustração em aquarela com o nome do app;
 * à direita o formulário, que alterna entre "Entrar" e "Criar conta".
 */
public class TelaAcesso extends JPanel {

    private final JanelaPrincipal janela;
    private final PainelTroca formulario = new PainelTroca();

    public TelaAcesso(JanelaPrincipal janela) {
        super(new BorderLayout());
        this.janela = janela;
        setBackground(Tema.FUNDO);
        add(criarApresentacao(), BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Tema.SUPERFICIE);
        lateral.setPreferredSize(new Dimension(500, 10));
        lateral.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDA));
        lateral.add(formulario, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);

        mostrarLogin();
    }

    void mostrarLogin() {
        formulario.trocar(new PainelLogin(this));
    }

    void mostrarCadastro() {
        formulario.trocar(new PainelCadastro(this));
    }

    JanelaPrincipal getJanela() {
        return janela;
    }

    /** Lado esquerdo: pintura + nome e uma frase curta. */
    private JPanel criarApresentacao() {
        IlustracaoAquarela arte = new IlustracaoAquarela(new BorderLayout());
        arte.setBorder(BorderFactory.createEmptyBorder(40, 60, 56, 60));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.titulo("RUFood", 56f)));
        textos.add(Ui.espacoV(10));
        textos.add(Ui.esquerda(Ui.paragrafo("Pizza, sushi, hambúrguer e muito mais: peça dos restaurantes da "
                + "cidade e receba quentinho em casa.", 480, Tema.TITULO_3 + 1, Tema.TEXTO_2)));
        arte.add(textos, BorderLayout.SOUTH);
        return arte;
    }
}
