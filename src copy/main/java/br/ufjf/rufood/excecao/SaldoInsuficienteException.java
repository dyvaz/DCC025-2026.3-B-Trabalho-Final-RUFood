/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.excecao;

import br.ufjf.rufood.util.Formatador;
import java.math.BigDecimal;

/**
 * Lançada quando o Cliente tenta pagar (pedido ou gorjeta) com saldo menor
 * que o valor necessário. A mensagem já informa quanto está faltando.
 */
public class SaldoInsuficienteException extends RUFoodException {

    private final BigDecimal faltante;

    public SaldoInsuficienteException(BigDecimal saldo, BigDecimal valor) {
        super("Saldo insuficiente: faltam " + Formatador.moeda(valor.subtract(saldo))
                + " (saldo atual " + Formatador.moeda(saldo) + ").");
        this.faltante = valor.subtract(saldo);
    }

    /** Diferença entre o valor cobrado e o saldo disponível. */
    public BigDecimal getFaltante() {
        return faltante;
    }
}
