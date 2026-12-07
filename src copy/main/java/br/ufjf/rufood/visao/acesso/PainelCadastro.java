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

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.servico.ServicoUsuario;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.CampoSenha;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Rolagem;
import br.ufjf.rufood.visao.componentes.SeletorSegmentado;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.util.Validador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Criação de conta para os três perfis. O seletor no topo troca os campos
 * específicos (com fade) sem perder o que já foi digitado nos campos comuns.
 */
class PainelCadastro extends JPanel {

    private static final int CLIENTE = 0;
    private static final int RESTAURANTE = 1;
    private static final int MOTOBOY = 2;

    private final TelaAcesso tela;
    private final Formulario formulario = new Formulario();
    private final SeletorSegmentado perfil = new SeletorSegmentado(
            new String[]{"Cliente", "Restaurante", "Motoboy"}, CLIENTE);
    private final JPanel campos;

    // campos comuns
    private final CampoFormulario nome = campo("Nome", "Seu nome completo", Icone.USUARIO, "Nome");
    private final CampoFormulario email = campo("E-mail", "voce@email.com", Icone.EMAIL, "E-mail");
    private final CampoFormulario senha = formulario.registrar(
            new CampoFormulario("Senha", new CampoSenha("Mínimo de 4 caracteres")), "Senha");
    // cliente e motoboy
    private final CampoFormulario cpf = campo("CPF", "000.000.000-00", Icone.DOCUMENTO, "CPF");
    // cliente e restaurante
    private final CampoFormulario endereco = campo("Endereço", "Rua, número - bairro", Icone.PIN, "Endereço");
    private final CampoFormulario x = campo("Coordenada X (km)", "0", null, "Coordenada X");
    private final CampoFormulario y = campo("Coordenada Y (km)", "0", null, "Coordenada Y");
    // restaurante
    private final CampoFormulario cnpj = campo("CNPJ", "00.000.000/0000-00", Icone.DOCUMENTO, "CNPJ");
    private final CampoFormulario tipoComida = campo("Tipo de comida", "Ex.: Italiana", Icone.PRATO, "Tipo de comida");
    private final CampoFormulario horario = campo("Horário de funcionamento", "Ex.: Seg a Sáb, 11h às 23h",
            Icone.RELOGIO, "Horário de funcionamento");
    private final CampoFormulario limite = campo("Limite de pedidos", "Ex.: 10", Icone.LISTA, "Limite de pedidos");
    // motoboy
    private final CampoFormulario veiculo = campo("Veículo", "Modelo e placa", Icone.MOTO, "Veículo");
    private final CampoFormulario freteMinimo = campo("Frete mínimo (R$)", "Ex.: 8,00", Icone.CARTEIRA, "Frete mínimo");
    private final CampoFormulario volumeMaximo = campo("Volume máximo (itens)", "Ex.: 10", Icone.CAIXA, "Volume máximo");

    PainelCadastro(TelaAcesso tela) {
        super(new BorderLayout());
        this.tela = tela;
        setOpaque(false);

        JPanel coluna = Ui.coluna();
        coluna.setBorder(BorderFactory.createEmptyBorder(48, 0, 40, 0));
        coluna.add(Ui.esquerda(Ui.titulo("Criar conta", Tema.TITULO_1 + 4)));
        coluna.add(Ui.espacoV(8));
        coluna.add(Ui.esquerda(Ui.texto("Primeiro, escolha como você vai usar o RUFood:", Tema.CORPO, Tema.TEXTO_2)));
        coluna.add(Ui.espacoV(24));
        coluna.add(Ui.esticar(perfil));
        coluna.add(Ui.espacoV(24));

        // painel dos campos: o conteúdo muda conforme o perfil escolhido
        campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new javax.swing.BoxLayout(campos, javax.swing.BoxLayout.Y_AXIS));
        campos.setAlignmentX(LEFT_ALIGNMENT);
        coluna.add(campos);

        Botao criar = new Botao("Criar minha conta", Icone.CHECK, Botao.PRIMARIO);
        criar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        criar.setAlignmentX(LEFT_ALIGNMENT);
        criar.addActionListener(e -> criarConta());
        coluna.add(Ui.espacoV(6));
        coluna.add(criar);
        coluna.add(Ui.espacoV(14));

        JPanel voltar = Ui.painel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        voltar.add(Ui.texto("Já tem conta?", Tema.PEQUENO + 0.5f, Tema.TEXTO_2));
        Botao entrar = new Botao("Entrar", Botao.FANTASMA).compacto();
        entrar.setForeground(Tema.ACENTO);
        entrar.addActionListener(e -> tela.mostrarLogin());
        voltar.add(entrar);
        coluna.add(Ui.esticar(voltar));

        Rolagem.Conteudo conteudo = new Rolagem.Conteudo(new BorderLayout(), true);
        conteudo.add(Ui.centralizar(Ui.larguraFixa(coluna, 380)), BorderLayout.CENTER);
        add(new Rolagem(conteudo), BorderLayout.CENTER);

        formatarAoSair(cpf, true);
        formatarAoSair(cnpj, false);
        perfil.setOuvinte(this::trocarPerfil);
        montarCampos(CLIENTE);
    }

    private CampoFormulario campo(String titulo, String placeholder, String icone, String nomeValidacao) {
        return formulario.registrar(CampoFormulario.texto(titulo, placeholder, icone), nomeValidacao);
    }

    /** Mostra os campos do perfil escolhido no seletor. */
    private void trocarPerfil(int novo) {
        montarCampos(novo);
    }

    private void montarCampos(int tipo) {
        formulario.limparErros();
        campos.removeAll();
        campos.add(Ui.esticar(nome));
        campos.add(Ui.esticar(email));
        campos.add(Ui.esticar(senha));
        if (tipo == CLIENTE) {
            campos.add(Ui.esticar(cpf));
            campos.add(Ui.esticar(endereco));
            campos.add(par(x, y));
            campos.add(dica("As coordenadas (x, y) em km são usadas para calcular a distância e o frete."));
        } else if (tipo == RESTAURANTE) {
            campos.add(Ui.esticar(cnpj));
            campos.add(par(tipoComida, limite));
            campos.add(Ui.esticar(horario));
            campos.add(Ui.esticar(endereco));
            campos.add(par(x, y));
            campos.add(dica("O restaurante começa fechado. Abra-o no painel quando quiser receber pedidos."));
        } else {
            campos.add(Ui.esticar(cpf));
            campos.add(Ui.esticar(veiculo));
            campos.add(par(freteMinimo, volumeMaximo));
            campos.add(dica("Você só verá entregas com frete acima do mínimo e volume dentro do limite."));
        }
        campos.revalidate();
        campos.repaint();
    }

    private JPanel par(CampoFormulario a, CampoFormulario b) {
        JPanel linha = Ui.painel(new GridLayout(1, 2, 14, 0));
        linha.add(a);
        linha.add(b);
        return Ui.esticar(linha);
    }

    private JPanel dica(String texto) {
        JPanel painel = Ui.painel(new BorderLayout(8, 0));
        painel.add(Ui.comIcone("", Icone.INFO, Tema.PEQUENO, Tema.TEXTO_3), BorderLayout.WEST);
        painel.add(Ui.paragrafo(texto, 340, Tema.PEQUENO, Tema.TEXTO_3), BorderLayout.CENTER);
        painel.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        return Ui.esticar(painel);
    }

    /** Ao sair do campo, aplica a máscara se o documento tiver o número certo de dígitos. */
    private void formatarAoSair(CampoFormulario campo, boolean ehCpf) {
        campo.getCampo().addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String digitos = Validador.somenteDigitos(campo.getTexto());
                if (ehCpf && digitos.length() == 11) {
                    campo.setTexto(Formatador.cpf(digitos));
                } else if (!ehCpf && digitos.length() == 14) {
                    campo.setTexto(Formatador.cnpj(digitos));
                }
            }
        });
    }

    private void criarConta() {
        ServicoUsuario servico = tela.getJanela().getSistema().getUsuarios();
        try {
            Usuario usuario;
            int tipo = perfil.getSelecionado();
            if (tipo == CLIENTE) {
                usuario = servico.cadastrarCliente(nome.getTexto(), email.getTexto(), senha.getTexto(),
                        cpf.getTexto(), endereco.getTexto(), x.getTexto(), y.getTexto());
            } else if (tipo == RESTAURANTE) {
                usuario = servico.cadastrarRestaurante(nome.getTexto(), email.getTexto(), senha.getTexto(),
                        cnpj.getTexto(), tipoComida.getTexto(), horario.getTexto(), limite.getTexto(),
                        endereco.getTexto(), x.getTexto(), y.getTexto());
            } else {
                usuario = servico.cadastrarMotoboy(nome.getTexto(), email.getTexto(), senha.getTexto(),
                        cpf.getTexto(), veiculo.getTexto(), freteMinimo.getTexto(), volumeMaximo.getTexto());
            }
            tela.getJanela().entrar(usuario);
            Notificacao.sucesso(tela.getJanela().getRootPane(), "Conta criada! Boas-vindas ao RUFood, "
                    + usuario.getNome().split(" ")[0] + ".");
        } catch (RUFoodException e) {
            formulario.tratar(e, this);
        }
    }
}
