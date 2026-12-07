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
import br.ufjf.rufood.visao.base.PaginaPerfil;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Icone;
import javax.swing.JPanel;

/** Perfil do motoboy: acrescenta CPF e veículo. */
class PaginaPerfilMotoboy extends PaginaPerfil {

    private final TelaMotoboy telaMotoboy;
    private CampoFormulario cpf;
    private CampoFormulario veiculo;

    PaginaPerfilMotoboy(TelaMotoboy tela) {
        super(tela);
        this.telaMotoboy = tela;
    }

    @Override
    protected void adicionarCampos(JPanel coluna) {
        Motoboy m = telaMotoboy.getMotoboy();
        cpf = formulario.registrar(CampoFormulario.texto("CPF", "000.000.000-00", Icone.DOCUMENTO), "CPF");
        veiculo = formulario.registrar(CampoFormulario.texto("Veículo", "Modelo e placa", Icone.MOTO), "Veículo");
        cpf.setTexto(m.getDocumentoFormatado());
        veiculo.setTexto(m.getVeiculo());
        coluna.add(grupo("Entregador"));
        coluna.add(par(cpf, veiculo));
    }

    @Override
    protected void salvar() throws RUFoodException {
        sistema().getUsuarios().atualizarMotoboy(telaMotoboy.getMotoboy(), nome.getTexto(), email.getTexto(),
                senha.getTexto(), cpf.getTexto(), veiculo.getTexto());
    }

    @Override
    protected String[][] resumo() {
        Motoboy m = telaMotoboy.getMotoboy();
        return new String[][]{
            {"Avaliação", m.getQuantidadeAvaliacoes() == 0 ? "Sem avaliações"
                : Formatador.umaCasa(m.getMediaAvaliacoes()) + " (" + m.getQuantidadeAvaliacoes() + ")"},
            {"Entregas", String.valueOf(telaMotoboy.servico().extrato(m).size())},
            {"Frete mínimo", Formatador.moeda(m.getFreteMinimo())},
            {"Volume máximo", m.getVolumeMaximo() + " itens"}
        };
    }
}
