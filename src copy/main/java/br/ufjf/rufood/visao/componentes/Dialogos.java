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

import br.ufjf.rufood.excecao.RUFoodException;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JPanel;

/**
 * Atalhos para os diálogos mais comuns (confirmação e pedido de um texto)
 * e para executar ações tratando as exceções de negócio de forma padrão.
 */
public final class Dialogos {

    /** Recebe o texto digitado em um diálogo; pode recusar lançando exceção. */
    public interface AcaoComTexto {
        void executar(String texto) throws RUFoodException;
    }

    private Dialogos() {
    }

    /**
     * Executa a ação; se uma regra for violada, mostra a mensagem em uma
     * notificação de erro. Devolve true quando deu tudo certo.
     */
    public static boolean executar(Component origem, Acao acao) {
        try {
            acao.executar();
            return true;
        } catch (RUFoodException e) {
            Notificacao.erro(origem, e.getMessage());
            return false;
        }
    }

    /** Pergunta "tem certeza?" antes de uma ação. */
    public static void confirmar(Component origem, String titulo, String mensagem, String textoConfirmar,
            boolean perigoso, Acao aoConfirmar) {
        Color cor = perigoso ? Tema.PERIGO : Tema.acento();
        PainelModal painel = new PainelModal(titulo, mensagem, perigoso ? Icone.ALERTA : Icone.INFO, cor, 460);
        painel.setCorpo(Ui.painel(null));
        painel.adicionarCancelar();
        Botao confirmar = painel.adicionarBotao(textoConfirmar, null, perigoso ? Botao.PERIGO : Botao.PRIMARIO);
        confirmar.addActionListener(e -> {
            if (executar(origem, aoConfirmar)) {
                painel.fechar();
            }
        });
        Modal.abrir(origem, painel);
    }

    /**
     * Pede um texto (ex.: código de entrega, senha). Se a ação lançar
     * exceção, o erro aparece no próprio campo e o diálogo continua aberto.
     */
    public static void pedirTexto(Component origem, String titulo, String mensagem, String rotulo,
            String icone, boolean senha, String textoConfirmar, boolean perigoso, AcaoComTexto acao) {
        PainelModal painel = new PainelModal(titulo, mensagem, icone, perigoso ? Tema.PERIGO : Tema.acento(), 460);
        CampoFormulario campo = senha
                ? new CampoFormulario(rotulo, new CampoSenha("Digite sua senha"))
                : CampoFormulario.texto(rotulo, "", Icone.CADEADO);
        JPanel corpo = Ui.coluna();
        corpo.add(Ui.esticar(campo));
        painel.setCorpo(corpo);
        painel.adicionarCancelar();
        Botao confirmar = painel.adicionarBotao(textoConfirmar, null, perigoso ? Botao.PERIGO : Botao.PRIMARIO);
        Runnable enviar = () -> {
            try {
                acao.executar(campo.getTexto());
                painel.fechar();
            } catch (RUFoodException e) {
                campo.mostrarErro(e.getMessage());
            }
        };
        confirmar.addActionListener(e -> enviar.run());
        if (campo.getCampo() instanceof javax.swing.JTextField) {
            ((javax.swing.JTextField) campo.getCampo()).addActionListener(e -> enviar.run());
        }
        Modal.abrir(origem, painel);
    }
}
