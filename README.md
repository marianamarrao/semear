# Semear

Sistema web para uma escola registrar notas, chamada e conteúdo das aulas, e emitir boletins e atas.

**Situação:** em construção. Por enquanto há só a base: o servidor responde se está no ar e se o banco funciona, e uma página mostra esse estado.

## O que vai fazer

- Professores lançam notas, fazem a chamada e registram o conteúdo das aulas.
- A secretaria cuida dos cadastros, abona faltas, fecha turmas e emite boletins.
- A coordenação corrige, reabre turmas e registra as decisões do conselho.
- Toda mudança de nota fica no histórico, com quem mudou e quando.

## Tecnologia proposta

React com TypeScript na tela, Spring Boot no servidor e PostgreSQL no banco. Camadas, modelo de dados e diagramas estão em [docs/arquitetura.md](docs/arquitetura.md).

## Dados

Aqui não entra dado real de escola, aluno ou professor. Todo exemplo é inventado: a escola é a "Escola Exemplo", e todo aluno fictício tem o sobrenome "Exemplo".

## Segurança

Achou uma falha? Veja [SECURITY.md](SECURITY.md) e não abra uma issue pública.

## Licença

[MIT](LICENSE)
