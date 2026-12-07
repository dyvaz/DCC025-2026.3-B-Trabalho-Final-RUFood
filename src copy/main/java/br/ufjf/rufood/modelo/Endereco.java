/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Validador;

/**
 * Endereço com descrição (rua, número, bairro) e coordenadas inteiras (x, y)
 * em quilômetros. Não usamos mapas: a distância entre dois endereços é a
 * distância de Manhattan |x1 - x2| + |y1 - y2|, como pede a especificação.
 *
 * É imutável: para "mudar" um endereço cria-se outro objeto. Isso evita que
 * um pedido antigo tenha o endereço alterado quando o cliente edita o perfil.
 */
public class Endereco {

    private final String descricao;
    private final int x;
    private final int y;

    public Endereco(String descricao, int x, int y) throws DadoInvalidoException {
        this.descricao = Validador.nome("Endereço", descricao);
        this.x = x;
        this.y = y;
    }

    /** Distância de Manhattan, em km, até outro endereço. */
    public int distanciaAte(Endereco outro) {
        return Math.abs(this.x - outro.x) + Math.abs(this.y - outro.y);
    }

    public String getDescricao() {
        return descricao;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Coordenadas no formato "(x, y)". */
    public String getCoordenadas() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public String toString() {
        return descricao + " " + getCoordenadas();
    }
}
