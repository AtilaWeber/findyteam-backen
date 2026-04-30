-- Cria a tabela de ligação entre grupos e categorias (Categoria)
-- Necessário porque o projeto está com quarkus.hibernate-orm.database.generation=validate

CREATE TABLE IF NOT EXISTS grupos_categorias (
    id_grupo        BIGINT      NOT NULL,
    categoria       VARCHAR(60) NOT NULL,

    criado_em       TIMESTAMP   NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP   NULL,
    atualizado_por  BIGINT      NULL,

    CONSTRAINT pk_grupos_categorias PRIMARY KEY (id_grupo, categoria),
    CONSTRAINT fk_grupos_categorias_grupo FOREIGN KEY (id_grupo) REFERENCES grupos(id) ON DELETE CASCADE,
    CONSTRAINT fk_grupos_categorias_atualizado_por FOREIGN KEY (atualizado_por) REFERENCES usuarios(id)
);

CREATE INDEX IF NOT EXISTS ix_grupos_categorias_grupo ON grupos_categorias(id_grupo);
CREATE INDEX IF NOT EXISTS ix_grupos_categorias_categoria ON grupos_categorias(categoria);
