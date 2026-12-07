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

import br.ufjf.rufood.excecao.AutenticacaoException;
import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.Usuario;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.util.Validador;
import java.util.List;

/**
 * Regras de conta, comuns aos três perfis: criar conta, entrar no sistema,
 * editar os próprios dados e remover a conta.
 *
 * Os métodos recebem os textos digitados nos formulários e fazem toda a
 * validação aqui (e nos setters do modelo), nunca na tela.
 */
public class ServicoUsuario extends Servico {

    public ServicoUsuario(BancoDados banco) {
        super(banco);
    }

    // ------------------------------------------------------------------
    // Acesso
    // ------------------------------------------------------------------

    /** Login por e-mail e senha. O perfil é descoberto pelo tipo do objeto. */
    public Usuario entrar(String email, String senha) throws AutenticacaoException {
        String emailLimpo = email == null ? "" : email.trim().toLowerCase();
        for (Usuario usuario : banco.getUsuarios().listar()) {
            if (usuario.getEmail().equals(emailLimpo) && usuario.confereSenha(senha)) {
                return usuario;
            }
        }
        throw new AutenticacaoException();
    }

    // ------------------------------------------------------------------
    // Cadastro
    // ------------------------------------------------------------------

    public Cliente cadastrarCliente(String nome, String email, String senha, String cpf,
            String endereco, String x, String y) throws DadoInvalidoException, PersistenciaException {
        validarNaOrdem(nome, email, senha);
        Validador.cpf(cpf);
        Cliente cliente = new Cliente(nome, email, senha, cpf, criarEndereco(endereco, x, y));
        exigirEmailLivre(cliente.getEmail(), null);
        exigirCpfLivre(cliente.getCpf(), true, null);
        banco.getUsuarios().adicionar(cliente);
        salvar();
        return cliente;
    }

    public Restaurante cadastrarRestaurante(String nome, String email, String senha, String cnpj,
            String tipoComida, String horario, String limite, String endereco, String x, String y)
            throws DadoInvalidoException, PersistenciaException {
        validarNaOrdem(nome, email, senha);
        Validador.cnpj(cnpj);
        Validador.nome("Tipo de comida", tipoComida);
        Restaurante restaurante = new Restaurante(nome, email, senha, cnpj, tipoComida, horario,
                Validador.inteiroPositivo("Limite de pedidos", limite), criarEndereco(endereco, x, y));
        exigirEmailLivre(restaurante.getEmail(), null);
        exigirCnpjLivre(restaurante.getCnpj(), null);
        banco.getUsuarios().adicionar(restaurante);
        salvar();
        return restaurante;
    }

    public Motoboy cadastrarMotoboy(String nome, String email, String senha, String cpf, String veiculo,
            String freteMinimo, String volumeMaximo) throws DadoInvalidoException, PersistenciaException {
        validarNaOrdem(nome, email, senha);
        Validador.cpf(cpf);
        Validador.nome("Veículo", veiculo);
        Motoboy motoboy = new Motoboy(nome, email, senha, cpf, veiculo,
                Validador.valorNaoNegativo("Frete mínimo", freteMinimo),
                Validador.inteiroPositivo("Volume máximo", volumeMaximo));
        exigirEmailLivre(motoboy.getEmail(), null);
        exigirCpfLivre(motoboy.getCpf(), false, null);
        banco.getUsuarios().adicionar(motoboy);
        salvar();
        return motoboy;
    }

    // ------------------------------------------------------------------
    // Edição dos dados (senha em branco = mantém a atual)
    // ------------------------------------------------------------------

    /**
     * Atualiza os dados comuns. Tudo é validado ANTES de alterar o objeto,
     * para não deixar o cadastro "pela metade" se um campo estiver errado.
     */
    private void atualizarDadosComuns(Usuario usuario, String nome, String email, String novaSenha)
            throws DadoInvalidoException {
        String nomeValido = Validador.nome("Nome", nome);
        String emailValido = Validador.email(email);
        exigirEmailLivre(emailValido, usuario);
        boolean trocarSenha = novaSenha != null && !novaSenha.isEmpty();
        if (trocarSenha) {
            Validador.senha(novaSenha);
        }
        usuario.setNome(nomeValido);
        usuario.setEmail(emailValido);
        if (trocarSenha) {
            usuario.setSenha(novaSenha);
        }
    }

    public void atualizarCliente(Cliente cliente, String nome, String email, String novaSenha, String cpf,
            String endereco, String x, String y) throws DadoInvalidoException, PersistenciaException {
        String cpfValido = Validador.cpf(cpf);
        exigirCpfLivre(cpfValido, true, cliente);
        Endereco novoEndereco = criarEndereco(endereco, x, y);
        atualizarDadosComuns(cliente, nome, email, novaSenha);
        cliente.setCpf(cpfValido);
        cliente.setEndereco(novoEndereco);
        salvar();
    }

    public void atualizarRestaurante(Restaurante restaurante, String nome, String email, String novaSenha,
            String cnpj, String endereco, String x, String y) throws DadoInvalidoException, PersistenciaException {
        String cnpjValido = Validador.cnpj(cnpj);
        exigirCnpjLivre(cnpjValido, restaurante);
        Endereco novoEndereco = criarEndereco(endereco, x, y);
        atualizarDadosComuns(restaurante, nome, email, novaSenha);
        restaurante.setCnpj(cnpjValido);
        restaurante.setEndereco(novoEndereco);
        salvar();
    }

    public void atualizarMotoboy(Motoboy motoboy, String nome, String email, String novaSenha, String cpf,
            String veiculo) throws DadoInvalidoException, PersistenciaException {
        String cpfValido = Validador.cpf(cpf);
        exigirCpfLivre(cpfValido, false, motoboy);
        String veiculoValido = Validador.nome("Veículo", veiculo);
        atualizarDadosComuns(motoboy, nome, email, novaSenha);
        motoboy.setCpf(cpfValido);
        motoboy.setVeiculo(veiculoValido);
        salvar();
    }

    // ------------------------------------------------------------------
    // Remoção
    // ------------------------------------------------------------------

    /**
     * Remove a conta. Não é permitido enquanto houver pedidos em andamento
     * envolvendo o usuário (alguém ficaria sem comida ou sem pagamento).
     * O histórico de pedidos é mantido, pois guarda cópia dos nomes.
     */
    public void removerConta(Usuario usuario, String senhaConfirmacao)
            throws OperacaoInvalidaException, AutenticacaoException, PersistenciaException {
        if (!usuario.confereSenha(senhaConfirmacao)) {
            throw new AutenticacaoException();
        }
        int id = usuario.getId();
        int emAndamento = filtrarPedidos(p -> p.estaEmAndamento()
                && (p.getIdCliente() == id || p.getIdRestaurante() == id || p.getIdMotoboy() == id)).size();
        if (emAndamento > 0) {
            throw new OperacaoInvalidaException("Não é possível remover a conta: existem "
                    + emAndamento + " pedido(s) em andamento.");
        }
        banco.getUsuarios().remover(id);
        salvar();
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    /**
     * Valida os campos comuns na mesma ordem em que aparecem na tela, para
     * que o primeiro erro apontado seja o do campo mais acima do formulário.
     */
    private void validarNaOrdem(String nome, String email, String senha) throws DadoInvalidoException {
        Validador.nome("Nome", nome);
        exigirEmailLivre(Validador.email(email), null);
        Validador.senha(senha);
    }

    /** Monta o endereço validando a descrição e as coordenadas inteiras. */
    public Endereco criarEndereco(String descricao, String x, String y) throws DadoInvalidoException {
        return new Endereco(descricao, Validador.inteiro("Coordenada X", x), Validador.inteiro("Coordenada Y", y));
    }

    /** O e-mail é o login, então é único entre todos os perfis. */
    private void exigirEmailLivre(String email, Usuario ignorar) throws DadoInvalidoException {
        for (Usuario u : banco.getUsuarios().listar()) {
            if (u.getEmail().equals(email) && !u.equals(ignorar)) {
                throw new DadoInvalidoException("E-mail", "Este e-mail já está em uso.");
            }
        }
    }

    /** CPF não se repete entre clientes, nem entre motoboys. */
    private void exigirCpfLivre(String cpf, boolean cliente, Usuario ignorar) throws DadoInvalidoException {
        List<Usuario> usuarios = banco.getUsuarios().listar();
        for (Usuario u : usuarios) {
            if (u.equals(ignorar)) {
                continue;
            }
            boolean repetido = cliente
                    ? u instanceof Cliente && ((Cliente) u).getCpf().equals(cpf)
                    : u instanceof Motoboy && ((Motoboy) u).getCpf().equals(cpf);
            if (repetido) {
                throw new DadoInvalidoException("CPF", "Já existe uma conta com este CPF.");
            }
        }
    }

    private void exigirCnpjLivre(String cnpj, Usuario ignorar) throws DadoInvalidoException {
        for (Restaurante r : listarRestaurantes()) {
            if (r.getCnpj().equals(cnpj) && !r.equals(ignorar)) {
                throw new DadoInvalidoException("CNPJ", "Já existe um restaurante com este CNPJ.");
            }
        }
    }
}
