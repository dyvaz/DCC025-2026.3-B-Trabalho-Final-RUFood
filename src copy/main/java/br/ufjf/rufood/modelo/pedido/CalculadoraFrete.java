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

import br.ufjf.rufood.modelo.Endereco;
import java.math.BigDecimal;

/**
 * Regra do frete: R$ 5,00 fixos + R$ 1,50 por quilômetro.
 * Exemplo da especificação: restaurante em (2,3) e entrega em (5,1)
 * dá 5 km e frete de R$ 12,50.
 */
public final class CalculadoraFrete {

    public static final BigDecimal VALOR_BASE = new BigDecimal("5.00");
    public static final BigDecimal VALOR_POR_KM = new BigDecimal("1.50");

    private CalculadoraFrete() {
        // classe utilitária
    }

    public static BigDecimal calcular(int distanciaKm) {
        return VALOR_BASE.add(VALOR_POR_KM.multiply(new BigDecimal(distanciaKm)));
    }

    public static BigDecimal calcular(Endereco origem, Endereco destino) {
        return calcular(origem.distanciaAte(destino));
    }
}
