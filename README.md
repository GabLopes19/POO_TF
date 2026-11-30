# POO_TF
Trabalho Final da disciplina de Programação Orientada a Objetos

Fichário de RPG em Java: o jogador cria e edita fichas de personagem, e pode imprimir, salvar em PDF ou exportar para Word/Google Docs.

## Como executar
```
cd src
javac *.java
java App
```
Na primeira execução são carregados 10 personagens de exemplo. Ao salvar (ícone de disquete), os dados vão para
`personagens.txt`, `acoes.txt` e `itens.txt`, e as fotos ficam na pasta `fotos/` (tudo na pasta onde o programa foi executado).

## O que o jogador pode editar na ficha
- **Foto do avatar:** escolhida no cadastro ou depois, na ficha ("Adicionar/Trocar foto" ou clicando no retrato).
- **Identidade:** nome, raça e nível (botões − e + ou digitando). O nível máximo é 20: o botão + fica
  desativado no 20, e digitar um valor maior mostra um aviso (`NivelInvalidoException`).
- **Atributos:** Força, Inteligência, Defesa e Destreza (0 a 10, botões − e +).
- **PV e Mana:** o máximo é calculado sozinho; o valor atual é ajustado com as setas ‹ ›. As fórmulas ficam no
  canto inferior esquerdo da ficha.
- **Ações:** nome, dano (texto livre, ex.: `2d6 + FOR`), custo de mana e descrição, até 8 por personagem. Ficam na
  mesma tela dos atributos.
- **Inventário:** itens com nome, valor em moedas e descrição; a capacidade é **2 + Força** (diminuir a Força com a mochila cheia é bloqueado).

## Regras de PV e Mana
| Grupo | Classes | PV | Mana | Por nível |
|---|---|---|---|---|
| `Combatente` | Guerreiro, Paladino | 20 + FOR | 6 + INT | +4 PV, +2 Mana |
| `Especialista` | Assassino, Atirador | 16 + FOR | 8 + INT | +3 PV, +3 Mana |
| `Mago` | Mago | 12 + FOR | 10 + INT | +2 PV, +4 Mana |

## Exportar a ficha
- **Imprimir / salvar em PDF:** abre a janela de impressão do sistema. Para gerar PDF, escolha
  *Microsoft Print to PDF* (Windows) ou *Salvar como PDF* (macOS/Linux). A ficha cabe em uma página A4.
- **Exportar para Word / Docs:** gera um `.docx`. Ele abre direto no Word. Para usar no Google Docs, envie o arquivo
  ao Google Drive e escolha *Abrir com → Google Docs*.

## Estrutura
| Arquivo | Papel |
|---|---|
| `Personagem` | Superclasse abstrata: atributos, cálculo de PV/Mana, ações, inventário e foto |
| `Combatente`, `Especialista` | Classes abstratas intermediárias com os números de PV/Mana de cada grupo |
| `Guerreiro`, `Paladino`, `Assassino`, `Atirador`, `Mago` | Classes concretas (tipo e ações sugeridas) |
| `Acao` | Ação criada pelo jogador (nome, dano, custo, descrição) |
| `NivelInvalidoException` | Exceção própria lançada quando o nível sai de 1–20 |
| `Fotos` | Copia, carrega e desenha as fotos de avatar |
| `Raca` | Enum com as raças |
| `Inventario`, `Item` (com descrição) | Lista de itens do personagem (a capacidade é calculada em `Personagem`) |
| `Fichario` | Coleção de personagens, com buscas e estatísticas feitas com streams |
| `Persistencia` | Leitura e gravação em arquivos texto |
| `ImpressaoFicha` | Implementa `Printable` e desenha a ficha para impressão/PDF |
| `ExportadorDocx` | Gera o `.docx` usando apenas `java.util.zip` |
| `JanelaPrincipal` | Barra de ícones, lista com busca e ficha do personagem selecionado |
| `PainelFicha` | Ficha editável (aba "Ficha e ações" e aba "Inventário") |
| `JanelaCadastro`, `JanelaAcao`, `JanelaItem`, `JanelaEstatisticas` | Janelas auxiliares (`JDialog`) |
| `Tema` | Paleta de cores, fontes e utilidades de desenho |
| `PainelCartao`, `PainelRolavel`, `BotaoTema`, `BotaoRail`, `BotaoAba`, `BarraRecurso`, `ControleRecurso`, `SeletorNumero`, `SeloHexagonal`, `Faixa`, `Avatar`, `Retrato`, `CelulaPersonagem` | Componentes visuais próprios: herdam de `JComponent`/`JPanel`/`JButton` e sobrescrevem `paintComponent` |

## Requisitos do enunciado
| Requisito | Onde |
|---|---|
| 1–2. Interface gráfica, janela principal + auxiliares | `JanelaPrincipal` + 4 `JDialog` |
| 3. Coleções e programação funcional | `Fichario` (`ArrayList` + `stream`, `filter`, `mapToInt`, `average`, `sorted`); `List<Acao>` e `List<Item>` |
| 4a. Hierarquia com ≥ 2 especializações | `Personagem` → `Combatente`/`Especialista`/`Mago` → 5 classes concretas |
| 4b. Coleção das classes de domínio | `List<Personagem>` em `Fichario` |
| 5. Tema com dados numéricos | Atributos, nível, PV, Mana, capacidade do inventário, custo das ações, valor dos itens |
| 6. Arquivos texto | `Persistencia` → `personagens.txt`, `acoes.txt`, `itens.txt` |
| 7. Dados de exemplo | `Persistencia.carregarExemplos` |
| 8a. Visualizar todos | Lista lateral + ficha de cada personagem |
| 8b. Procurar | Busca por nome ao digitar + filtro de classe |
| 8c. Cadastrar | `JanelaCadastro` (com prévia dos cálculos) |
| 8d. Estatísticas (total, por tipo, soma, média) | `JanelaEstatisticas` (ícone de gráfico na barra lateral), com os cálculos do `Fichario` |
| 8e. Funcionalidade extra | Ficha editável com ações personalizadas, foto de avatar e exportação para PDF e Word/Docs |

Diagrama de classes: ver `diagrama-classes.md`.
