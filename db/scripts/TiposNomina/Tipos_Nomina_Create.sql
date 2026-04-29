CREATE TABLE IF NOT EXISTS public.tipo_nomina
(
    id_nomina serial NOT NULL,
    tipo_nomina character varying(250) COLLATE pg_catalog."default" NOT NULL,
    ciclo_nimina character varying(250) COLLATE pg_catalog."default" NOT NULL,
clave_interna character varying(100)
ciclo_calculo Integer (10),
	fecha_inicio date,
    fecha_fin date,
	estatus integer,
    CONSTRAINT tiponomina_pkey PRIMARY KEY (id_nomina)
);