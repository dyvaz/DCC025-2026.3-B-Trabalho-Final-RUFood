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

import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.persistencia.BancoDados;
import java.io.File;
import java.util.List;

/**
 * Fachada do sistema: cria o banco de dados e os serviços e é o único
 * objeto que a interface gráfica precisa conhecer para usar as regras.
 */
public class Sistema {

    private final BancoDados banco;
    private final ServicoUsuario usuarios;
    private final ServicoCliente clientes;
    private final ServicoRestaurante restaurantes;
    private final ServicoMotoboy motoboys;

    public Sistema(File pastaDados) {
        banco = new BancoDados(pastaDados);
        usuarios = new ServicoUsuario(banco);
        clientes = new ServicoCliente(banco);
        restaurantes = new ServicoRestaurante(banco);
        motoboys = new ServicoMotoboy(banco);
    }

    /**
     * Carrega os arquivos. Na primeira execução (pasta sem dados) cria as
     * contas de demonstração para facilitar a apresentação do trabalho.
     */
    public void iniciar() throws PersistenciaException {
        boolean primeiraVez = banco.primeiraExecucao();
        banco.carregar();
        if (primeiraVez) {
            try {
                new DadosIniciais(this).popular();
            } catch (RUFoodException e) {
                throw new PersistenciaException("Falha ao criar os dados de demonstração: " + e.getMessage(), e);
            }
        }
    }

    public ServicoUsuario getUsuarios() {
        return usuarios;
    }

    public ServicoCliente getClientes() {
        return clientes;
    }

    public ServicoRestaurante getRestaurantes() {
        return restaurantes;
    }

    public ServicoMotoboy getMotoboys() {
        return motoboys;
    }

    /** Avisos de linhas ignoradas na leitura dos arquivos. */
    public List<String> getAvisosCarregamento() {
        return banco.getAvisos();
    }

    public File getPastaDados() {
        return banco.getPasta();
    }
}
