--liquibase formatted sql
--changeset alfredo.sierra
--context

BEGIN;


ALTER TABLE IF EXISTS public.contacto DROP CONSTRAINT IF EXISTS contacto_id_persona_fkey;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS fk_genero;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS estado_civil_fk;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS nivel_maximo_de_estudios_fk;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS filiacion_fk;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS empleado_persona_id_persona_id_fk;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_oficina_central_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_region_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_supervision_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_escuela_id_id;

ALTER TABLE IF EXISTS public.region DROP CONSTRAINT IF EXISTS region_oficinas_centrales_id_id;

ALTER TABLE IF EXISTS public.supervision DROP CONSTRAINT IF EXISTS supervision_region_id_id;

ALTER TABLE IF EXISTS public.escuelas DROP CONSTRAINT IF EXISTS escuela_supervision_id_id;

ALTER TABLE IF EXISTS public.escuelas DROP CONSTRAINT IF EXISTS escuela_tipo_escuela_id_id;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_puesto_id_id;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_tipo_centro_trabajo_id_id;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_empleado_id_id;

ALTER TABLE IF EXISTS public.puesto_jerarquia DROP CONSTRAINT IF EXISTS puesto_jerarquia_puesto_id_id;

ALTER TABLE IF EXISTS public.puesto_jerarquia DROP CONSTRAINT IF EXISTS puesto_jerarquia_puesto_superior_id_id;

ALTER TABLE IF EXISTS public.filiacion DROP CONSTRAINT IF EXISTS filiacion_centro_trabajo_id_tipo_centro_trabajo_id_fk;



DROP TABLE IF EXISTS public.codigo_nombramiento;

CREATE TABLE IF NOT EXISTS public.codigo_nombramiento
(
    id_codigo_nombramiento serial NOT NULL,
    codigo character varying(250) COLLATE pg_catalog."default" NOT NULL,
    descripcion character varying(500) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT devengado_pkey PRIMARY KEY (id_codigo_nombramiento)
);

DROP TABLE IF EXISTS public.contacto;

CREATE TABLE IF NOT EXISTS public.contacto
(
    id_contacto integer NOT NULL,
    email character varying COLLATE pg_catalog."default",
    movil character varying COLLATE pg_catalog."default",
    id_persona integer NOT NULL,
    CONSTRAINT contacto_pkey PRIMARY KEY (id_contacto)
);

DROP TABLE IF EXISTS public.empleado;

CREATE TABLE IF NOT EXISTS public.empleado
(
    id serial NOT NULL,
    id_persona integer,
    numero_empleado integer NOT NULL,
    cedula character varying(50) COLLATE pg_catalog."default",
    anio_egreso smallint DEFAULT 0,
    nivel_maximo_de_estudios_id character varying(10) COLLATE pg_catalog."default" NOT NULL,
    escuela_egreso character varying(75) COLLATE pg_catalog."default",
    area integer NOT NULL,
    act_inact character varying(1) COLLATE pg_catalog."default" NOT NULL,
    folio_credencial character varying COLLATE pg_catalog."default" NOT NULL,
    email character varying(80) COLLATE pg_catalog."default",
    telefono character varying(15) COLLATE pg_catalog."default",
    nss character varying(80),
    curp character varying(30),
    genero_id integer,
    estado_civil_id character varying(10),
    filiacion_id integer,
    CONSTRAINT empleado_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.persona;

CREATE TABLE IF NOT EXISTS public.persona
(
    id_persona integer NOT NULL,
    rfc character varying COLLATE pg_catalog."default" NOT NULL,
    nombre character varying COLLATE pg_catalog."default" NOT NULL,
    tipo character varying COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT persona_pkey PRIMARY KEY (id_persona)
);

DROP TABLE IF EXISTS public.tipo_centro_trabajo;

CREATE TABLE IF NOT EXISTS public.tipo_centro_trabajo
(
    id_tipo_centro serial NOT NULL,
    nivel_educativo character varying(255) COLLATE pg_catalog."default",
    modalidad character varying(255) COLLATE pg_catalog."default",
    alumnos_x_grupo integer,
    oficina_central_id integer,
    region_id integer,
    supervision_id integer,
    escuela_id integer,
    CONSTRAINT tipo_centro_trabajo_pkey PRIMARY KEY (id_tipo_centro)
);

DROP TABLE IF EXISTS public.oficinas_centrales;

CREATE TABLE IF NOT EXISTS public.oficinas_centrales
(
    id serial NOT NULL,
    nombre character varying,
    direccion character varying(255),
    contacto character varying(255),
    CONSTRAINT oficinas_centrales_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.region;

CREATE TABLE IF NOT EXISTS public.region
(
    id serial NOT NULL,
    numero character varying,
    direccion character varying,
    oficinas_centrales_id integer,
    numero_region integer,
    CONSTRAINT region_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.supervision;

CREATE TABLE IF NOT EXISTS public.supervision
(
    id serial NOT NULL,
    nombre character varying,
    region_id integer,
    CONSTRAINT supervision_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.escuelas;

CREATE TABLE IF NOT EXISTS public.escuelas
(
    id serial NOT NULL,
    supervision_id integer,
    tipo_escuela_id integer,
    numero_alumnos integer,
    numero_grupos integer,
    clave_ct character varying(10),
    nombre_escuela character varying(145),
    servicio_educativo integer,
    estatus_escuela integer,
    numero_region_educativa character varying(45),
    numero_zona_escolar character varying(45),
    clave_ct_region_educativa character varying(45),
    clave_ct_supervision character varying(45),
    nombre_municipio character varying(145),
    nombre_localidad character varying(145),
    sistema_ct integer,
    id_tipo_centro integer,
    CONSTRAINT escuela_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tipo_escuela;

CREATE TABLE IF NOT EXISTS public.tipo_escuela
(
    id serial NOT NULL,
    nombre character varying,
    CONSTRAINT tipo_escuela_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.empleado_asignacion;

CREATE TABLE IF NOT EXISTS public.empleado_asignacion
(
    id serial NOT NULL,
    empleado_id integer,
    tipo_centro_trabajo_id integer,
    puesto_id integer,
    fecha_inicio date,
    fecha_fin date,
    CONSTRAINT empleado_asignacion_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.puesto;

CREATE TABLE IF NOT EXISTS public.puesto
(
    id serial NOT NULL,
    nombre character varying,
    descripcion character varying,
    CONSTRAINT puesto_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.puesto_jerarquia;

CREATE TABLE IF NOT EXISTS public.puesto_jerarquia
(
    id serial NOT NULL,
    puesto_id integer,
    puesto_superior_id integer,
    CONSTRAINT puesto_jerarquia_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.genero;

CREATE TABLE IF NOT EXISTS public.genero
(
    id serial NOT NULL,
    tipo character varying(50),
    CONSTRAINT genero_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.nivel_maximo_de_estudios;

CREATE TABLE IF NOT EXISTS public.nivel_maximo_de_estudios
(
    codigo character varying(10) NOT NULL,
    estudios character varying(200),
    CONSTRAINT nivel_maximo_de_estudios_pk PRIMARY KEY (codigo)
);

DROP TABLE IF EXISTS public.estado_civil;

CREATE TABLE IF NOT EXISTS public.estado_civil
(
    id character varying(10) NOT NULL,
    descripcion character varying(200),
    CONSTRAINT estado_civil_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.filiacion;

CREATE TABLE IF NOT EXISTS public.filiacion
(
    id serial NOT NULL,
    clave_cobro character varying(50),
    estado_nom character varying(60) DEFAULT 32,
    nom_municipio character varying(60),
    nom_localidad character varying(60),
    nombre_padre character varying(60),
    separa_padre character varying(10) DEFAULT '0,0,0',
    nombre_madre character varying(60),
    separa_madre character varying(10) DEFAULT '0,0,0',
    acta_num character varying(20),
    acta_anio smallint,
    acta_foja character varying(20),
    acta_llibro character varying(20),
    cartilla_num character varying(20),
    cartilla_clase character varying(20),
    nombre_conyuge character varying(60),
    separa_conyuge character varying(20) DEFAULT '0,0,0',
    docto_migratorio character varying(60),
    fecha date,
    lugar character varying(60) DEFAULT 'GUADALUPE, ZACATECAS',
    refer_pari_1 character varying(60),
    domi_pari_1 character varying(60),
    lugar_pari_1 character varying(60),
    tel_pari_1 character varying(15),
    refer_pari_2 character varying(60),
    domi_pari_2 character varying(60),
    lugar_pari_2 character varying(60),
    tel_pari_2 character varying(15),
    refer_ami_1 character varying(60),
    dom_ami_1 character varying(60),
    lugar_ami_1 character varying(60),
    tel_ami_1 character varying(15),
    refer_ami_2 character varying(60),
    dom_ami_2 character varying(60),
    lugar_ami_2 character varying(60),
    tel_ami_2 character varying(15),
    color character varying(50),
    pelo character varying(50),
    frente character varying(50),
    cejas character varying(50),
    ojos character varying(50),
    nariz character varying(50),
    boca character varying(50),
    estatura double precision,
    se_part_visible character varying(500),
    documento character varying(50) DEFAULT 'Ninguno',
    cedula character varying(50),
    centro_trabajo_id integer,
    nom_estado_dom character varying(60),
    nom_municipio_dom character varying(60),
    nom_localidad_dom character varying(60),
    folio character varying(14),
    fecha_expedicion date,
    CONSTRAINT filiacion_pk PRIMARY KEY (id)
);

ALTER TABLE IF EXISTS public.contacto
    ADD CONSTRAINT contacto_id_persona_fkey FOREIGN KEY (id_persona)
    REFERENCES public.persona (id_persona) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado
    ADD CONSTRAINT fk_genero FOREIGN KEY (genero_id)
    REFERENCES public.genero (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado
    ADD CONSTRAINT estado_civil_fk FOREIGN KEY (estado_civil_id)
    REFERENCES public.estado_civil (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado
    ADD CONSTRAINT nivel_maximo_de_estudios_fk FOREIGN KEY (nivel_maximo_de_estudios_id)
    REFERENCES public.nivel_maximo_de_estudios (codigo) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado
    ADD CONSTRAINT filiacion_fk FOREIGN KEY (filiacion_id)
    REFERENCES public.filiacion (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado
    ADD CONSTRAINT empleado_persona_id_persona_id_fk FOREIGN KEY (id_persona)
    REFERENCES public.persona (id_persona) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.tipo_centro_trabajo
    ADD CONSTRAINT tipo_centro_trabajo_oficina_central_id_id FOREIGN KEY (oficina_central_id)
    REFERENCES public.oficinas_centrales (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.tipo_centro_trabajo
    ADD CONSTRAINT tipo_centro_trabajo_region_id_id FOREIGN KEY (region_id)
    REFERENCES public.region (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.tipo_centro_trabajo
    ADD CONSTRAINT tipo_centro_trabajo_supervision_id_id FOREIGN KEY (supervision_id)
    REFERENCES public.supervision (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.tipo_centro_trabajo
    ADD CONSTRAINT tipo_centro_trabajo_escuela_id_id FOREIGN KEY (escuela_id)
    REFERENCES public.escuelas (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.region
    ADD CONSTRAINT region_oficinas_centrales_id_id FOREIGN KEY (oficinas_centrales_id)
    REFERENCES public.oficinas_centrales (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.supervision
    ADD CONSTRAINT supervision_region_id_id FOREIGN KEY (region_id)
    REFERENCES public.region (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.escuelas
    ADD CONSTRAINT escuela_supervision_id_id FOREIGN KEY (supervision_id)
    REFERENCES public.supervision (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.escuelas
    ADD CONSTRAINT escuela_tipo_escuela_id_id FOREIGN KEY (tipo_escuela_id)
    REFERENCES public.tipo_escuela (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado_asignacion
    ADD CONSTRAINT empleado_asignacion_puesto_id_id FOREIGN KEY (puesto_id)
    REFERENCES public.puesto (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado_asignacion
    ADD CONSTRAINT empleado_asignacion_tipo_centro_trabajo_id_id FOREIGN KEY (tipo_centro_trabajo_id)
    REFERENCES public.tipo_centro_trabajo (id_tipo_centro) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado_asignacion
    ADD CONSTRAINT empleado_asignacion_empleado_id_id FOREIGN KEY (empleado_id)
    REFERENCES public.empleado (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.puesto_jerarquia
    ADD CONSTRAINT puesto_jerarquia_puesto_id_id FOREIGN KEY (puesto_id)
    REFERENCES public.puesto (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.puesto_jerarquia
    ADD CONSTRAINT puesto_jerarquia_puesto_superior_id_id FOREIGN KEY (puesto_superior_id)
    REFERENCES public.puesto (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.filiacion
    ADD CONSTRAINT filiacion_centro_trabajo_id_tipo_centro_trabajo_id_fk FOREIGN KEY (centro_trabajo_id)
    REFERENCES public.tipo_centro_trabajo (id_tipo_centro) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;

END;