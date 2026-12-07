/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido.situacao;

/** O motoboy retirou o pedido e está a caminho do cliente. */
public class EmEntrega extends SituacaoPedido {

    public static final String NOME = "Em entrega";

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public int getEtapa() {
        return 2;
    }

    @Override
    public SituacaoPedido concluirEntrega() {
        return new Entregue();
    }
}
