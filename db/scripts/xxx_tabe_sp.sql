--liquibase formatted sql
--changeset alfredo.sierra
--context

ALTER TABLE IF EXISTS public.tabe_sp
    ADD COLUMN plaza_presupuestal VARCHAR(100),
    ADD COLUMN centro_trabajo_id integer,
    ADD COLUMN desde character varying,
    ADD COLUMN hasta character varying,
    ADD FOREIGN KEY (centro_trabajo_id)
    REFERENCES public.tipo_centro_trabajo (id_tipo_centro) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
