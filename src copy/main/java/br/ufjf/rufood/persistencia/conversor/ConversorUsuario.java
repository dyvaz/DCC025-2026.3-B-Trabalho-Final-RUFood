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
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.ConversorLinha;
import br.ufjf.rufood.persistencia.Linha;
import java.math.BigDecimal;

/**
 * Converte os três perfis de usuário para o arquivo usuarios.txt.
 *
 * O primeiro campo de cada linha é o tipo do perfil; ele decide qual
 * subclasse será recriada na leitura. Formato:
 *   Cliente;id;nome;email;senha;cpf;endereco;x;y;saldo
 *   Restaurante;id;nome;email;senha;cnpj;tipoComida;horario;aberto;limite;endereco;x;y;somaEstrelas;qtdAvaliacoes
 *   Motoboy;id;nome;email;senha;cpf;veiculo;disponivel;freteMinimo;volumeMaximo;somaEstrelas;qtdAvaliacoes
 */
public class ConversorUsuario implements ConversorLinha<Usuario> {

    @Override
    public String paraLinha(Usuario usuario) {
        String id = String.valueOf(usuario.getId());
        if (usuario instanceof Cliente) {
            Cliente c = (Cliente) usuario;
            return Linha.juntar(Cliente.TIPO, id, c.getNome(), c.getEmail(), c.getSenha(), c.getCpf(),
                    c.getEndereco().getDescricao(), String.valueOf(c.getEndereco().getX()),
                    String.valueOf(c.getEndereco().getY()), c.getSaldo().toPlainString());
        }
        if (usuario instanceof Restaurante) {
            Restaurante r = (Restaurante) usuario;
            return Linha.juntar(Restaurante.TIPO, id, r.getNome(), r.getEmail(), r.getSenha(), r.getCnpj(),
                    r.getTipoComida(), r.getHorarioFuncionamento(), String.valueOf(r.isAberto()),
                    String.valueOf(r.getLimitePedidos()), r.getEndereco().getDescricao(),
                    String.valueOf(r.getEndereco().getX()), String.valueOf(r.getEndereco().getY()),
                    String.valueOf(r.getSomaEstrelas()), String.valueOf(r.getQuantidadeAvaliacoes()));
        }
        Motoboy m = (Motoboy) usuario;
        return Linha.juntar(Motoboy.TIPO, id, m.getNome(), m.getEmail(), m.getSenha(), m.getCpf(),
                m.getVeiculo(), String.valueOf(m.isDisponivel()), m.getFreteMinimo().toPlainString(),
                String.valueOf(m.getVolumeMaximo()), String.valueOf(m.getSomaEstrelas()),
                String.valueOf(m.getQuantidadeAvaliacoes()));
    }

    @Override
    public Usuario deLinha(String[] c) throws DadoInvalidoException {
        String tipo = c[0];
        Usuario usuario;
        if (Cliente.TIPO.equals(tipo)) {
            Endereco endereco = new Endereco(c[6], Integer.parseInt(c[7]), Integer.parseInt(c[8]));
            Cliente cliente = new Cliente(c[2], c[3], c[4], c[5], endereco);
            cliente.restaurarSaldo(new BigDecimal(c[9]));
            usuario = cliente;
        } else if (Restaurante.TIPO.equals(tipo)) {
            Endereco endereco = new Endereco(c[10], Integer.parseInt(c[11]), Integer.parseInt(c[12]));
            Restaurante restaurante = new Restaurante(c[2], c[3], c[4], c[5], c[6], c[7],
                    Integer.parseInt(c[9]), endereco);
            restaurante.setAberto(Boolean.parseBoolean(c[8]));
            restaurante.restaurarAvaliacoes(Integer.parseInt(c[13]), Integer.parseInt(c[14]));
            usuario = restaurante;
        } else if (Motoboy.TIPO.equals(tipo)) {
            Motoboy motoboy = new Motoboy(c[2], c[3], c[4], c[5], c[6], new BigDecimal(c[8]),
                    Integer.parseInt(c[9]));
            motoboy.setDisponivel(Boolean.parseBoolean(c[7]));
            motoboy.restaurarAvaliacoes(Integer.parseInt(c[10]), Integer.parseInt(c[11]));
            usuario = motoboy;
        } else {
            throw new DadoInvalidoException("Tipo", "Tipo de usuário desconhecido: " + tipo);
        }
        usuario.setId(Integer.parseInt(c[1]));
        return usuario;
    }
}
