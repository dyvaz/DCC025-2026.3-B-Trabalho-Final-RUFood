/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.servico;

import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.BancoDados;
import java.util.ArrayList;
import java.util.List;

/**
 * Superclasse abstrata dos serviços (regras de negócio).
 * Concentra o acesso ao banco de dados e consultas usadas por todos os
 * perfis, evitando repetir o mesmo código em cada serviço.
 */
public abstract class Servico {

    public static final String STATUS_ABERTO = "Aberto";
    public static final String STATUS_FECHADO = "Fechado";
    public static final String STATUS_LOTADO = "Lotado";

    protected final BancoDados banco;

    protected Servico(BancoDados banco) {
        this.banco = banco;
    }

    /** Grava tudo em arquivo após uma operação que alterou dados. */
    protected void salvar() throws PersistenciaException {
        banco.salvar();
    }

    /** Pedidos que atendem ao filtro, do mais recente para o mais antigo. */
    protected List<Pedido> filtrarPedidos(FiltroPedido filtro) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : banco.getPedidos().listar()) {
            if (filtro.aceita(pedido)) {
                resultado.add(pedido);
            }
        }
        resultado.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        return resultado;
    }

    /** Cliente pelo id, ou null se não existir (conta removida). */
    public Cliente buscarCliente(int id) {
        Usuario usuario = banco.getUsuarios().buscar(id);
        return usuario instanceof Cliente ? (Cliente) usuario : null;
    }

    /** Restaurante pelo id, ou null se não existir. */
    public Restaurante buscarRestaurante(int id) {
        Usuario usuario = banco.getUsuarios().buscar(id);
        return usuario instanceof Restaurante ? (Restaurante) usuario : null;
    }

    /** Motoboy pelo id, ou null se não existir. */
    public Motoboy buscarMotoboy(int id) {
        Usuario usuario = banco.getUsuarios().buscar(id);
        return usuario instanceof Motoboy ? (Motoboy) usuario : null;
    }

    /** Todos os restaurantes cadastrados. */
    public List<Restaurante> listarRestaurantes() {
        List<Restaurante> restaurantes = new ArrayList<>();
        for (Usuario usuario : banco.getUsuarios().listar()) {
            if (usuario instanceof Restaurante) {
                restaurantes.add((Restaurante) usuario);
            }
        }
        return restaurantes;
    }

    /** Quantos pedidos do restaurante estão em andamento (contam para o limite). */
    public int contarPedidosEmAndamento(Restaurante restaurante) {
        return filtrarPedidos(p -> p.getIdRestaurante() == restaurante.getId() && p.estaEmAndamento()).size();
    }

    /** Restaurante lotado: atingiu o limite de pedidos em andamento. */
    public boolean estaLotado(Restaurante restaurante) {
        return contarPedidosEmAndamento(restaurante) >= restaurante.getLimitePedidos();
    }

    /** Só restaurantes abertos e não lotados recebem pedidos novos. */
    public boolean estaRecebendoPedidos(Restaurante restaurante) {
        return restaurante.isAberto() && !estaLotado(restaurante);
    }

    /** Situação exibida ao cliente: "Aberto", "Fechado" ou "Lotado". */
    public String getStatus(Restaurante restaurante) {
        if (!restaurante.isAberto()) {
            return STATUS_FECHADO;
        }
        return estaLotado(restaurante) ? STATUS_LOTADO : STATUS_ABERTO;
    }

    /** Garante que o pedido pertence ao usuário que está tentando mexer nele. */
    protected void exigirParticipante(boolean participa) throws OperacaoInvalidaException {
        if (!participa) {
            throw new OperacaoInvalidaException("Este pedido não pertence à sua conta.");
        }
    }
}
