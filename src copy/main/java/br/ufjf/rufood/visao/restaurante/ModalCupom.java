/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.restaurante;

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Modal;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelModal;
import br.ufjf.rufood.visao.componentes.SeletorSegmentado;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Criação de cupom: código, tipo (valor fixo ou percentual), valor e validade. */
class ModalCupom {

    private final TelaRestaurante tela;
    private final Pagina origem;

    ModalCupom(TelaRestaurante tela, Pagina origem) {
        this.tela = tela;
        this.origem = origem;
    }

    void abrir() {
        PainelModal painel = new PainelModal("Novo cupom de desconto",
                "O cupom só é aceito nos pedidos do seu restaurante e até a data de validade.",
                Icone.CUPOM, Tema.acento(), 520);
        Formulario formulario = new Formulario();
        CampoFormulario codigo = formulario.registrar(CampoFormulario.texto("Código", "Ex.: BEMVINDO10", Icone.CUPOM),
                "Código");
        SeletorSegmentado tipo = new SeletorSegmentado(new String[]{"Valor fixo (R$)", "Percentual (%)"}, 0);
        CampoFormulario valor = formulario.registrar(CampoFormulario.texto("Desconto", "Ex.: 10,00", Icone.CARTEIRA),
                "Desconto");
        CampoFormulario validade = formulario.registrar(CampoFormulario.texto("Validade", "dd/mm/aaaa", Icone.RELOGIO),
                "Validade");
        validade.setTexto(LocalDate.now().plusDays(30).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        JLabel exemplo = Ui.texto("Ex.: R$ 10,00 de desconto no valor dos itens.", Tema.PEQUENO, Tema.TEXTO_3);
        tipo.setOuvinte(indice -> exemplo.setText(indice == 0
                ? "Ex.: R$ 10,00 de desconto no valor dos itens."
                : "Ex.: 15% de desconto no valor dos itens (máximo 100%)."));

        JPanel corpo = Ui.coluna();
        corpo.add(Ui.esticar(codigo));
        corpo.add(Ui.esquerda(Ui.negrito("Tipo de desconto", Tema.PEQUENO, Tema.TEXTO_2)));
        corpo.add(Ui.espacoV(7));
        corpo.add(Ui.esticar(tipo));
        corpo.add(Ui.espacoV(16));
        JPanel linha = Ui.painel(new GridLayout(1, 2, 14, 0));
        linha.add(valor);
        linha.add(validade);
        corpo.add(Ui.esticar(linha));
        corpo.add(Ui.esquerda(exemplo));
        painel.setCorpo(corpo);

        painel.adicionarCancelar();
        Botao criar = painel.adicionarBotao("Criar cupom", Icone.CHECK, Botao.PRIMARIO);
        criar.addActionListener(e -> {
            try {
                Cupom cupom = tela.servico().criarCupom(tela.getRestaurante(), codigo.getTexto(),
                        tipo.getSelecionado() == 1, valor.getTexto(), validade.getTexto());
                painel.fechar();
                Notificacao.sucesso(origem, "Cupom " + cupom.getCodigo() + " criado: " + cupom.getDescricaoDesconto() + ".");
                origem.recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, painel);
            }
        });
        Modal.abrir(origem, painel);
    }
}
