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

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.visao.componentes.Avatar;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.CampoSenha;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.Dialogos;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Página "Meu perfil" (abstrata): editar os dados da conta, ver um resumo
 * dela e remover a conta.
 *
 * Os campos comuns (nome, e-mail, senha) e a remoção ficam aqui; cada perfil
 * acrescenta seus campos específicos e diz como salvar (métodos abstratos).
 */
public abstract class PaginaPerfil extends Pagina {

    protected Formulario formulario;
    protected CampoFormulario nome;
    protected CampoFormulario email;
    protected CampoFormulario senha;

    protected PaginaPerfil(TelaUsuario tela) {
        super(tela);
    }

    @Override
    public String getTitulo() {
        return "Meu perfil";
    }

    @Override
    public String getSubtitulo() {
        return "Seus dados de acesso e de cadastro";
    }

    /** Acrescenta os campos específicos do perfil ao formulário. */
    protected abstract void adicionarCampos(JPanel coluna);

    /** Salva os dados usando o serviço do perfil. */
    protected abstract void salvar() throws RUFoodException;

    /** Linhas do cartão de resumo ao lado do formulário: {rótulo, valor}. */
    protected abstract String[][] resumo();

    @Override
    protected void montar(JPanel conteudo) {
        Usuario usuario = tela.getUsuario();
        formulario = new Formulario();
        nome = formulario.registrar(CampoFormulario.texto("Nome", "", Icone.USUARIO), "Nome");
        email = formulario.registrar(CampoFormulario.texto("E-mail", "", Icone.EMAIL), "E-mail");
        senha = formulario.registrar(new CampoFormulario("Nova senha (opcional)",
                new CampoSenha("Manter a atual")), "Senha");
        nome.setTexto(usuario.getNome());
        email.setTexto(usuario.getEmail());

        // ---------- cartão do formulário ----------
        Cartao cartaoForm = cartao(new BorderLayout(0, 6));
        JPanel coluna = Ui.coluna();
        coluna.add(Ui.esquerda(Ui.titulo("Seus dados", Tema.TITULO_2)));
        coluna.add(Ui.espacoV(4));
        coluna.add(Ui.esquerda(Ui.texto("Altere o que precisar e clique em Salvar.", Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(20));
        coluna.add(Ui.esticar(nome));
        coluna.add(par(email, senha));
        adicionarCampos(coluna);
        Botao salvar = new Botao("Salvar", Icone.CHECK, Botao.PRIMARIO);
        salvar.addActionListener(e -> {
            try {
                salvar();
                Notificacao.sucesso(this, "Seus dados foram atualizados.");
                tela.atualizarDadosUsuario();
                recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, this);
            }
        });
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoes.add(salvar);
        coluna.add(Ui.espacoV(6));
        coluna.add(Ui.esticar(acoes));
        cartaoForm.add(coluna, BorderLayout.CENTER);

        // ---------- coluna ao lado: resumo da conta e remoção ----------
        JPanel lateral = Ui.coluna();
        Cartao cartaoResumo = cartao(new BorderLayout(0, 16));
        JPanel identidade = Ui.coluna();
        identidade.add(Ui.esquerda(new Avatar(usuario.getIniciais(), usuario.getNome(), 64)));
        identidade.add(Ui.espacoV(12));
        identidade.add(Ui.esquerda(Ui.titulo(usuario.getNome(), Tema.TITULO_3)));
        identidade.add(Ui.espacoV(3));
        identidade.add(Ui.esquerda(Ui.texto(usuario.getTipo() + "  ·  " + usuario.getDocumentoFormatado(),
                Tema.PEQUENO, Tema.TEXTO_3)));
        cartaoResumo.add(identidade, BorderLayout.NORTH);
        JPanel linhas = Ui.coluna();
        for (String[] linha : resumo()) {
            linhas.add(Ui.esticar(Ui.lados(Ui.texto(linha[0], Tema.PEQUENO + 0.5f, Tema.TEXTO_3),
                    Ui.negrito(linha[1], Tema.PEQUENO + 0.5f, Tema.TEXTO))));
            linhas.add(Ui.espacoV(10));
        }
        cartaoResumo.add(linhas, BorderLayout.CENTER);
        lateral.add(Ui.esticar(cartaoResumo));
        lateral.add(Ui.espacoV(16));

        Cartao perigo = cartao(new BorderLayout(0, 12));
        JPanel textoPerigo = Ui.coluna();
        textoPerigo.add(Ui.esquerda(Ui.comIcone("Remover minha conta", Icone.ALERTA, Tema.CORPO, Tema.PERIGO)));
        textoPerigo.add(Ui.espacoV(6));
        textoPerigo.add(Ui.esquerda(Ui.paragrafo("A conta é apagada de vez. Não é possível enquanto houver "
                + "pedidos em andamento.", 250, Tema.PEQUENO, Tema.TEXTO_3)));
        perigo.add(textoPerigo, BorderLayout.CENTER);
        Botao remover = new Botao("Remover conta", Icone.LIXO, Botao.PERIGO).compacto();
        remover.addActionListener(e -> confirmarRemocao());
        JPanel areaRemover = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        areaRemover.add(remover);
        perigo.add(areaRemover, BorderLayout.SOUTH);
        lateral.add(Ui.esticar(perigo));

        JPanel colunaLateral = Ui.painel(new BorderLayout());
        colunaLateral.add(Ui.larguraFixa(lateral, 300), BorderLayout.NORTH);
        JPanel linha = Ui.painel(new BorderLayout(20, 0));
        linha.add(cartaoForm, BorderLayout.CENTER);
        linha.add(colunaLateral, BorderLayout.EAST);
        conteudo.add(Ui.esticar(linha));
    }

    /** Dois campos lado a lado. */
    protected JPanel par(CampoFormulario a, CampoFormulario b) {
        JPanel linha = Ui.painel(new GridLayout(1, 2, 16, 0));
        linha.add(a);
        linha.add(b);
        return Ui.esticar(linha);
    }

    /** Título de grupo dentro do formulário. */
    protected JPanel grupo(String titulo) {
        JPanel painel = Ui.painel(new BorderLayout());
        painel.add(Ui.negrito(titulo.toUpperCase(), Tema.MINIMO, Tema.TEXTO_3), BorderLayout.WEST);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        return Ui.esticar(painel);
    }

    private void confirmarRemocao() {
        Dialogos.pedirTexto(this, "Remover conta?",
                "Esta ação não pode ser desfeita. Confirme com a sua senha para continuar.",
                "Senha atual", Icone.LIXO, true, "Remover definitivamente", true, texto -> {
                    sistema().getUsuarios().removerConta(tela.getUsuario(), texto);
                    Notificacao.info(tela.getJanela().getRootPane(), "Conta removida",
                            "Sentiremos sua falta. Você pode criar uma nova conta quando quiser.");
                    tela.getJanela().sair();
                });
    }
}
