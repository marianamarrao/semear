-- Ponto de partida do schema (T-AZ-05). Sem tabela de domínio: as tabelas
-- chegam com a spec 013. O Flyway guarda o histórico em flyway_schema_history,
-- e o Hibernate nunca cria nem altera tabela sozinho.
COMMENT ON SCHEMA public IS 'Semear';
