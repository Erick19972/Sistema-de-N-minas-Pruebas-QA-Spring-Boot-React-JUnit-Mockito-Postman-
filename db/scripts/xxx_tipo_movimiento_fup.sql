--liquibase formatted sql
--changeset alexis.navarro
--context

CREATE TABLE public.tipo_movimiento_fup
(
    id_tipo_movimiento_fup serial NOT NULL,
    fup_id integer,
    tipo_movimiento character varying,
    motivo_movimiento character varying,
    codigo_plaza character varying,
    unidad integer,
    subi integer,
    clave_federal character varying,
    horas integer,
    codigo character varying,
    desde character varying,
    hasta character varying,
    PRIMARY KEY (id_tipo_movimiento_fup),
    FOREIGN KEY (fup_id)
        REFERENCES public.fup (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID
);