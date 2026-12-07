/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe utilitária para exibir valores no padrão brasileiro
 * (R$ 1.234,50 - 123.456.789-09 - 27/11/2026 ...).
 */
public final class Formatador {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Formatador() {
        // classe utilitária
    }

    /** Formata dinheiro: 1234.5 vira "R$ 1.234,50". */
    public static String moeda(BigDecimal valor) {
        if (valor == null) {
            valor = BigDecimal.ZERO;
        }
        boolean negativo = valor.compareTo(BigDecimal.ZERO) < 0;
        String texto = valor.abs().setScale(2, RoundingMode.HALF_UP).toPlainString();
        int ponto = texto.indexOf('.');
        String inteiro = texto.substring(0, ponto);
        String centavos = texto.substring(ponto + 1);
        // insere o separador de milhar da direita para a esquerda
        StringBuilder sb = new StringBuilder();
        int contador = 0;
        for (int i = inteiro.length() - 1; i >= 0; i--) {
            sb.insert(0, inteiro.charAt(i));
            contador++;
            if (contador % 3 == 0 && i > 0) {
                sb.insert(0, '.');
            }
        }
        return (negativo ? "- " : "") + "R$ " + sb + "," + centavos;
    }

    /** Formata um número decimal com uma casa: 4.25 vira "4,3". */
    public static String umaCasa(double valor) {
        BigDecimal bd = new BigDecimal(Double.toString(valor)).setScale(1, RoundingMode.HALF_UP);
        return bd.toPlainString().replace('.', ',');
    }

    /** "52998224725" vira "529.982.247-25". */
    public static String cpf(String digitos) {
        if (digitos == null || digitos.length() != 11) {
            return digitos;
        }
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    /** "11222333000181" vira "11.222.333/0001-81". */
    public static String cnpj(String digitos) {
        if (digitos == null || digitos.length() != 14) {
            return digitos;
        }
        return digitos.substring(0, 2) + "." + digitos.substring(2, 5) + "." + digitos.substring(5, 8)
                + "/" + digitos.substring(8, 12) + "-" + digitos.substring(12);
    }

    public static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    public static String dataHora(LocalDateTime dataHora) {
        return dataHora == null ? "-" : dataHora.format(DATA_HORA);
    }

    public static String hora(LocalDateTime dataHora) {
        return dataHora == null ? "-" : dataHora.format(HORA);
    }

    /** Número do pedido com 4 dígitos: 12 vira "#0012". */
    public static String numeroPedido(int id) {
        String numero = String.valueOf(id);
        while (numero.length() < 4) {
            numero = "0" + numero;
        }
        return "#" + numero;
    }

    /** Distância em quilômetros: 1 vira "1 km". */
    public static String distancia(int km) {
        return km + " km";
    }

    /** Converte BigDecimal em texto editável "12,50" (para preencher campos). */
    public static String valorEditavel(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
