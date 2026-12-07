/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido;

import java.math.BigDecimal;

/**
 * Valores calculados de um pedido antes da confirmação: itens, desconto,
 * frete e total. É o que o cliente vê no resumo antes de pagar.
 */
public class ResumoPedido {

    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final int distancia;
    private final int volume;
    private final String codigoCupom;

    public ResumoPedido(BigDecimal subtotal, BigDecimal desconto, BigDecimal frete, int distancia,
            int volume, String codigoCupom) {
        this.subtotal = subtotal;
        this.desconto = desconto;
        this.frete = frete;
        this.distancia = distancia;
        this.volume = volume;
        this.codigoCupom = codigoCupom == null ? "" : codigoCupom;
    }

    /** Total = itens - desconto + frete (propriedade derivada). */
    public BigDecimal getTotal() {
        return subtotal.subtract(desconto).add(frete);
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public int getDistancia() {
        return distancia;
    }

    public int getVolume() {
        return volume;
    }

    public String getCodigoCupom() {
        return codigoCupom;
    }

    public boolean temCupom() {
        return !codigoCupom.isEmpty();
    }
}
