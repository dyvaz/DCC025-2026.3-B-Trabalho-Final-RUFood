/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.motoboy;

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.Botao;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.Formulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Interruptor;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JPanel;

/**
 * Disponibilidade e preferências de entrega: frete mínimo aceito e volume
 * máximo (quantidade de itens) por entrega.
 */
class PaginaPreferencias extends Pagina {

    private final TelaMotoboy telaMotoboy;

    PaginaPreferencias(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    public String getTitulo() {
        return "Preferências";
    }

    @Override
    public String getSubtitulo() {
        return "Você só vê as entregas que combinam com estas regras";
    }

    @Override
    protected void montar(JPanel conteudo) {
        Motoboy motoboy = telaMotoboy.getMotoboy();

        Cartao estado = cartao(new BorderLayout(16, 0));
        JPanel textos = Ui.coluna();
        textos.add(Ui.esquerda(Ui.negrito("Disponível para entregas", Tema.TITULO_3 + 1, Tema.TEXTO)));
        textos.add(Ui.espacoV(4));
        textos.add(Ui.esquerda(Ui.texto("Quando desligado, a lista de entregas disponíveis fica vazia.",
                Tema.PEQUENO + 0.5f, Tema.TEXTO_3)));
        estado.add(textos, BorderLayout.CENTER);
        Interruptor chave = new Interruptor(motoboy.isDisponivel());
        chave.setOuvinte(disponivel -> {
            if (!telaMotoboy.definirDisponivel(disponivel)) {
                chave.setLigado(!disponivel);
            }
        });
        JPanel areaChave = Ui.painel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        areaChave.add(chave);
        estado.add(areaChave, BorderLayout.EAST);
        conteudo.add(Ui.esticar(estado));

        conteudo.add(tituloSecao("Regras de entrega", null, null));
        Formulario formulario = new Formulario();
        CampoFormulario frete = formulario.registrar(CampoFormulario.texto("Frete mínimo aceito (R$)", "Ex.: 8,00",
                Icone.CARTEIRA), "Frete mínimo");
        CampoFormulario volume = formulario.registrar(CampoFormulario.texto("Volume máximo (itens por entrega)",
                "Ex.: 10", Icone.CAIXA), "Volume máximo");
        frete.setTexto(Formatador.valorEditavel(motoboy.getFreteMinimo()));
        volume.setTexto(String.valueOf(motoboy.getVolumeMaximo()));

        Cartao form = cartao(new BorderLayout());
        JPanel coluna = Ui.coluna();
        JPanel linha = Ui.painel(new GridLayout(1, 2, 16, 0));
        linha.add(frete);
        linha.add(volume);
        coluna.add(Ui.esticar(linha));
        coluna.add(Ui.esquerda(Ui.texto("Frete = R$ 5,00 + R$ 1,50 por km. Volume = quantidade total de itens do pedido.",
                Tema.PEQUENO, Tema.TEXTO_3)));
        coluna.add(Ui.espacoV(18));
        Botao salvar = new Botao("Salvar preferências", Icone.CHECK, Botao.PRIMARIO);
        salvar.addActionListener(e -> {
            try {
                telaMotoboy.servico().definirPreferencias(motoboy, frete.getTexto(), volume.getTexto());
                Notificacao.sucesso(this, "Preferências salvas. A lista de entregas já foi atualizada.");
                recarregar();
            } catch (RUFoodException erro) {
                formulario.tratar(erro, this);
            }
        });
        JPanel acoes = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoes.add(salvar);
        coluna.add(Ui.esticar(acoes));
        form.add(coluna, BorderLayout.CENTER);
        conteudo.add(Ui.esticar(form));
    }
}
