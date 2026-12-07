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
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Chip;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Interruptor;
import br.ufjf.rufood.visao.componentes.Modal;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelModal;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Formulário de cadastro/edição de item do cardápio (modal).
 * Quando recebe um item, abre em modo edição com os dados preenchidos.
 */
class ModalItem {

    private static final String[] SECOES_SUGERIDAS = {"Mais pedidos", "Combos", "Entradas", "Sobremesas", "Bebidas"};

    private final TelaRestaurante tela;
    private final Pagina origem;
    private final ItemCardapio item;

    ModalItem(TelaRestaurante tela, Pagina origem, ItemCardapio item) {
        this.tela = tela;
        this.origem = origem;
        this.item = item;
    }

    void abrir() {
        Restaurante restaurante = tela.getRestaurante();
        boolean edicao = item != null;
        PainelModal painel = new PainelModal(edicao ? "Editar item" : "Novo item do cardápio",
                "Nome, descrição e preço são obrigatórios. O preço deve ser maior que zero.",
                edicao ? Icone.EDITAR : Icone.PRATO, Tema.acento(), 560);

        Formulario formulario = new Formulario();
        CampoFormulario nome = formulario.registrar(CampoFormulario.texto("Nome", "Ex.: Pizza Margherita", Icone.PRATO),
                "Nome do item");
        CampoFormulario descricao = formulario.registrar(CampoFormulario.texto("Descrição",
                "Ingredientes, tamanho, acompanhamentos...", Icone.DOCUMENTO), "Descrição");
        CampoFormulario preco = formulario.registrar(CampoFormulario.texto("Preço (R$)", "0,00", Icone.CARTEIRA), "Preço");
        CampoFormulario secao = CampoFormulario.texto("Seção", "Ex.: Combos", Icone.LISTA);
        Interruptor disponivel = new Interruptor(!edicao || item.isDisponivel());
        Interruptor pratoDoDia = new Interruptor(edicao && item.isPratoDoDia());
        if (edicao) {
            nome.setTexto(item.getNome());
            descricao.setTexto(item.getDescricao());
            preco.setTexto(Formatador.valorEditavel(item.getPreco()));
            secao.setTexto(item.getSecao());
        }

        JPanel corpo = Ui.coluna();
        corpo.add(Ui.esticar(nome));
        corpo.add(Ui.esticar(descricao));
        JPanel linha = Ui.painel(new GridLayout(1, 2, 14, 0));
        linha.add(preco);
        linha.add(secao);
        corpo.add(Ui.esticar(linha));

        // sugestões de seção: as já usadas + as mais comuns
        List<String> sugestoes = new ArrayList<>(restaurante.getSecoes());
        for (String s : SECOES_SUGERIDAS) {
            boolean existe = false;
            for (String usada : sugestoes) {
                if (usada.equalsIgnoreCase(s)) {
                    existe = true;
                }
            }
            if (!existe) {
                sugestoes.add(s);
            }
        }
        JPanel chips = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        int quantidade = 0;
        for (String s : sugestoes) {
            if (quantidade++ >= 6) {
                break;
            }
            Chip chip = new Chip(s);
            chip.addActionListener(e -> secao.setTexto(s));
            chips.add(chip);
            chips.add(Ui.espacoH(6));
        }
        corpo.add(Ui.esticar(chips));
        corpo.add(Ui.espacoV(18));
        corpo.add(opcao("Disponível para compra", "Itens indisponíveis aparecem, mas não podem ser pedidos.",
                disponivel));
        corpo.add(Ui.espacoV(12));
        corpo.add(opcao("Prato do dia", "Aparece em destaque no topo do cardápio do cliente.", pratoDoDia));
        painel.setCorpo(corpo);

        painel.adicionarCancelar();
        Botao salvar = painel.adicionarBotao(edicao ? "Salvar alterações" : "Adicionar ao cardápio", Icone.CHECK,
                Botao.PRIMARIO);
        salvar.addActionListener(e -> {
            try {
                if (edicao) {
                    tela.servico().editarItem(restaurante, item, nome.getTexto(), descricao.getTexto(),
                            preco.getTexto(), secao.getTexto(), disponivel.isLigado(), pratoDoDia.isLigado());
                } else {
                    tela.servico().adicionarItem(restaurante, nome.getTexto(), descricao.getTexto(), preco.getTexto(),
                            secao.getTexto(), disponivel.isLigado(), pratoDoDia.isLigado());
                }
                painel.fechar();
                Notificacao.sucesso(origem, edicao ? "Item atualizado." : "\"" + nome.getTexto().trim()
                        + "\" foi adicionado ao cardápio.");
                origem.recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, painel);
            }
        });
        Modal.abrir(origem, painel);
    }

    private JPanel opcao(String titulo, String descricao, Interruptor interruptor) {
        JPanel linha = Ui.painel(new BorderLayout(14, 0));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.negrito(titulo, Tema.CORPO - 0.5f, Tema.TEXTO)));
        textos.add(Ui.espacoV(2));
        textos.add(Ui.esquerda(Ui.texto(descricao, Tema.PEQUENO, Tema.TEXTO_3)));
        linha.add(textos, BorderLayout.CENTER);
        JPanel envelope = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        envelope.add(interruptor);
        linha.add(envelope, BorderLayout.EAST);
        return Ui.esticar(linha);
    }
}
