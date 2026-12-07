/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.persistencia;

import br.ufjf.rufood.modelo.Identificavel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório genérico em memória (polimorfismo paramétrico).
 *
 * Serve para qualquer entidade que implemente Identificavel - no sistema é
 * usado como Repositorio&lt;Usuario&gt; e Repositorio&lt;Pedido&gt;, sem nenhum
 * código repetido. Internamente usa um HashMap (id -> objeto), que dá busca
 * por id em tempo constante.
 *
 * @param <T> tipo da entidade guardada
 */
public class Repositorio<T extends Identificavel> {

    private final Map<Integer, T> itens = new HashMap<>();
    private int proximoId = 1;

    /** Adiciona um objeto novo, gerando o próximo id disponível. */
    public void adicionar(T objeto) {
        objeto.setId(proximoId);
        itens.put(proximoId, objeto);
        proximoId++;
    }

    /** Recoloca um objeto que já tem id (lido do arquivo), sem gerar id novo. */
    public void restaurar(T objeto) {
        itens.put(objeto.getId(), objeto);
        if (objeto.getId() >= proximoId) {
            proximoId = objeto.getId() + 1;
        }
    }

    public boolean remover(int id) {
        return itens.remove(id) != null;
    }

    /** Busca pelo id; devolve null quando não existe. */
    public T buscar(int id) {
        return itens.get(id);
    }

    /** Cópia da lista, ordenada por id (ordem de cadastro). */
    public List<T> listar() {
        List<T> lista = new ArrayList<>(itens.values());
        lista.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return lista;
    }

    public int tamanho() {
        return itens.size();
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }
}
