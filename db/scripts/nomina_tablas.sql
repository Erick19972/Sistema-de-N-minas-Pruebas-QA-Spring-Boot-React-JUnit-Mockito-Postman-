--- Percepciones

CREATE TABLE public.nomina_concepto_percepciones (
  id serial NOT NULL,
  --empleado_id integer,
  clave_tipo_percepcion character varying(100) COLLATE pg_catalog."default",
  clave_interna character varying(50) COLLATE pg_catalog."default",
  concepto character varying(150) COLLATE pg_catalog."default",
  monto_gravado double precision,
  monto_exento double precision,
  tipo_nomina_id integer,
  tipo_calculo_id integer,
  CONSTRAINT nomina_concepto_percepciones_pk PRIMARY KEY (id)
) ;

/*
ALTER TABLE IF EXISTS public.nomina_concepto_percepciones
    ADD CONSTRAINT nomina_empleado_percepciones_fk FOREIGN KEY (empleado_id)
    REFERENCES public.empleado (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;*/

CREATE TABLE public.nomina_clave_interna_percepcion (
  id serial NOT NULL,
  clave_interna character varying(50) COLLATE pg_catalog."default",
  descripcion character varying(150) COLLATE pg_catalog."default",
  CONSTRAINT nomina_clave_interna_percepcion_pk PRIMARY KEY (id)
) ;

CREATE TABLE public.nomina_tipos_percepcion (
  id serial NOT NULL,
  clave character varying(100) COLLATE pg_catalog."default",
  descripcion character varying(150) COLLATE pg_catalog."default",
  CONSTRAINT nomina_tipos_percepcion_pk PRIMARY KEY (id)
) ;

--- Deducciones

CREATE TABLE public.nomina_concepto_deducciones (
  id serial NOT NULL,
  --empleado_id integer,
  clave_tipo_deduccion character varying(100) COLLATE pg_catalog."default",
  clave_interna character varying(50) COLLATE pg_catalog."default",
  concepto character varying(150) COLLATE pg_catalog."default",
  monto double precision,
  tipo_nomina_id integer,
  tipo_calculo_id integer,
  CONSTRAINT nomina_concepto_deducciones_pk PRIMARY KEY (id)
) ;

/*
ALTER TABLE IF EXISTS public.nomina_empleado_deducciones
    ADD CONSTRAINT nomina_empleado_deducciones_fk FOREIGN KEY (empleado_id)
    REFERENCES public.empleado (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID; */

CREATE TABLE public.nomina_clave_interna_deduccion (
  id serial NOT NULL,
  clave_interna character varying(50) COLLATE pg_catalog."default",
  descripcion character varying(150) COLLATE pg_catalog."default",
  CONSTRAINT nomina_clave_interna_deduccion_pk PRIMARY KEY (id)
) ;

CREATE TABLE public.nomina_tipos_deduccion (
  id serial NOT NULL,
  clave character varying(100) COLLATE pg_catalog."default",
  descripcion character varying(150) COLLATE pg_catalog."default",
  CONSTRAINT nomina_tipos_deduccion_pk PRIMARY KEY (id)
) ;
