--liquibase formatted sql
--changeset alexis.navarro
--context

CREATE TABLE public.recurso_fup
(
    id_recurso serial NOT NULL,
    fup_id integer,
    numero_empleado integer,
    tipo_nomina character varying,
    rfc character varying,
    curp character varying,
    primer_apellido character varying,
    segundo_apellido character varying,
    nombre character varying,
    motivo character varying,
    desde character varying,
    hasta character varying,
    PRIMARY KEY (id_recurso),
    FOREIGN KEY (fup_id)
        REFERENCES public.fup (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID
);