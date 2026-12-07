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

import br.ufjf.rufood.excecao.DadoInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Classe utilitária com as validações de dados de entrada do sistema.
 *
 * Todos os métodos são estáticos (não dependem de estado) e o construtor é
 * privado para impedir instâncias, como recomendado por Bloch (Effective
 * Java, Item 4). Cada método devolve o valor já "limpo" (sem espaços extras,
 * só dígitos etc.) ou lança DadoInvalidoException com uma mensagem clara.
 */
public final class Validador {

    /** Formato de data aceito nos campos: dia/mês/ano com 4 dígitos. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validador() {
        // classe utilitária: não deve ser instanciada
    }

    /** Campo obrigatório: não pode ser nulo nem só espaços. */
    public static String obrigatorio(String campo, String valor) throws DadoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " é obrigatório.");
        }
        return valor.trim();
    }

    /** Nome deve ter mais de um caractere (regra da especificação). */
    public static String nome(String campo, String valor) throws DadoInvalidoException {
        String limpo = obrigatorio(campo, valor);
        if (limpo.length() <= 1) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ter mais de um caractere.");
        }
        return limpo;
    }

    /** Validação simples de e-mail: algo@dominio.ext, sem espaços. */
    public static String email(String valor) throws DadoInvalidoException {
        String limpo = obrigatorio("E-mail", valor).toLowerCase();
        int arroba = limpo.indexOf('@');
        boolean valido = arroba > 0
                && arroba == limpo.lastIndexOf('@')
                && !limpo.contains(" ")
                && limpo.indexOf('.', arroba) > arroba + 1
                && !limpo.endsWith(".");
        if (!valido) {
            throw new DadoInvalidoException("E-mail", "Informe um e-mail válido (ex.: nome@email.com).");
        }
        return limpo;
    }

    /** Senha com pelo menos 4 caracteres. */
    public static String senha(String valor) throws DadoInvalidoException {
        if (valor == null || valor.length() < 4) {
            throw new DadoInvalidoException("Senha", "A senha deve ter pelo menos 4 caracteres.");
        }
        if (valor.contains(" ")) {
            throw new DadoInvalidoException("Senha", "A senha não pode conter espaços.");
        }
        return valor;
    }

    /**
     * Valida um CPF pelo algoritmo oficial dos dígitos verificadores.
     * Aceita com ou sem máscara e devolve apenas os 11 dígitos.
     */
    public static String cpf(String valor) throws DadoInvalidoException {
        String digitos = somenteDigitos(obrigatorio("CPF", valor));
        if (digitos.length() != 11 || todosIguais(digitos)) {
            throw new DadoInvalidoException("CPF", "CPF inválido.");
        }
        // 1º dígito: pesos de 10 a 2; 2º dígito: pesos de 11 a 2
        int primeiro = digitoVerificador(digitos, 9, 10);
        int segundo = digitoVerificador(digitos, 10, 11);
        if (primeiro != digitos.charAt(9) - '0' || segundo != digitos.charAt(10) - '0') {
            throw new DadoInvalidoException("CPF", "CPF inválido.");
        }
        return digitos;
    }

    /** Calcula um dígito verificador de CPF somando os n primeiros dígitos com pesos decrescentes. */
    private static int digitoVerificador(String digitos, int quantidade, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (digitos.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /**
     * Valida um CNPJ pelo algoritmo oficial (pesos 5..2,9..2 e 6..2,9..2).
     * Aceita com ou sem máscara e devolve apenas os 14 dígitos.
     */
    public static String cnpj(String valor) throws DadoInvalidoException {
        String digitos = somenteDigitos(obrigatorio("CNPJ", valor));
        if (digitos.length() != 14 || todosIguais(digitos)) {
            throw new DadoInvalidoException("CNPJ", "CNPJ inválido.");
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int primeiro = digitoCnpj(digitos, pesos1);
        int segundo = digitoCnpj(digitos, pesos2);
        if (primeiro != digitos.charAt(12) - '0' || segundo != digitos.charAt(13) - '0') {
            throw new DadoInvalidoException("CNPJ", "CNPJ inválido.");
        }
        return digitos;
    }

    private static int digitoCnpj(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (digitos.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /**
     * Converte um texto em dinheiro (BigDecimal) e exige valor maior que zero.
     * Aceita "12,50", "12.50", "R$ 1.234,56".
     */
    public static BigDecimal valorPositivo(String campo, String texto) throws DadoInvalidoException {
        BigDecimal valor = converterValor(campo, texto);
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Igual a valorPositivo, mas aceita zero (ex.: frete mínimo, gorjeta). */
    public static BigDecimal valorNaoNegativo(String campo, String texto) throws DadoInvalidoException {
        BigDecimal valor = converterValor(campo, texto);
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " não pode ser negativo.");
        }
        return valor;
    }

    /** Exige que um valor já em BigDecimal seja positivo. */
    public static BigDecimal positivo(String campo, BigDecimal valor) throws DadoInvalidoException {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser maior que zero.");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Exige que um valor já em BigDecimal não seja negativo. */
    public static BigDecimal naoNegativo(String campo, BigDecimal valor) throws DadoInvalidoException {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " não pode ser negativo.");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Converte texto em BigDecimal com 2 casas, tratando vírgula como separador decimal. */
    private static BigDecimal converterValor(String campo, String texto) throws DadoInvalidoException {
        String limpo = obrigatorio(campo, texto).replace("R$", "").replace(" ", "");
        if (limpo.contains(",")) {
            // formato brasileiro: ponto é milhar e vírgula é decimal
            limpo = limpo.replace(".", "").replace(',', '.');
        }
        try {
            // BigDecimal sempre construído a partir de String (nunca de double)
            return new BigDecimal(limpo).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser um valor numérico (ex.: 12,50).");
        }
    }

    /** Converte texto em inteiro maior que zero (ex.: limite de pedidos, quantidade). */
    public static int inteiroPositivo(String campo, String texto) throws DadoInvalidoException {
        int valor = inteiro(campo, texto);
        if (valor <= 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Exige inteiro positivo já convertido. */
    public static int positivo(String campo, int valor) throws DadoInvalidoException {
        if (valor <= 0) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Converte texto em inteiro qualquer (ex.: coordenadas, que podem ser negativas). */
    public static int inteiro(String campo, String texto) throws DadoInvalidoException {
        String limpo = obrigatorio(campo, texto);
        try {
            return Integer.parseInt(limpo);
        } catch (NumberFormatException e) {
            throw new DadoInvalidoException(campo, "O campo " + campo + " deve ser um número inteiro.");
        }
    }

    /** Avaliação de 1 a 5 estrelas. */
    public static int estrelas(String campo, int estrelas) throws DadoInvalidoException {
        if (estrelas < 1 || estrelas > 5) {
            throw new DadoInvalidoException(campo, "A avaliação de " + campo + " deve ser de 1 a 5 estrelas.");
        }
        return estrelas;
    }

    /** Converte "dd/mm/aaaa" em LocalDate, rejeitando datas inexistentes (ex.: 31/02). */
    public static LocalDate data(String campo, String texto) throws DadoInvalidoException {
        String limpo = obrigatorio(campo, texto);
        try {
            return LocalDate.parse(limpo, FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new DadoInvalidoException(campo, "Informe a data no formato dd/mm/aaaa.");
        }
    }

    /** Remove tudo que não for dígito (pontos, traços, barras da máscara). */
    public static String somenteDigitos(String texto) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean todosIguais(String digitos) {
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != digitos.charAt(0)) {
                return false;
            }
        }
        return true;
    }
}
