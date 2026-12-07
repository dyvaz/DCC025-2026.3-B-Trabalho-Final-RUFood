/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.persistencia.conversor;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.modelo.restaurante.CupomPercentual;
import br.ufjf.rufood.modelo.restaurante.CupomValorFixo;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.ConversorLinha;
import br.ufjf.rufood.persistencia.Linha;
import br.ufjf.rufood.persistencia.Repositorio;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Converte os cupons (arquivo cupons.txt). Formato:
 *   idRestaurante;tipo;codigo;valor;validade(aaaa-mm-dd)
 * O campo "tipo" decide qual subclasse de Cupom é recriada.
 */
public class ConversorCupom implements ConversorLinha<Cupom> {

    private final Repositorio<Usuario> usuarios;

    public ConversorCupom(Repositorio<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public String paraLinha(Cupom cupom) {
        return Linha.juntar(String.valueOf(cupom.getIdRestaurante()), cupom.getTipo(), cupom.getCodigo(),
                cupom.getValor().toPlainString(), cupom.getValidade().toString());
    }

    @Override
    public Cupom deLinha(String[] c) throws DadoInvalidoException {
        Usuario dono = usuarios.buscar(Integer.parseInt(c[0]));
        if (!(dono instanceof Restaurante)) {
            return null;
        }
        LocalDate validade = LocalDate.parse(c[4]);
        BigDecimal valor = new BigDecimal(c[3]);
        Cupom cupom;
        if (CupomPercentual.TIPO.equals(c[1])) {
            cupom = new CupomPercentual(c[2], validade, valor);
        } else {
            cupom = new CupomValorFixo(c[2], validade, valor);
        }
        ((Restaurante) dono).adicionarCupom(cupom);
        return cupom;
    }
}
