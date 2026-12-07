/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.visao.cliente;

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoTexto;
import br.ufjf.rufood.visao.componentes.Chip;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Modal;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelModal;
import br.ufjf.rufood.visao.componentes.SeletorEstrelas;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Avaliação da entrega: estrelas para o restaurante e para o motoboy e
 * gorjeta opcional (debitada do saldo).
 */
class ModalAvaliacao {

    private final TelaCliente tela;
    private final Pedido pedido;
    private final Pagina origem;

    ModalAvaliacao(TelaCliente tela, Pedido pedido, Pagina origem) {
        this.tela = tela;
        this.pedido = pedido;
        this.origem = origem;
    }

    void abrir() {
        PainelModal painel = new PainelModal("Como foi o seu pedido?",
                "Sua avaliação ajuda outros clientes e entra na média exibida junto ao nome.",
                Icone.ESTRELA, Tema.ALERTA, 520);
        JPanel corpo = Ui.coluna();

        SeletorEstrelas estrelasRestaurante = new SeletorEstrelas();
        SeletorEstrelas estrelasMotoboy = new SeletorEstrelas();
        corpo.add(bloco("Restaurante", pedido.getNomeRestaurante(), estrelasRestaurante));
        corpo.add(Ui.espacoV(14));
        corpo.add(bloco("Motoboy", pedido.getNomeMotoboy(), estrelasMotoboy));
        corpo.add(Ui.espacoV(22));

        corpo.add(Ui.esquerda(Ui.negrito("GORJETA PARA O MOTOBOY (OPCIONAL)", Tema.MINIMO, Tema.TEXTO_3)));
        corpo.add(Ui.espacoV(10));
        CampoTexto gorjeta = new CampoTexto("R$ 0,00", Icone.PRESENTE);
        JPanel sugestoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        List<Chip> chips = new ArrayList<>();
        String[] valores = {"Sem gorjeta", "2,00", "5,00", "10,00"};
        for (String valor : valores) {
            Chip chip = new Chip(valor.startsWith("Sem") ? valor : "R$ " + valor);
            chip.addActionListener(e -> {
                for (Chip c : chips) {
                    c.setAtivo(c == chip);
                }
                gorjeta.setText(valor.startsWith("Sem") ? "" : valor);
            });
            chips.add(chip);
            sugestoes.add(chip);
            sugestoes.add(Ui.espacoH(8));
        }
        corpo.add(Ui.esticar(sugestoes));
        corpo.add(Ui.espacoV(10));
        corpo.add(Ui.esticar(gorjeta));
        corpo.add(Ui.espacoV(8));
        corpo.add(Ui.esquerda(Ui.texto("Saldo disponível: " + Formatador.moeda(tela.getCliente().getSaldo()),
                Tema.PEQUENO, Tema.TEXTO_3)));
        painel.setCorpo(corpo);

        painel.adicionarCancelar();
        Botao enviar = painel.adicionarBotao("Enviar avaliação", Icone.CHECK, Botao.PRIMARIO);
        enviar.addActionListener(e -> {
            try {
                tela.servico().avaliar(tela.getCliente(), pedido, estrelasRestaurante.getValor(),
                        estrelasMotoboy.getValor(), gorjeta.getText());
                painel.fechar();
                Notificacao.sucesso(origem, "Obrigado pela avaliação!");
                origem.recarregar();
            } catch (RUFoodException erro) {
                Notificacao.erro(painel, erro.getMessage());
            }
        });
        Modal.abrir(origem, painel);
    }

    private JPanel bloco(String papel, String nome, SeletorEstrelas estrelas) {
        JPanel linha = Ui.painel(new BorderLayout(12, 0));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.texto(papel, Tema.PEQUENO, Tema.TEXTO_3)));
        textos.add(Ui.espacoV(3));
        textos.add(Ui.esquerda(Ui.negrito(nome, Tema.CORPO + 1, Tema.TEXTO)));
        linha.add(textos, BorderLayout.CENTER);
        linha.add(estrelas, BorderLayout.EAST);
        return Ui.esticar(linha);
    }
}
