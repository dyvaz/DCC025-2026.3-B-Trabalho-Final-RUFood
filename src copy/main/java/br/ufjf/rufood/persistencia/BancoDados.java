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

import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.conversor.ConversorCupom;
import br.ufjf.rufood.persistencia.conversor.ConversorItemCardapio;
import br.ufjf.rufood.persistencia.conversor.ConversorPedido;
import br.ufjf.rufood.persistencia.conversor.ConversorUsuario;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto único de acesso aos dados: mantém os repositórios em memória e
 * sabe carregar/gravar tudo na pasta "dados" (ao lado de onde o programa
 * é executado). Arquivos gerados:
 *
 *   dados/usuarios.txt  - clientes, restaurantes e motoboys
 *   dados/itens.txt     - itens dos cardápios
 *   dados/cupons.txt    - cupons de desconto
 *   dados/pedidos.txt   - pedidos (com itens e avaliação)
 *
 * A ordem de leitura importa: primeiro os usuários, porque itens, cupons e
 * pedidos fazem referência a eles.
 */
public class BancoDados {

    public static final String PASTA_PADRAO = "dados";

    private final File pasta;
    private final Repositorio<Usuario> usuarios = new Repositorio<>();
    private final Repositorio<Pedido> pedidos = new Repositorio<>();
    private final List<String> avisos = new ArrayList<>();

    private final ArquivoTexto<Usuario> arquivoUsuarios;
    private final ArquivoTexto<ItemCardapio> arquivoItens;
    private final ArquivoTexto<Cupom> arquivoCupons;
    private final ArquivoTexto<Pedido> arquivoPedidos;

    public BancoDados(File pasta) {
        this.pasta = pasta;
        arquivoUsuarios = new ArquivoTexto<>(new File(pasta, "usuarios.txt"), new ConversorUsuario());
        arquivoItens = new ArquivoTexto<>(new File(pasta, "itens.txt"), new ConversorItemCardapio(usuarios));
        arquivoCupons = new ArquivoTexto<>(new File(pasta, "cupons.txt"), new ConversorCupom(usuarios));
        arquivoPedidos = new ArquivoTexto<>(new File(pasta, "pedidos.txt"), new ConversorPedido());
    }

    /** Lê todos os arquivos para a memória. */
    public void carregar() throws PersistenciaException {
        avisos.clear();
        for (Usuario usuario : arquivoUsuarios.ler(avisos)) {
            usuarios.restaurar(usuario);
        }
        // itens e cupons se ligam aos seus restaurantes durante a leitura
        arquivoItens.ler(avisos);
        arquivoCupons.ler(avisos);
        for (Pedido pedido : arquivoPedidos.ler(avisos)) {
            pedidos.restaurar(pedido);
        }
    }

    /** Grava o estado atual de todos os dados nos arquivos. */
    public void salvar() throws PersistenciaException {
        List<ItemCardapio> itens = new ArrayList<>();
        List<Cupom> cupons = new ArrayList<>();
        for (Usuario usuario : usuarios.listar()) {
            if (usuario instanceof Restaurante) {
                Restaurante restaurante = (Restaurante) usuario;
                itens.addAll(restaurante.getCardapio());
                cupons.addAll(restaurante.getCupons());
            }
        }
        arquivoUsuarios.gravar(usuarios.listar());
        arquivoItens.gravar(itens);
        arquivoCupons.gravar(cupons);
        arquivoPedidos.gravar(pedidos.listar());
    }

    /** Indica se ainda não existe nenhum dado gravado (primeira execução). */
    public boolean primeiraExecucao() {
        return !new File(pasta, "usuarios.txt").exists();
    }

    public Repositorio<Usuario> getUsuarios() {
        return usuarios;
    }

    public Repositorio<Pedido> getPedidos() {
        return pedidos;
    }

    /** Problemas encontrados na última leitura (linhas ignoradas). */
    public List<String> getAvisos() {
        return new ArrayList<>(avisos);
    }

    public File getPasta() {
        return pasta;
    }
}
