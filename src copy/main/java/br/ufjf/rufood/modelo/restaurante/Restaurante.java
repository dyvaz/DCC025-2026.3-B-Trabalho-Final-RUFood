/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.restaurante;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.UsuarioAvaliavel;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.util.Validador;
import java.util.ArrayList;
import java.util.List;

/**
 * Restaurante: usuário que vende comida pelo sistema.
 *
 * Relação de composição com o cardápio e os cupons: os itens e cupons
 * pertencem a um único restaurante e deixam de existir junto com ele.
 * As listas internas nunca são entregues diretamente - os getters devolvem
 * cópias, para que ninguém de fora altere o cardápio sem passar pelas regras.
 */
public class Restaurante extends UsuarioAvaliavel {

    public static final String TIPO = "Restaurante";

    private String cnpj;
    private String tipoComida;
    private String horarioFuncionamento;
    private boolean aberto;
    private int limitePedidos;
    private Endereco endereco;
    private final List<ItemCardapio> cardapio = new ArrayList<>();
    private final List<Cupom> cupons = new ArrayList<>();

    public Restaurante(String nome, String email, String senha, String cnpj, String tipoComida,
            String horarioFuncionamento, int limitePedidos, Endereco endereco) throws DadoInvalidoException {
        super(nome, email, senha);
        setCnpj(cnpj);
        setTipoComida(tipoComida);
        setHorarioFuncionamento(horarioFuncionamento);
        setLimitePedidos(limitePedidos);
        setEndereco(endereco);
        this.aberto = false;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDocumentoFormatado() {
        return Formatador.cnpj(cnpj);
    }

    // ------------------------------------------------------------------
    // Cardápio
    // ------------------------------------------------------------------

    /** Adiciona um item novo ao cardápio, gerando o id dele dentro do restaurante. */
    public void adicionarItem(ItemCardapio item) {
        item.setId(proximoIdItem());
        item.setIdRestaurante(getId());
        cardapio.add(item);
    }

    /** Usado pela persistência: recoloca um item lido do arquivo mantendo o id. */
    public void restaurarItem(ItemCardapio item) {
        item.setIdRestaurante(getId());
        cardapio.add(item);
    }

    public boolean removerItem(int idItem) {
        ItemCardapio item = buscarItem(idItem);
        return item != null && cardapio.remove(item);
    }

    public ItemCardapio buscarItem(int idItem) {
        for (ItemCardapio item : cardapio) {
            if (item.getId() == idItem) {
                return item;
            }
        }
        return null;
    }

    private int proximoIdItem() {
        int maior = 0;
        for (ItemCardapio item : cardapio) {
            maior = Math.max(maior, item.getId());
        }
        return maior + 1;
    }

    public List<ItemCardapio> getCardapio() {
        return new ArrayList<>(cardapio);
    }

    /** Itens de uma seção específica, na ordem de cadastro. */
    public List<ItemCardapio> getItensDaSecao(String secao) {
        List<ItemCardapio> resultado = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            if (item.getSecao().equalsIgnoreCase(secao)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    /** Seções do cardápio sem repetição, na ordem em que apareceram. */
    public List<String> getSecoes() {
        List<String> secoes = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            boolean jaExiste = false;
            for (String s : secoes) {
                if (s.equalsIgnoreCase(item.getSecao())) {
                    jaExiste = true;
                }
            }
            if (!jaExiste) {
                secoes.add(item.getSecao());
            }
        }
        return secoes;
    }

    /** Itens marcados como prato do dia (exibidos em destaque para o cliente). */
    public List<ItemCardapio> getPratosDoDia() {
        List<ItemCardapio> resultado = new ArrayList<>();
        for (ItemCardapio item : cardapio) {
            if (item.isPratoDoDia()) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Cupons
    // ------------------------------------------------------------------

    /** Cadastra um cupom; o código não pode se repetir no mesmo restaurante. */
    public void adicionarCupom(Cupom cupom) throws DadoInvalidoException {
        if (buscarCupom(cupom.getCodigo()) != null) {
            throw new DadoInvalidoException("Código", "Já existe um cupom com o código " + cupom.getCodigo() + ".");
        }
        cupom.setIdRestaurante(getId());
        cupons.add(cupom);
    }

    public Cupom buscarCupom(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Cupom cupom : cupons) {
            if (cupom.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return cupom;
            }
        }
        return null;
    }

    public List<Cupom> getCupons() {
        return new ArrayList<>(cupons);
    }

    // ------------------------------------------------------------------
    // Funcionamento e dados cadastrais
    // ------------------------------------------------------------------

    public String getCnpj() {
        return cnpj;
    }

    public final void setCnpj(String cnpj) throws DadoInvalidoException {
        this.cnpj = Validador.cnpj(cnpj);
    }

    public String getTipoComida() {
        return tipoComida;
    }

    public final void setTipoComida(String tipoComida) throws DadoInvalidoException {
        this.tipoComida = Validador.nome("Tipo de comida", tipoComida);
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    /** Apenas informativo para o cliente (ex.: "Seg a Sáb, 11h às 23h"). */
    public final void setHorarioFuncionamento(String horario) throws DadoInvalidoException {
        this.horarioFuncionamento = Validador.obrigatorio("Horário de funcionamento", horario);
    }

    public boolean isAberto() {
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public int getLimitePedidos() {
        return limitePedidos;
    }

    /** Limite de pedidos em andamento ao mesmo tempo (tamanho da operação). */
    public final void setLimitePedidos(int limitePedidos) throws DadoInvalidoException {
        this.limitePedidos = Validador.positivo("Limite de pedidos", limitePedidos);
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public final void setEndereco(Endereco endereco) throws DadoInvalidoException {
        if (endereco == null) {
            throw new DadoInvalidoException("Endereço", "O endereço do restaurante é obrigatório.");
        }
        this.endereco = endereco;
    }
}
