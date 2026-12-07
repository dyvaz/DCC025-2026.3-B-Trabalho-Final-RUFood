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

/** Situação final alternativa: o restaurante não aceitou. O valor volta ao saldo do cliente. */
public class Recusado extends SituacaoPedido {

    public static final String NOME = "Recusado";

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public int getEtapa() {
        return -1;
    }

    @Override
    public boolean estaEmAndamento() {
        return false;
    }
}
