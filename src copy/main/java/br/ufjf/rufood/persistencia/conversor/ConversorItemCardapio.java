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
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.ConversorLinha;
import br.ufjf.rufood.persistencia.Linha;
import br.ufjf.rufood.persistencia.Repositorio;
import java.math.BigDecimal;

/**
 * Converte os itens de cardápio (arquivo itens.txt). Formato:
 *   idRestaurante;id;nome;descricao;preco;secao;disponivel;pratoDoDia
 *
 * Na leitura, o item já é devolvido ao seu restaurante (composição).
 * Itens de restaurantes que não existem mais são ignorados.
 */
public class ConversorItemCardapio implements ConversorLinha<ItemCardapio> {

    private final Repositorio<Usuario> usuarios;

    public ConversorItemCardapio(Repositorio<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public String paraLinha(ItemCardapio item) {
        return Linha.juntar(String.valueOf(item.getIdRestaurante()), String.valueOf(item.getId()),
                item.getNome(), item.getDescricao(), item.getPreco().toPlainString(), item.getSecao(),
                String.valueOf(item.isDisponivel()), String.valueOf(item.isPratoDoDia()));
    }

    @Override
    public ItemCardapio deLinha(String[] c) throws DadoInvalidoException {
        Usuario dono = usuarios.buscar(Integer.parseInt(c[0]));
        if (!(dono instanceof Restaurante)) {
            return null;
        }
        ItemCardapio item = new ItemCardapio(c[2], c[3], new BigDecimal(c[4]), c[5],
                Boolean.parseBoolean(c[6]), Boolean.parseBoolean(c[7]));
        item.setId(Integer.parseInt(c[1]));
        ((Restaurante) dono).restaurarItem(item);
        return item;
    }
}
