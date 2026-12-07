/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.cliente;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;

/**
 * Cliente: usuário que compra comida. Paga sempre com o crédito (saldo)
 * do aplicativo - não existe outra forma de pagamento.
 *
 * O saldo é privado e só muda pelos métodos adicionarCredito, debitar e
 * estornar; ninguém de fora consegue "inventar" dinheiro (encapsulamento).
 */
public class Cliente extends Usuario {

    public static final String TIPO = "Cliente";

    private String cpf;
    private Endereco endereco;
    private BigDecimal saldo = BigDecimal.ZERO.setScale(2);

    public Cliente(String nome, String email, String senha, String cpf, Endereco endereco)
            throws DadoInvalidoException {
        super(nome, email, senha);
        setCpf(cpf);
        setEndereco(endereco);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDocumentoFormatado() {
        return Formatador.cpf(cpf);
    }

    /** Recarga simulada de crédito (sem integração com meios de pagamento reais). */
    public void adicionarCredito(BigDecimal valor) throws DadoInvalidoException {
        saldo = saldo.add(Validador.positivo("Crédito", valor));
    }

    /** Debita o valor do saldo; se não houver saldo suficiente, nada é debitado. */
    public void debitar(BigDecimal valor) throws SaldoInsuficienteException {
        if (!temSaldoPara(valor)) {
            throw new SaldoInsuficienteException(saldo, valor);
        }
        saldo = saldo.subtract(valor);
    }

    /** Devolve um valor ao saldo (pedido recusado pelo restaurante). */
    public void estornar(BigDecimal valor) {
        if (valor != null && valor.compareTo(BigDecimal.ZERO) > 0) {
            saldo = saldo.add(valor);
        }
    }

    public boolean temSaldoPara(BigDecimal valor) {
        return saldo.compareTo(valor) >= 0;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    /** Restaura o saldo lido do arquivo de dados. */
    public void restaurarSaldo(BigDecimal saldo) throws DadoInvalidoException {
        this.saldo = Validador.naoNegativo("Saldo", saldo);
    }

    public String getCpf() {
        return cpf;
    }

    public final void setCpf(String cpf) throws DadoInvalidoException {
        this.cpf = Validador.cpf(cpf);
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public final void setEndereco(Endereco endereco) throws DadoInvalidoException {
        if (endereco == null) {
            throw new DadoInvalidoException("Endereço", "O endereço de entrega é obrigatório.");
        }
        this.endereco = endereco;
    }
}
