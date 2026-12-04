ALTER TABLE projetos ADD COLUMN uuid UUID DEFAULT gen_random_uuid();

CREATE TABLE avaliacoes(
                           id serial not null primary key,
                           uuid UUID DEFAULT gen_random_uuid(),
                           nota double precision not null,
                           comentario text not null
);