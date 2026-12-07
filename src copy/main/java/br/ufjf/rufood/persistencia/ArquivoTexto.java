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

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.PersistenciaException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê e grava uma lista de objetos em um arquivo texto (uma linha por objeto).
 *
 * Classe genérica: o mesmo código grava usuários, itens, cupons e pedidos;
 * só muda o ConversorLinha passado no construtor.
 *
 * Os arquivos são sempre lidos/gravados em UTF-8, para que os acentos
 * funcionem igual no Windows e no Linux. O fechamento do arquivo é feito no
 * bloco finally, que executa sempre - tendo ou não ocorrido exceção.
 *
 * @param <T> tipo dos objetos do arquivo
 */
public class ArquivoTexto<T> {

    private final File arquivo;
    private final ConversorLinha<T> conversor;

    public ArquivoTexto(File arquivo, ConversorLinha<T> conversor) {
        this.arquivo = arquivo;
        this.conversor = conversor;
    }

    /**
     * Lê todos os objetos do arquivo. Se o arquivo ainda não existir devolve
     * uma lista vazia. Linhas corrompidas são ignoradas e registradas em
     * "avisos", para que um único erro não impeça o sistema de abrir.
     */
    public List<T> ler(List<String> avisos) throws PersistenciaException {
        List<T> objetos = new ArrayList<>();
        if (!arquivo.exists()) {
            return objetos;
        }
        BufferedReader leitor = null;
        try {
            leitor = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8));
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.trim().isEmpty()) {
                    continue;
                }
                try {
                    T objeto = conversor.deLinha(Linha.separar(linha));
                    if (objeto != null) {
                        objetos.add(objeto);
                    }
                } catch (DadoInvalidoException | RuntimeException e) {
                    // linha com dado inválido ou campos faltando: ignora e avisa
                    avisos.add(arquivo.getName() + ", linha " + numeroLinha + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler o arquivo " + arquivo.getName() + ".", e);
        } finally {
            fechar(leitor);
        }
        return objetos;
    }

    /** Grava (substituindo o conteúdo anterior) todos os objetos da lista. */
    public void gravar(List<T> objetos) throws PersistenciaException {
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Não foi possível criar a pasta " + pasta.getPath() + ".");
        }
        PrintWriter escritor = null;
        try {
            escritor = new PrintWriter(new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8));
            for (T objeto : objetos) {
                escritor.println(conversor.paraLinha(objeto));
            }
            escritor.flush();
            if (escritor.checkError()) {
                throw new PersistenciaException("Erro ao gravar o arquivo " + arquivo.getName() + ".");
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar o arquivo " + arquivo.getName() + ".", e);
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }

    private void fechar(BufferedReader leitor) {
        if (leitor != null) {
            try {
                leitor.close();
            } catch (IOException e) {
                // falha ao fechar um arquivo já lido não afeta os dados
            }
        }
    }
}
