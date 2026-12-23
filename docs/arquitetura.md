# Arquitetura

Visão geral para quem vai programar. Por enquanto só a base está pronta, e o resto é proposta: as escolhas podem mudar até a primeira versão.

## Visão geral

```mermaid
flowchart LR
  P[Navegador<br/>React e TypeScript] -- HTTPS, cookie de sessão --> A[Aplicação única<br/>Spring Boot em contêiner]
  A -- usuário sem poder sobre o histórico --> B[(PostgreSQL)]
  O[Rotina de cópia] -- usuário só de leitura --> B
  O -- arquivo criptografado --> D[Local separado]
  G[Este repositório] -- check verde --> T[Ambiente de teste<br/>dados fictícios]
  G -- aprovação manual --> A
```

- São três partes separadas: a tela (`tela/`), a API (`servidor/`) e o banco. A tela só conversa com a API, e só a API conversa com o banco.
- Tela e API são publicadas juntas, no mesmo endereço. Isso evita uma porta a mais e deixa o acesso mais simples de proteger.
- Teste e produção têm banco, credenciais e contas separados. Teste nunca recebe dado real.
- A identidade da escola (nome, endereço, logotipo, modelos e textos) chega por configuração privada. Sem ela, o sistema mostra "Escola Exemplo".

## Camadas do servidor

| camada | responsabilidade | não pode |
| --- | --- | --- |
| web | receber, validar formato, responder | ter regra de negócio |
| aplicação | permissão, transação, ordem dos passos | montar SQL com texto digitado |
| domínio | nota, cálculo, frequência, situação | importar web ou banco |
| dados | consultas e gravação | decidir permissão |

Um módulo por assunto: acesso, cadastros, notas, aulas, abonos, calculo, fechamento, boletim, conselho e privacidade. Um módulo usa o outro pela camada de aplicação, nunca pela tabela alheia.

## Tela

- Páginas, componentes, serviços e tipos em pastas separadas. Só os serviços falam com a API.
- TypeScript estrito, sem `any`. Uma página por rota, carregada sob demanda.
- Toda operação mostra carregando, sucesso ou erro. Rota privada na tela é conforto; quem protege é o servidor.
- `localStorage` guarda só preferência de tema, com número de versão.
- WCAG 2.1 AA: teclado, foco visível, foco devolvido ao fechar popup, contraste e textos para leitor de tela.

## Modelo conceitual

O modelo lógico, em terceira forma normal, com tipos, chaves e verificações, virá antes da primeira tabela.

```mermaid
erDiagram
  ANO_LETIVO ||--|{ TRIMESTRE : tem
  ANO_LETIVO ||--o{ TURMA : tem
  TURMA }|--|{ SERIE : junta
  ALUNO ||--o{ MATRICULA : tem
  TURMA ||--o{ MATRICULA : recebe
  SERIE ||--o{ MATRICULA : define
  CONTA ||--o{ ATRIBUICAO : leciona
  TURMA ||--o{ ATRIBUICAO : tem
  MATERIA ||--o{ ATRIBUICAO : tem
  MATRICULA ||--o{ LANCAMENTO : recebe
  ITEM_AVALIACAO ||--o{ LANCAMENTO : mede
  MATERIA ||--o{ LANCAMENTO : tem
  TRIMESTRE ||--o{ LANCAMENTO : agrupa
  TURMA ||--o{ AULA : tem
  MATERIA ||--o{ AULA : tem
  AULA ||--o{ PRESENCA : registra
  MATRICULA ||--o{ PRESENCA : tem
  ABONO ||--|{ ABONO_AULA : cobre
  PRESENCA ||--o| ABONO_AULA : recebe
  ABONO ||--o| ATESTADO : comprova
  TURMA ||--o{ FECHAMENTO : tem
  TRIMESTRE ||--o{ FECHAMENTO : trava
  MATRICULA ||--o{ BOLETIM : emite
  MATRICULA ||--o{ RECUPERACAO_FINAL : faz
  MATRICULA ||--o| DECISAO_CONSELHO : recebe
  TURMA ||--o{ ATA : gera
```

**Nomes:** tabelas e colunas em português, minúsculas, sem acento, no singular e com `_`. Chave primária `id`, chave estrangeira `<tabela>_id`, data e hora terminam em `_em`, verificação `ck_`, unicidade `uq_`, índice `ix_`.

**Onde mora cada regra:** cálculo no domínio, com teste puro. O banco garante limites, unicidade, histórico e travas. Média nunca é gravada como lançamento.

## Casos de uso

```mermaid
flowchart LR
  prof([Professor]) --> n[Lançar notas] & c[Fazer chamada e conteúdo] & r[Pedir reabertura]
  sec([Secretaria]) --> cad[Cadastrar] & ab[Abonar faltas] & f[Fechar turma] & bol[Emitir boletim]
  coo([Coordenação]) --> n2[Corrigir notas e chamada] & ab & re[Reabrir e responder pedidos] & con[Registrar conselho] & ata[Gerar ata]
  adm([Administrador]) --> pes[Convidar pessoas e escolher grupos]
```

## Do lançamento ao boletim

```mermaid
flowchart TD
  a[Professor lança notas e chamada] --> b{Falta nota ou chamada?}
  b -- sim --> a
  b -- não --> c[Secretaria fecha a turma]
  c --> d[Secretaria emite o boletim]
  d --> e{Professor achou erro?}
  e -- não --> z[Fim]
  e -- sim --> g[Pede reabertura com motivo]
  g --> h{Coordenação aprova?}
  h -- não --> z
  h -- sim --> i[Só o pedido é liberado e corrigido]
  i --> j[Boletim fica desatualizado] --> d
```

## Do abono à frequência

```mermaid
flowchart TD
  a[Chamada concluída com falta] --> b[Secretaria escolhe dias ou horário]
  b --> c{Precisa de atestado?}
  c -- não --> f[Grava o abono]
  c -- já chegou --> d[Registra os dados do atestado, sem o arquivo] --> f
  c -- ainda não --> e[Entra em Atestado a receber] --> f
  f --> g[Recalcula a frequência]
  g --> h{Boletim já emitido?}
  h -- sim --> i[Marca como desatualizado]
  h -- não --> j[Fim]
```

## Integração e entrega

Proposta, a montar junto com o primeiro código:

```mermaid
flowchart LR
  pr[Pull request] --> t[Testes e cobertura] --> s[Análise no Sonar] --> m[Merge na main]
  m --> te[Publica no teste] --> a{Uma pessoa aprova} --> p[Publica em produção]
```

- Sem teste verde não há merge nem publicação.
- Pelo menos 70% de cobertura no código novo, e achado grave de segurança bloqueia.
- Versão das ações fixada, tempo limite em cada job e segredo só no job que precisa.
- Código de um pull request nunca roda com segredo de publicação.

## Práticas adotadas desde o primeiro código

- Imagem Docker em etapas, com usuário sem privilégio e memória do Java limitada ao contêiner.
- Banco fora do ar responde 503 com mensagem clara, sem detalhe interno.
- Um erro numa tela mostra um aviso com "tentar novamente", nunca uma página em branco.
- Carregamento e erro são anunciados ao leitor de tela por um componente único.
- Limite de tentativas no acesso.
- Mensagens de commit no padrão Conventional Commits.

## Limites conhecidos

- A aplicação precisa caber em 512 MB de memória.
- Há um servidor reserva, também gratuito, em outro fornecedor e sem dados reais no dia a dia. Numa queda, restaura-se nele a última cópia e troca-se o endereço. A troca é manual.
- Kubernetes, filas e bancos extras podem entrar, só com ferramentas gratuitas e, no começo, na máquina de quem desenvolve e com dados fictícios. A produção continua com um contêiner e um banco, para caber na memória.
