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
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.base.PaginaPerfil;
import br.ufjf.rufood.visao.componentes.CampoFormulario;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Ui;
import javax.swing.JPanel;

/** Perfil do cliente: acrescenta CPF e endereço de entrega com coordenadas. */
class PaginaPerfilCliente extends PaginaPerfil {

    private final TelaCliente telaCliente;
    private CampoFormulario cpf;
    private CampoFormulario endereco;
    private CampoFormulario x;
    private CampoFormulario y;

    PaginaPerfilCliente(TelaCliente tela) {
        super(tela);
        this.telaCliente = tela;
    }

    @Override
    protected void adicionarCampos(JPanel coluna) {
        Cliente cliente = telaCliente.getCliente();
        cpf = formulario.registrar(CampoFormulario.texto("CPF", "000.000.000-00", Icone.DOCUMENTO), "CPF");
        endereco = formulario.registrar(CampoFormulario.texto("Endereço de entrega", "Rua, número - bairro", Icone.PIN),
                "Endereço");
        x = formulario.registrar(CampoFormulario.texto("Coordenada X (km)", "0", null), "Coordenada X");
        y = formulario.registrar(CampoFormulario.texto("Coordenada Y (km)", "0", null), "Coordenada Y");
        cpf.setTexto(cliente.getDocumentoFormatado());
        endereco.setTexto(cliente.getEndereco().getDescricao());
        x.setTexto(String.valueOf(cliente.getEndereco().getX()));
        y.setTexto(String.valueOf(cliente.getEndereco().getY()));
        coluna.add(grupo("Entrega"));
        coluna.add(Ui.esticar(cpf));
        coluna.add(Ui.esticar(endereco));
        coluna.add(par(x, y));
    }

    @Override
    protected void salvar() throws RUFoodException {
        sistema().getUsuarios().atualizarCliente(telaCliente.getCliente(), nome.getTexto(), email.getTexto(),
                senha.getTexto(), cpf.getTexto(), endereco.getTexto(), x.getTexto(), y.getTexto());
    }

    @Override
    protected String[][] resumo() {
        Cliente cliente = telaCliente.getCliente();
        return new String[][]{
            {"Saldo", Formatador.moeda(cliente.getSaldo())},
            {"Pedidos", String.valueOf(telaCliente.servico().pedidosDoCliente(cliente).size())},
            {"Coordenadas", cliente.getEndereco().getCoordenadas()}
        };
    }
}
