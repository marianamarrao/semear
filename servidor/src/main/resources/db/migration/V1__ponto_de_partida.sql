-- Ponto de partida do schema. Sem tabela de domínio: as tabelas chegam
-- depois. O Flyway guarda o histórico em flyway_schema_history,
-- e o Hibernate nunca cria nem altera tabela sozinho.
COMMENT ON SCHEMA public IS 'Semear';
