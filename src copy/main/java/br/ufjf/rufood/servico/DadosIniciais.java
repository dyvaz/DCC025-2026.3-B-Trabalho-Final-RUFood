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

import br.ufjf.rufood.excecao.RUFoodException;
import br.ufjf.rufood.modelo.cliente.Carrinho;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Cria contas e pedidos de demonstração na primeira execução.
 *
 * Tudo é criado pelos próprios serviços (com todas as validações),
 * exatamente como um usuário faria pela interface. Todas as senhas são 1234.
 *
 *   Clientes:      ana@rufood.com, bruno@rufood.com
 *   Restaurantes:  bella@rufood.com, kenzo@rufood.com, burger@rufood.com,
 *                  verde@rufood.com (fechado), tacos@rufood.com (lotado)
 *   Motoboys:      carlos@rufood.com (disponível), diego@rufood.com
 */
class DadosIniciais {

    static final String SENHA = "1234";

    private final Sistema sistema;

    DadosIniciais(Sistema sistema) {
        this.sistema = sistema;
    }

    void popular() throws RUFoodException {
        ServicoUsuario contas = sistema.getUsuarios();
        ServicoRestaurante rest = sistema.getRestaurantes();
        ServicoCliente cli = sistema.getClientes();
        ServicoMotoboy moto = sistema.getMotoboys();
        String validade = LocalDate.now().plusMonths(2).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        // ---------------- Restaurantes e cardápios ----------------
        Restaurante bella = contas.cadastrarRestaurante("Cantina Bella Napoli", "bella@rufood.com", SENHA,
                "11222333000181", "Italiana", "Ter a Dom, 18h às 23h30", "8", "Rua Halfeld, 820 - Centro", "2", "3");
        rest.adicionarItem(bella, "Pizza Margherita", "Molho de tomate San Marzano, muçarela de búfala e manjericão fresco.", "42,90", "Pizzas", true, false);
        rest.adicionarItem(bella, "Pizza Calabresa", "Calabresa artesanal fatiada, cebola roxa e azeitonas pretas.", "44,90", "Pizzas", true, false);
        rest.adicionarItem(bella, "Pizza Quatro Queijos", "Muçarela, gorgonzola, parmesão e provolone gratinados.", "49,90", "Pizzas", true, true);
        rest.adicionarItem(bella, "Lasanha Bolonhesa", "Massa fresca em camadas com ragu de carne cozido por 6 horas.", "38,50", "Massas", true, true);
        rest.adicionarItem(bella, "Nhoque ao Sugo", "Nhoque de batata artesanal com molho de tomate e parmesão.", "34,00", "Massas", true, false);
        rest.adicionarItem(bella, "Tiramisù", "Clássico italiano com mascarpone, café espresso e cacau.", "18,00", "Sobremesas", true, false);
        rest.adicionarItem(bella, "Refrigerante lata", "Coca-Cola, Guaraná ou Sprite - 350 ml.", "6,50", "Bebidas", true, false);
        rest.adicionarItem(bella, "Suco natural", "Laranja ou limão espremidos na hora - 500 ml.", "9,00", "Bebidas", false, false);
        rest.definirAberto(bella, true);
        rest.criarCupom(bella, "BELLA10", true, "10", validade);
        rest.criarCupom(bella, "PRIMEIRA", false, "8,00", validade);

        Restaurante kenzo = contas.cadastrarRestaurante("Sushi Kenzo", "kenzo@rufood.com", SENHA,
                "45678912000155", "Japonesa", "Todos os dias, 11h30 às 23h", "6", "Av. Rio Branco, 2100 - Alto dos Passos", "8", "6");
        rest.adicionarItem(kenzo, "Combo Kenzo 30 peças", "Sashimis, uramakis, hossomakis e niguiris do chef.", "89,90", "Combos", true, true);
        rest.adicionarItem(kenzo, "Combo Salmão 16 peças", "Seleção só de salmão fresco.", "59,90", "Combos", true, false);
        rest.adicionarItem(kenzo, "Gyoza (6 un.)", "Pastéis japoneses grelhados recheados de porco e legumes.", "24,90", "Entradas", true, false);
        rest.adicionarItem(kenzo, "Missoshiru", "Sopa de missô com tofu, cebolinha e alga wakame.", "12,00", "Entradas", true, false);
        rest.adicionarItem(kenzo, "Temaki Salmão", "Cone de alga com arroz, salmão e cebolinha.", "29,90", "Temakis", true, false);
        rest.adicionarItem(kenzo, "Chá gelado", "Chá verde com limão - 400 ml.", "7,50", "Bebidas", true, false);
        rest.definirAberto(kenzo, true);
        rest.criarCupom(kenzo, "KENZO15", true, "15", validade);

        Restaurante burger = contas.cadastrarRestaurante("Burger Lab", "burger@rufood.com", SENHA,
                "32165498000139", "Hambúrguer", "Seg a Sáb, 17h às 0h", "10", "Rua São João, 455 - São Mateus", "4", "9");
        rest.adicionarItem(burger, "Lab Classic", "Blend 180 g, cheddar inglês, picles e molho da casa no brioche.", "32,90", "Mais pedidos", true, true);
        rest.adicionarItem(burger, "Smash Duplo", "Dois smash de 90 g, queijo prato e cebola caramelizada.", "36,90", "Mais pedidos", true, false);
        rest.adicionarItem(burger, "Combo Lab", "Lab Classic + batata rústica + refrigerante.", "49,90", "Combos", true, false);
        rest.adicionarItem(burger, "Batata rústica", "Batatas com casca, alecrim e páprica defumada.", "16,90", "Acompanhamentos", true, false);
        rest.adicionarItem(burger, "Onion rings", "Anéis de cebola empanados na cerveja.", "18,90", "Acompanhamentos", true, false);
        rest.adicionarItem(burger, "Milkshake de Ovomaltine", "500 ml de pura felicidade.", "19,90", "Sobremesas", true, false);
        rest.definirAberto(burger, true);
        rest.criarCupom(burger, "LAB5", false, "5,00", validade);

        Restaurante verde = contas.cadastrarRestaurante("Verde Bowl", "verde@rufood.com", SENHA,
                "74185296000107", "Saudável", "Seg a Sex, 11h às 15h", "5", "Rua Santo Antônio, 1200 - Granbery", "1", "1");
        rest.adicionarItem(verde, "Bowl Mediterrâneo", "Quinoa, grão-de-bico, pepino, tomate, feta e homus.", "34,90", "Bowls", true, true);
        rest.adicionarItem(verde, "Bowl Teriyaki", "Arroz integral, frango teriyaki, edamame e gergelim.", "36,90", "Bowls", true, false);
        rest.adicionarItem(verde, "Suco Verde", "Couve, maçã, gengibre e hortelã.", "11,00", "Bebidas", true, false);
        // fica fechado para demonstrar a sinalização na busca

        Restaurante tacos = contas.cadastrarRestaurante("Tacos del Barrio", "tacos@rufood.com", SENHA,
                "96325874000198", "Mexicana", "Qua a Dom, 18h às 23h", "1", "Av. Independência, 3000 - Cascatinha", "12", "2");
        rest.adicionarItem(tacos, "Tacos al Pastor (3 un.)", "Porco marinado, abacaxi grelhado e coentro.", "31,90", "Tacos", true, true);
        rest.adicionarItem(tacos, "Burrito de Carne", "Tortilha recheada com carne, feijão, arroz e guacamole.", "34,90", "Burritos", true, false);
        rest.adicionarItem(tacos, "Nachos Supremos", "Totopos, cheddar, jalapeño, pico de gallo e sour cream.", "28,00", "Entradas", true, false);
        rest.definirAberto(tacos, true);

        // ---------------- Clientes ----------------
        Cliente ana = contas.cadastrarCliente("Ana Souza", "ana@rufood.com", SENHA, "52998224725",
                "Rua Halfeld, 100 - Centro", "5", "1");
        cli.adicionarCredito(ana, "480,00");
        Cliente bruno = contas.cadastrarCliente("Bruno Lima", "bruno@rufood.com", SENHA, "11144477735",
                "Rua Benjamin Constant, 77 - Centro", "7", "4");
        cli.adicionarCredito(bruno, "320,00");

        // ---------------- Motoboys ----------------
        Motoboy carlos = contas.cadastrarMotoboy("Carlos Mendes", "carlos@rufood.com", SENHA, "12345678909",
                "Honda CG 160 - RFD1A23", "8,00", "10");
        moto.definirDisponivel(carlos, true);
        contas.cadastrarMotoboy("Diego Rocha", "diego@rufood.com", SENHA, "98765432100",
                "Yamaha Factor 150 - JFR2B34", "15,00", "6");

        // ---------------- Pedidos de exemplo ----------------
        // 1) Bruno no Burger Lab: entregue e avaliado (gera média e extrato)
        Carrinho carrinho = new Carrinho();
        carrinho.adicionar(burger.buscarItem(1), 2);
        carrinho.adicionar(burger.buscarItem(4), 1);
        Pedido p1 = cli.realizarPedido(bruno, burger, carrinho, "LAB5");
        rest.aceitarPedido(burger, p1);
        moto.assumirEntrega(carlos, p1);
        moto.confirmarRetirada(carlos, p1);
        moto.encerrarEntrega(carlos, p1, p1.getCodigoEntrega());
        cli.avaliar(bruno, p1, 5, 5, "5,00");

        // 2) Ana na Bella Napoli: entregue, aguardando avaliação da Ana
        carrinho.adicionar(bella.buscarItem(3), 1);
        carrinho.adicionar(bella.buscarItem(6), 2);
        Pedido p2 = cli.realizarPedido(ana, bella, carrinho, "BELLA10");
        rest.aceitarPedido(bella, p2);
        moto.assumirEntrega(carlos, p2);
        moto.confirmarRetirada(carlos, p2);
        moto.encerrarEntrega(carlos, p2, p2.getCodigoEntrega());

        // 3) Bruno no Sushi Kenzo: aceito e em preparo, disponível para os motoboys
        carrinho.adicionar(kenzo.buscarItem(1), 1);
        carrinho.adicionar(kenzo.buscarItem(6), 2);
        Pedido p3 = cli.realizarPedido(bruno, kenzo, carrinho, "");
        rest.aceitarPedido(kenzo, p3);

        // 4) Ana no Tacos del Barrio: aguardando aceite (deixa o restaurante lotado, limite 1)
        carrinho.adicionar(tacos.buscarItem(1), 2);
        cli.realizarPedido(ana, tacos, carrinho, "");

        // 5) Ana no Sushi Kenzo: Carlos está a caminho (Ana precisa informar o código)
        carrinho.adicionar(kenzo.buscarItem(5), 2);
        carrinho.adicionar(kenzo.buscarItem(3), 1);
        Pedido p5 = cli.realizarPedido(ana, kenzo, carrinho, "KENZO15");
        rest.aceitarPedido(kenzo, p5);
        moto.assumirEntrega(carlos, p5);
        moto.confirmarRetirada(carlos, p5);

    }
}
