--liquibase formatted sql
--changeset enrique.illan:241025_1143
--context

CREATE TABLE public.codigo_nombramiento (
    id_codigo_nombramiento  serial4 NOT NULL,
	codigo varchar(250) NOT NULL,
	descripcion varchar(500) NOT NULL,
	CONSTRAINT devengado_pkey PRIMARY KEY (id_codigo_nombramiento)
);