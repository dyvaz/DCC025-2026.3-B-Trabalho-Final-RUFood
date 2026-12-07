/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.motoboy;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.modelo.UsuarioAvaliavel;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;

/**
 * Motoboy: usuário que faz as entregas.
 * Define se está disponível, o frete mínimo que aceita e o volume máximo
 * (quantidade de itens) que consegue levar em uma entrega.
 */
public class Motoboy extends UsuarioAvaliavel {

    public static final String TIPO = "Motoboy";

    private String cpf;
    private String veiculo;
    private boolean disponivel;
    private BigDecimal freteMinimo;
    private int volumeMaximo;

    public Motoboy(String nome, String email, String senha, String cpf, String veiculo,
            BigDecimal freteMinimo, int volumeMaximo) throws DadoInvalidoException {
        super(nome, email, senha);
        setCpf(cpf);
        setVeiculo(veiculo);
        setFreteMinimo(freteMinimo);
        setVolumeMaximo(volumeMaximo);
        this.disponivel = false;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDocumentoFormatado() {
        return Formatador.cpf(cpf);
    }

    /**
     * Uma entrega é compatível quando o motoboy está disponível, o frete
     * paga pelo menos o mínimo dele e o volume cabe no limite.
     */
    public boolean aceitaEntrega(BigDecimal frete, int volume) {
        return disponivel && frete.compareTo(freteMinimo) >= 0 && volume <= volumeMaximo;
    }

    public String getCpf() {
        return cpf;
    }

    public final void setCpf(String cpf) throws DadoInvalidoException {
        this.cpf = Validador.cpf(cpf);
    }

    public String getVeiculo() {
        return veiculo;
    }

    /** Modelo/placa da moto (texto livre, obrigatório). */
    public final void setVeiculo(String veiculo) throws DadoInvalidoException {
        this.veiculo = Validador.nome("Veículo", veiculo);
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public BigDecimal getFreteMinimo() {
        return freteMinimo;
    }

    public final void setFreteMinimo(BigDecimal freteMinimo) throws DadoInvalidoException {
        this.freteMinimo = Validador.naoNegativo("Frete mínimo", freteMinimo);
    }

    public int getVolumeMaximo() {
        return volumeMaximo;
    }

    public final void setVolumeMaximo(int volumeMaximo) throws DadoInvalidoException {
        this.volumeMaximo = Validador.positivo("Volume máximo", volumeMaximo);
    }
}
