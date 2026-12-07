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

import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.Dialogos;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Interruptor;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Gerenciamento do cardápio: cadastrar, editar e remover itens, ligar a
 * disponibilidade e marcar pratos do dia. Os itens aparecem agrupados nas
 * seções definidas pelo próprio restaurante.
 */
class PaginaCardapioRestaurante extends Pagina {

    private final TelaRestaurante telaRestaurante;

    PaginaCardapioRestaurante(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    public String getTitulo() {
        return "Cardápio";
    }

    @Override
    public String getSubtitulo() {
        Restaurante r = telaRestaurante.getRestaurante();
        return r.getCardapio().size() + " itens em " + r.getSecoes().size() + " seção(ões)";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Restaurante restaurante = telaRestaurante.getRestaurante();
        Botao novo = new Botao("Novo item", Icone.MAIS, Botao.PRIMARIO);
        novo.addActionListener(e -> new ModalItem(telaRestaurante, this, null).abrir());

        if (restaurante.getCardapio().isEmpty()) {
            conteudo.add(Ui.esticar(new EstadoVazio(Icone.PRATO, "Seu cardápio está vazio",
                    "Cadastre os itens que você vende. Eles podem ser organizados em seções como "
                    + "combos, entradas e sobremesas.", novo)));
            return;
        }
        conteudo.add(tituloSecao("Itens à venda", "Use as chaves para mudar a disponibilidade e os pratos do dia",
                novo));

        for (String secao : restaurante.getSecoes()) {
            List<ItemCardapio> itens = restaurante.getItensDaSecao(secao);
            Cartao cartao = cartao(null);
            cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
            cartao.comMargem(18, 22, 8, 22);
            cartao.add(Ui.esticar(Ui.lados(Ui.negrito(secao, Tema.TITULO_3, Tema.TEXTO),
                    Ui.texto(itens.size() == 1 ? "1 item" : itens.size() + " itens", Tema.PEQUENO, Tema.TEXTO_3))));
            cartao.add(Ui.espacoV(8));
            for (ItemCardapio item : itens) {
                cartao.add(linhaItem(restaurante, item));
            }
            conteudo.add(Ui.esticar(cartao));
            conteudo.add(Ui.espacoV(16));
        }
    }

    private JPanel linhaItem(Restaurante restaurante, ItemCardapio item) {
        JPanel linha = Ui.painel(new BorderLayout(18, 0));
        linha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA),
                BorderFactory.createEmptyBorder(14, 0, 14, 0)));

        JPanel textos = Ui.coluna();
        JPanel titulo = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titulo.add(Ui.negrito(item.getNome(), Tema.CORPO + 0.5f, item.isDisponivel() ? Tema.TEXTO : Tema.TEXTO_3));
        if (item.isPratoDoDia()) {
            titulo.add(Ui.espacoH(10));
            titulo.add(new Selo("Prato do dia", Tema.acento(), Icone.FOGO));
        }
        if (!item.isDisponivel()) {
            titulo.add(Ui.espacoH(10));
            titulo.add(new Selo("Indisponível", Tema.TEXTO_3));
        }
        textos.add(Ui.esticar(titulo));
        textos.add(Ui.espacoV(5));
        textos.add(Ui.esquerda(Ui.texto(item.getDescricao(), Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        linha.add(textos, BorderLayout.CENTER);
        linha.add(DesenhoComida.miniatura(DesenhoComida.tipoDe(item.getNome(), item.getSecao(),
                restaurante.getTipoComida()), 52, !item.isDisponivel()), BorderLayout.WEST);

        JPanel direita = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        direita.add(Ui.negrito(Formatador.moeda(item.getPreco()), Tema.CORPO + 1, Tema.TEXTO));
        direita.add(chave("Disponível", item.isDisponivel(), ligado ->
                executar(() -> telaRestaurante.servico().definirDisponibilidade(restaurante, item, ligado))));
        direita.add(chave("Prato do dia", item.isPratoDoDia(), ligado ->
                executar(() -> telaRestaurante.servico().definirPratoDoDia(restaurante, item, ligado))));
        Botao editar = new Botao("", Icone.EDITAR, Botao.SECUNDARIO).compacto();
        editar.setToolTipText("Editar item");
        editar.addActionListener(e -> new ModalItem(telaRestaurante, this, item).abrir());
        Botao remover = new Botao("", Icone.LIXO, Botao.PERIGO).compacto();
        remover.setToolTipText("Remover item");
        remover.addActionListener(e -> Dialogos.confirmar(this, "Remover \"" + item.getNome() + "\"?",
                "O item sai do cardápio. Pedidos antigos continuam com o histórico.", "Remover", true, () -> {
                    telaRestaurante.servico().removerItem(restaurante, item);
                    Notificacao.sucesso(this, "\"" + item.getNome() + "\" foi removido do cardápio.");
                    recarregar();
                }));
        direita.add(editar);
        direita.add(remover);
        linha.add(direita, BorderLayout.EAST);
        return Ui.esticar(linha);
    }

    /** Rótulo pequeno + chave liga/desliga. */
    private JPanel chave(String rotulo, boolean ligado, Interruptor.Ouvinte ouvinte) {
        JPanel bloco = Ui.coluna();
        bloco.add(Ui.esquerda(Ui.texto(rotulo, Tema.MINIMO, Tema.TEXTO_3)));
        bloco.add(Ui.espacoV(4));
        Interruptor interruptor = new Interruptor(ligado);
        interruptor.setOuvinte(ouvinte);
        interruptor.setAlignmentX(LEFT_ALIGNMENT);
        bloco.add(interruptor);
        bloco.setPreferredSize(new Dimension(78, 46));
        return bloco;
    }
}
