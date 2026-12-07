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
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.PaginaPerfil;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Ui;
import javax.swing.JPanel;

/** Perfil do restaurante: acrescenta CNPJ e endereço de retirada. */
class PaginaPerfilRestaurante extends PaginaPerfil {

    private final TelaRestaurante telaRestaurante;
    private CampoFormulario cnpj;
    private CampoFormulario endereco;
    private CampoFormulario x;
    private CampoFormulario y;

    PaginaPerfilRestaurante(TelaRestaurante tela) {
        super(tela);
        this.telaRestaurante = tela;
    }

    @Override
    protected void adicionarCampos(JPanel coluna) {
        Restaurante r = telaRestaurante.getRestaurante();
        cnpj = formulario.registrar(CampoFormulario.texto("CNPJ", "00.000.000/0000-00", Icone.DOCUMENTO), "CNPJ");
        endereco = formulario.registrar(CampoFormulario.texto("Endereço do restaurante", "Rua, número - bairro",
                Icone.PIN), "Endereço");
        x = formulario.registrar(CampoFormulario.texto("Coordenada X (km)", "0", null), "Coordenada X");
        y = formulario.registrar(CampoFormulario.texto("Coordenada Y (km)", "0", null), "Coordenada Y");
        cnpj.setTexto(r.getDocumentoFormatado());
        endereco.setTexto(r.getEndereco().getDescricao());
        x.setTexto(String.valueOf(r.getEndereco().getX()));
        y.setTexto(String.valueOf(r.getEndereco().getY()));
        coluna.add(grupo("Estabelecimento"));
        coluna.add(Ui.esticar(cnpj));
        coluna.add(Ui.esticar(endereco));
        coluna.add(par(x, y));
    }

    @Override
    protected void salvar() throws RUFoodException {
        sistema().getUsuarios().atualizarRestaurante(telaRestaurante.getRestaurante(), nome.getTexto(),
                email.getTexto(), senha.getTexto(), cnpj.getTexto(), endereco.getTexto(), x.getTexto(), y.getTexto());
    }

    @Override
    protected String[][] resumo() {
        Restaurante r = telaRestaurante.getRestaurante();
        return new String[][]{
            {"Avaliação", r.getQuantidadeAvaliacoes() == 0 ? "Sem avaliações"
                : Formatador.umaCasa(r.getMediaAvaliacoes()) + " (" + r.getQuantidadeAvaliacoes() + ")"},
            {"Itens no cardápio", String.valueOf(r.getCardapio().size())},
            {"Cupons", String.valueOf(r.getCupons().size())},
            {"Coordenadas", r.getEndereco().getCoordenadas()}
        };
    }
}
