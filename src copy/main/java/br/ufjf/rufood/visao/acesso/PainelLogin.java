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

import br.ufjf.rufood.excecao.AutenticacaoException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.CampoSenha;
import br.ufjf.rufood.visao.componentes.CampoTexto;
import br.ufjf.rufood.visao.componentes.Chip;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Logo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JPanel;

/**
 * Formulário de entrada por e-mail e senha. O perfil (Cliente, Restaurante
 * ou Motoboy) é descoberto pelo próprio sistema a partir da conta.
 */
class PainelLogin extends JPanel {

    private final TelaAcesso tela;
    private final CampoFormulario email = CampoFormulario.texto("E-mail", "voce@email.com", Icone.EMAIL);
    private final CampoFormulario senha = new CampoFormulario("Senha", new CampoSenha("Sua senha"));

    PainelLogin(TelaAcesso tela) {
        super(new BorderLayout());
        this.tela = tela;
        setOpaque(false);

        JPanel coluna = Ui.coluna();
        coluna.add(Ui.esquerda(new Logo(44, false)));
        coluna.add(Ui.espacoV(18));
        coluna.add(Ui.esquerda(Ui.titulo("Entrar", Tema.TITULO_1 + 4)));
        coluna.add(Ui.espacoV(8));
        coluna.add(Ui.esquerda(Ui.texto("Use o e-mail e a senha da sua conta.", Tema.CORPO, Tema.TEXTO_2)));
        coluna.add(Ui.espacoV(28));
        coluna.add(Ui.esticar(email));
        coluna.add(Ui.esticar(senha));
        coluna.add(Ui.espacoV(4));

        Botao entrar = new Botao("Entrar", Icone.SETA_DIREITA, Botao.PRIMARIO);
        entrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        entrar.setAlignmentX(LEFT_ALIGNMENT);
        entrar.addActionListener(e -> fazerLogin());
        coluna.add(entrar);
        coluna.add(Ui.espacoV(12));

        Botao criar = new Botao("Ainda não tenho conta", Icone.USUARIO, Botao.SECUNDARIO);
        criar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        criar.setAlignmentX(LEFT_ALIGNMENT);
        criar.addActionListener(e -> tela.mostrarCadastro());
        coluna.add(criar);

        // contas de demonstração: um clique preenche e-mail e senha
        coluna.add(Ui.espacoV(30));
        coluna.add(Ui.separador());
        coluna.add(Ui.espacoV(16));
        coluna.add(Ui.esquerda(Ui.negrito("CONTAS DE TESTE", Tema.MINIMO, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(4));
        coluna.add(Ui.esquerda(Ui.texto("Clique para preencher (senha 1234)", Tema.PEQUENO, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(12));
        JPanel demos = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        demos.add(chipDemo("Cliente", "ana@rufood.com", entrar));
        demos.add(Ui.espacoH(8));
        demos.add(chipDemo("Restaurante", "bella@rufood.com", entrar));
        demos.add(Ui.espacoH(8));
        demos.add(chipDemo("Motoboy", "carlos@rufood.com", entrar));
        coluna.add(Ui.esticar(demos));

        add(Ui.centralizar(Ui.larguraFixa(coluna, 360)), BorderLayout.CENTER);

        ((CampoTexto) email.getCampo()).addActionListener(e -> senha.getCampo().requestFocusInWindow());
        ((CampoSenha) senha.getCampo()).addActionListener(e -> fazerLogin());
    }

    /** Botão que preenche o formulário com uma conta de demonstração. */
    private Chip chipDemo(String perfil, String emailDemo, Botao entrar) {
        Chip chip = new Chip(perfil);
        chip.setToolTipText(emailDemo);
        chip.addActionListener(e -> {
            email.setTexto(emailDemo);
            senha.setTexto("1234");
            entrar.requestFocusInWindow();
        });
        return chip;
    }

    private void fazerLogin() {
        try {
            Usuario usuario = tela.getJanela().getSistema().getUsuarios().entrar(email.getTexto(), senha.getTexto());
            tela.getJanela().entrar(usuario);
        } catch (AutenticacaoException e) {
            senha.mostrarErro(e.getMessage());
            email.getCampo().requestFocusInWindow();
        }
    }
}
