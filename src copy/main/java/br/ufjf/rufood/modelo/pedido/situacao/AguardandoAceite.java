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

/** Situação inicial: o pedido foi pago e espera o restaurante aceitar ou recusar. */
public class AguardandoAceite extends SituacaoPedido {

    public static final String NOME = "Aguardando aceite";

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public int getEtapa() {
        return 0;
    }

    @Override
    public SituacaoPedido aceitar() {
        return new EmPreparo();
    }

    @Override
    public SituacaoPedido recusar() {
        return new Recusado();
    }
}
