/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.restaurante;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Cupom que desconta um valor fixo em reais (ex.: R$ 10,00). */
public class CupomValorFixo extends Cupom {

    public static final String TIPO = "Valor fixo";

    private final BigDecimal valor;

    public CupomValorFixo(String codigo, LocalDate validade, BigDecimal valor) throws DadoInvalidoException {
        super(codigo, validade);
        this.valor = Validador.positivo("Desconto", valor);
    }

    /** Desconta o valor fixo, limitado ao subtotal (o desconto nunca deixa o pedido negativo). */
    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return valor.min(subtotal);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDescricaoDesconto() {
        return Formatador.moeda(valor) + " OFF";
    }

    @Override
    public BigDecimal getValor() {
        return valor;
    }
}
