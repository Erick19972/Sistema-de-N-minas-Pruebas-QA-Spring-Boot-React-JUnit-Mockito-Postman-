--liquibase formatted sql
--changeset alexis.navarro
--context

CREATE TABLE public.movimientos_fup
(
    id_movimientos serial NOT NULL,
    fup_id integer,
    tipo_movimiento_id character varying,
    clave_federal character varying,
    puesto character varying,
    cat character varying,
    desde character varying,
    hasta character varying,
    documentacion_anexa text,
    PRIMARY KEY (id_movimientos),
    FOREIGN KEY (fup_id)
        REFERENCES public.fup (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID,
    FOREIGN KEY (tipo_movimiento_id)
        REFERENCES public.tipo_movimiento (id_tipo_movimiento) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID
);