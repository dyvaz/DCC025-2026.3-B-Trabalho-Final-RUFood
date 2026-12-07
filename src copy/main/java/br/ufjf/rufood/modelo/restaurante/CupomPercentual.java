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
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Cupom que desconta um percentual do valor dos itens (ex.: 15%). */
public class CupomPercentual extends Cupom {

    public static final String TIPO = "Percentual";
    private static final BigDecimal CEM = new BigDecimal("100");

    private final BigDecimal percentual;

    public CupomPercentual(String codigo, LocalDate validade, BigDecimal percentual) throws DadoInvalidoException {
        super(codigo, validade);
        Validador.positivo("Desconto", percentual);
        if (percentual.compareTo(CEM) > 0) {
            throw new DadoInvalidoException("Desconto", "O percentual de desconto não pode passar de 100%.");
        }
        this.percentual = percentual.setScale(2, RoundingMode.HALF_UP);
    }

    /** subtotal x percentual / 100, arredondado para centavos. */
    @Override
    public BigDecimal calcularDesconto(BigDecimal subtotal) {
        return subtotal.multiply(percentual).divide(CEM, 2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDescricaoDesconto() {
        return percentual.stripTrailingZeros().toPlainString().replace('.', ',') + "% OFF";
    }

    @Override
    public BigDecimal getValor() {
        return percentual;
    }
}
