/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao;

import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.Sistema;
import br.ufjf.rufood.visao.acesso.TelaAcesso;
import br.ufjf.rufood.visao.base.TelaUsuario;
import br.ufjf.rufood.visao.cliente.TelaCliente;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Logo;
import br.ufjf.rufood.visao.componentes.Notificacao;
import br.ufjf.rufood.visao.componentes.PainelTroca;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.motoboy.TelaMotoboy;
import br.ufjf.rufood.visao.restaurante.TelaRestaurante;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;

/**
 * Janela única do sistema. Alterna entre a tela
 * de acesso (entrar/criar conta) e a tela do perfil que entrou.
 */
public class JanelaPrincipal extends JFrame {

    private final Sistema sistema;
    private final PainelTroca conteudo = new PainelTroca();

    public JanelaPrincipal(Sistema sistema) {
        super("RUFood");
        this.sistema = sistema;
        setIconImages(Logo.iconesJanela());
        setMinimumSize(new Dimension(1100, 700));
        setSize(1360, 840);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        conteudo.setOpaque(true);
        conteudo.setBackground(Tema.FUNDO);
        setContentPane(conteudo);
        mostrarAcesso();
    }

    /** Mostra avisos de leitura dos arquivos (linhas ignoradas), se houver. */
    public void avisarCarregamento() {
        List<String> avisos = sistema.getAvisosCarregamento();
        if (!avisos.isEmpty()) {
            Notificacao.mostrar(conteudo, "Alguns dados foram ignorados",
                    avisos.size() + " linha(s) inválida(s) nos arquivos de dados. Ex.: " + avisos.get(0),
                    Tema.ALERTA, Icone.ALERTA);
        }
    }

    public final void mostrarAcesso() {
        conteudo.trocar(new TelaAcesso(this));
    }

    /** Abre a tela do perfil do usuário - a classe da tela depende da classe do usuário. */
    public void entrar(Usuario usuario) {
        TelaUsuario tela;
        if (usuario instanceof Cliente) {
            tela = new TelaCliente(this, (Cliente) usuario);
        } else if (usuario instanceof Restaurante) {
            tela = new TelaRestaurante(this, (Restaurante) usuario);
        } else {
            tela = new TelaMotoboy(this, (Motoboy) usuario);
        }
        conteudo.trocar(tela);
    }

    public void sair() {
        mostrarAcesso();
    }

    public Sistema getSistema() {
        return sistema;
    }
}
