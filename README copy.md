# RUFood — Sistema de venda de comidas

Trabalho de Orientação a Objetos (DCC025) — UFJF

**Autores**
- André Felipe Vargas de Moraes — Matrícula: 202376001
- Dyanna Vasconcelos Azevedo — Matrícula: 202235002

Sistema desktop em Java (Swing) com três perfis de usuário — **Cliente**, **Restaurante** e **Motoboy** — e
persistência em arquivos texto.

---

## 1. Como compilar e executar

Requisito: **JDK 17 ou superior** (testado com JDK 21). Funciona igual no Windows e no Linux.

```bash
# compilar e gerar o .jar executável
mvn clean package

# executar
java -jar target/rufood.jar

# ou, direto pelo Maven
mvn exec:java
```

No **NetBeans**: *File > Open Project* e escolher a pasta `RUFood` (o NetBeans reconhece o `pom.xml`). Depois é
só clicar em *Run*.

### Dados e contas de demonstração

Na primeira execução o programa cria a pasta `dados/` (ao lado de onde foi executado) com contas e pedidos de
exemplo, para facilitar a apresentação. **Todas as senhas são `1234`.**

| Perfil       | E-mail               | Situação inicial                                  |
|--------------|----------------------|---------------------------------------------------|
| Cliente      | `ana@rufood.com`     | 1 entrega a caminho e 1 pedido para avaliar        |
| Cliente      | `bruno@rufood.com`   | pedido em preparo                                  |
| Restaurante  | `bella@rufood.com`   | aberto, com cardápio, pratos do dia e cupons       |
| Restaurante  | `kenzo@rufood.com`   | aberto                                             |
| Restaurante  | `burger@rufood.com`  | aberto                                             |
| Restaurante  | `verde@rufood.com`   | **fechado** (para mostrar a sinalização)           |
| Restaurante  | `tacos@rufood.com`   | **lotado** (limite 1) com pedido aguardando aceite |
| Motoboy      | `carlos@rufood.com`  | disponível, com entrega em andamento               |
| Motoboy      | `diego@rufood.com`   | indisponível                                       |

Para começar do zero, basta apagar a pasta `dados/`.

---

## Divisão do trabalho

Cada arquivo `.java` tem, no cabeçalho, a linha **"Desenvolvido por"** com quem fez aquela parte.

| Quem | O que fez | Pastas / arquivos |
|---|---|---|
| **André Felipe Vargas de Moraes** | Regras de negócio, dados e telas do Cliente | `Main.java`, `excecao/`, `util/`, `modelo/`, `persistencia/`, `servico/`, `visao/cliente/` (64 arquivos) |
| **Dyanna Vasconcelos Azevedo** | Interface gráfica, login/cadastro e telas do Restaurante e do Motoboy | `visao/JanelaPrincipal.java`, `visao/componentes/`, `visao/base/`, `visao/acesso/`, `visao/restaurante/`, `visao/motoboy/` (62 arquivos) |

---

## 2. Organização das pastas

```
RUFood/
├── pom.xml                          arquivo de build do Maven
├── README.md
├── docs/                            diagramas de classes (.png, .svg e fonte .dot)
└── src/main/java/br/ufjf/rufood/
    ├── Main.java                    ponto de entrada
    ├── excecao/                     exceções verificadas do sistema (RUFoodException e filhas)
    ├── util/                        Validador (CPF, CNPJ, valores...) e Formatador (R$, datas)
    ├── modelo/                      classes de domínio
    │   ├── Usuario, UsuarioAvaliavel, Endereco, Identificavel, Avaliavel
    │   ├── cliente/                 Cliente, Carrinho
    │   ├── restaurante/             Restaurante, ItemCardapio, Cupom, CupomValorFixo, CupomPercentual
    │   ├── motoboy/                 Motoboy
    │   └── pedido/                  Pedido, ItemPedido, Avaliacao, ResumoPedido, CalculadoraFrete
    │       └── situacao/            SituacaoPedido e as 5 situações
    ├── persistencia/                Repositorio<T>, ArquivoTexto<T>, BancoDados, Linha
    │   └── conversor/               um conversor por entidade gravada
    ├── servico/                     regras de negócio (ServicoCliente, ServicoRestaurante, ServicoMotoboy...)
    └── visao/                       interface gráfica (Swing)
        ├── JanelaPrincipal          janela do programa (troca entre login e telas dos perfis)
        ├── componentes/             peças da interface: botões, campos, cartões, modais, pintura em aquarela...
        ├── acesso/                  login e cadastro
        ├── base/                    estrutura comum das telas (TelaUsuario, Pagina, CartaoPedido, PaginaPerfil)
        ├── cliente/                 telas do Cliente
        ├── restaurante/             telas do Restaurante
        └── motoboy/                 telas do Motoboy
```

A divisão em camadas é: **visao** (telas) → **servico** (regras) → **modelo** (dados) e **persistencia**
(arquivos). As telas nunca validam nem gravam nada diretamente: sempre chamam um serviço.

---

## 3. Onde cada critério de avaliação aparece

| Critério | Onde está |
|---|---|
| **Herança** | `Usuario` → `UsuarioAvaliavel` → `Restaurante`/`Motoboy`; `Usuario` → `Cliente`; `Cupom` → `CupomValorFixo`/`CupomPercentual`; `SituacaoPedido` → 5 situações; `Servico` → 4 serviços; `RUFoodException` → 8 exceções; `TelaUsuario` → 3 telas; `Pagina` → 18 páginas (passando pela abstrata `PaginaPerfil`); `Cartao` → `CartaoPedido`, `CartaoItem`, `CartaoRestaurante`, `CartaoNumero` |
| **Polimorfismo** | `cupom.calcularDesconto(subtotal)` (cada tipo calcula do seu jeito); `situacao.aceitar()/concluirEntrega()` (cada situação só permite as transições válidas); `usuario.getTipo()`/`getDocumentoFormatado()`; `pagina.montar()`/`getTitulo()`; `paintComponent` sobrescrito nos componentes Swing |
| **Classes abstratas** | `Usuario`, `UsuarioAvaliavel`, `Cupom`, `SituacaoPedido`, `Servico`, `TelaUsuario`, `Pagina`, `PaginaPerfil` |
| **Interfaces** | `Identificavel`, `Avaliavel` (com constantes), `ConversorLinha<T>`, `FiltroPedido`, `CampoComErro`, `Acao`, `Interruptor.Ouvinte`, `SeletorSegmentado.Ouvinte`; uso de `ActionListener`, `MouseListener`, `KeyListener`, `FocusListener`, `Icon`, `Scrollable` do Swing |
| **Generics** | `Repositorio<T extends Identificavel>`, `ArquivoTexto<T>`, `ConversorLinha<T>`, métodos genéricos `Ui.esticar`, `Ui.esquerda`, `Ui.margem` |
| **Coleções / estruturas de dados** | `HashMap` no repositório (busca por id em tempo constante) e no `Formulario` (nome do campo → componente); `Map<LocalDate, List<Pedido>>` no extrato diário; `List` para cardápio, cupons, itens; cópias defensivas nos getters |
| **Tratamento de exceções** | exceções **verificadas** próprias (`SaldoInsuficienteException`, `TransicaoInvalidaException`, `CupomInvalidoException`...); `try/catch/finally` na leitura/gravação; a interface mostra o erro no campo exato (`DadoInvalidoException.getCampo()`) |
| **Arquivos** | `dados/usuarios.txt`, `itens.txt`, `cupons.txt`, `pedidos.txt` em UTF-8, lidos com `BufferedReader` e gravados com `PrintWriter`; fechamento no `finally`; linhas corrompidas são ignoradas com aviso |
| **Validação** | `Validador`: nome com mais de 1 caractere, CPF e CNPJ pelos dígitos verificadores, e-mail, valores e quantidades positivos, datas reais (`31/02` é rejeitado), campos obrigatórios |
| **Atributos/métodos estáticos** | `Validador`, `Formatador`, `CalculadoraFrete`, `SituacaoPedido.criarPorNome(...)`, constantes `TIPO` e `NOME` |
| **Encapsulamento** | atributos privados, setters que validam, saldo só muda por `adicionarCredito`/`debitar`/`estornar` |
| **GUI** | Swing com componentes próprios (herdando de `JButton`, `JTextField`, `JPanel`, `JComponent`), layouts `BorderLayout`, `GridLayout`, `FlowLayout`, `BoxLayout`, tratamento de eventos, pintura própria com `Graphics2D` e `javax.swing.Timer` para a notificação sumir sozinha |
| **Diagrama de classes** | pasta `docs/` |

---

## 4. Regras de negócio implementadas

**Gerais**
- Situações do pedido: *Aguardando aceite → Em preparo → Em entrega → Entregue*, ou *Recusado*. Qualquer mudança
  fora dessa ordem lança `TransicaoInvalidaException` (ex.: encerrar a entrega de um pedido em preparo).
- Cada usuário vê a sua lista de pedidos com a situação atual.
- Ao entrar, o usuário vê primeiro o que aguarda uma ação sua (contadores no menu lateral).
- Pagamento só com saldo: o total é debitado ao confirmar; sem saldo, o pedido não é criado; se o restaurante
  recusar, o valor volta ao saldo.
- Distância de Manhattan `|x1 − x2| + |y1 − y2|` e frete de R$ 5,00 + R$ 1,50/km (exemplo da especificação:
  (2,3) → (5,1) = 5 km = R$ 12,50).
- Volume do pedido = quantidade total de itens.

**Cliente** — busca por nome ou tipo de comida; cardápio por seções com pratos do dia em destaque; restaurantes
fechados/lotados sinalizados e bloqueados; itens indisponíveis não podem ser adicionados; cupom do próprio
restaurante e dentro da validade; resumo com itens, desconto e frete antes de pagar; recarga simulada e histórico de transações (pedidos, gorjetas e estornos); código de
entrega de 4 dígitos; avaliação de 1 a 5 estrelas do restaurante e do motoboy com gorjeta opcional; média exibida
junto ao nome.

**Restaurante** — cadastro, edição e remoção de itens (nome, descrição, preço, seção, disponível, prato do dia);
tipo de comida, horário informativo, aberto/fechado e limite de pedidos em andamento; aceitar/recusar pedidos;
cupons de valor fixo ou percentual com validade.

**Motoboy** — disponível/indisponível, frete mínimo e volume máximo; lista de pedidos aceitos, sem entregador e
compatíveis (com retirada, entrega, distância e frete); um pedido só pode ter um motoboy; encerramento só com o
código correto; extrato por dia com frete e gorjeta.

**Contas** — todos os perfis criam, editam e removem a própria conta (remoção bloqueada se houver pedido em
andamento).

---

## 5. Observações sobre escolhas de implementação

- **Dinheiro em `BigDecimal`** (construído sempre a partir de `String`), como recomendado na aula de Diagrama de
  Classes: `double` não representa centavos com exatidão.
- **Datas** com `java.time.LocalDate`/`LocalDateTime` (validade do cupom, data do pedido e da entrega).
- **Visual em aquarela com cara de comida**: cores leves (papel creme, tinta marrom, um tom terracota para as
  ações principais) e desenhos de comida feitos em código. A classe `Aquarela` pinta as manchas de tinta (formas
  irregulares em camadas transparentes e textura de papel) e a classe `DesenhoComida` usa essas manchas com um
  contorno "a nanquim" para desenhar pizza, sushi, hambúrguer, batata, taco, massa, sopa, salada, sobremesa e
  bebida. O desenho é escolhido pelo nome do item, pela seção do cardápio ou pelo tipo do restaurante — então um
  item novo cadastrado pelo restaurante também ganha ilustração. Tudo com `Graphics2D` e sobrescrita de
  `paintComponent` (herança); não há bibliotecas externas nem imagens: o `pom.xml` não tem dependências.
- **Sem animações**: botões, menus, abas e janelas mudam na hora, sem efeitos de transição. O estado de "mouse em
  cima" dos botões vem do próprio modelo do `JButton` (`getModel().isRollover()`).
- **Interface simples**: textos grandes, um botão principal por tela, menu lateral com contadores do que precisa
  de atenção e mensagens de erro em português ao lado do campo errado. Na tela de entrada há botões que
  preenchem as contas de teste com um clique.
- **Ícones** desenhados em código (classe `Icone`, que implementa `javax.swing.Icon`), sem arquivos de imagem.
- **Janela comum do sistema operacional** (com os botões de minimizar, maximizar e fechar de sempre), para
  quem não tem costume com computador não estranhar.
- As senhas ficam em texto no arquivo `usuarios.txt`: criptografia não faz parte do conteúdo da disciplina.
