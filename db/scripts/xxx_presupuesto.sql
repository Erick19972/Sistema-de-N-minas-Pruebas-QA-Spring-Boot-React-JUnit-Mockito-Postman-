--liquibase formatted sql
--changeset alexis.navarro
--context

CREATE TABLE public.presupuesto
(
    id serial NOT NULL,
    presupuesto double precision,
    PRIMARY KEY (id)
);