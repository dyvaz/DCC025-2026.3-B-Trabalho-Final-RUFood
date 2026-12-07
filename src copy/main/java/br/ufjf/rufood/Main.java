/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood;

import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.servico.Sistema;
import br.ufjf.rufood.visao.JanelaPrincipal;
import br.ufjf.rufood.visao.componentes.Tema;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

/**
 * Ponto de entrada do RUFood.
 *
 * Carrega os dados da pasta "dados" (criada ao lado de onde o programa é
 * executado) e abre a janela principal. Toda a interface é criada na
 * thread de eventos do Swing (SwingUtilities.invokeLater), como manda a
 * documentação da biblioteca.
 */
public class Main {

    public static void main(String[] args) {
        // texto suavizado também no Linux
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            configurarDicas();
            Sistema sistema = new Sistema(new File(BancoDados.PASTA_PADRAO));
            try {
                sistema.iniciar();
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "RUFood - erro ao carregar os dados",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            JanelaPrincipal janela = new JanelaPrincipal(sistema);
            janela.setVisible(true);
            janela.avisarCarregamento();
        });
    }

    /** Dicas (tooltips) com as cores de papel do tema. */
    private static void configurarDicas() {
        UIManager.put("ToolTip.background", Tema.SUPERFICIE);
        UIManager.put("ToolTip.foreground", Tema.TEXTO);
        UIManager.put("ToolTip.font", Tema.fonte(Tema.PEQUENO));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA_FORTE), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        ToolTipManager.sharedInstance().setInitialDelay(450);
    }
}
