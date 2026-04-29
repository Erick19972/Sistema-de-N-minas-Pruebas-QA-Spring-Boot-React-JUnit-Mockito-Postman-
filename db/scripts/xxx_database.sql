
--liquibase formatted sql
--changeset alfredo.sierra
--context

BEGIN;


ALTER TABLE IF EXISTS public.archivos DROP CONSTRAINT IF EXISTS archivos_fup_id_fup_id_fk;

ALTER TABLE IF EXISTS public.contacto DROP CONSTRAINT IF EXISTS contacto_id_persona_fkey;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS estado_civil_fk;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS filiacion_fk;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS fk_genero;

ALTER TABLE IF EXISTS public.empleado DROP CONSTRAINT IF EXISTS nivel_maximo_de_estudios_fk;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_empleado_id_id;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_puesto_id_id;

ALTER TABLE IF EXISTS public.empleado_asignacion DROP CONSTRAINT IF EXISTS empleado_asignacion_tipo_centro_trabajo_id_id;

ALTER TABLE IF EXISTS public.escuelas DROP CONSTRAINT IF EXISTS escuela_supervision_id_id;

ALTER TABLE IF EXISTS public.escuelas DROP CONSTRAINT IF EXISTS escuela_tipo_escuela_id_id;

ALTER TABLE IF EXISTS public.filiacion DROP CONSTRAINT IF EXISTS filiacion_centro_trabajo_id_tipo_centro_trabajo_id_fk;

ALTER TABLE IF EXISTS public.puesto_jerarquia DROP CONSTRAINT IF EXISTS puesto_jerarquia_puesto_id_id;

ALTER TABLE IF EXISTS public.puesto_jerarquia DROP CONSTRAINT IF EXISTS puesto_jerarquia_puesto_superior_id_id;

ALTER TABLE IF EXISTS public.region DROP CONSTRAINT IF EXISTS region_oficinas_centrales_id_id;

ALTER TABLE IF EXISTS public.supervision DROP CONSTRAINT IF EXISTS supervision_region_id_id;

ALTER TABLE IF EXISTS public.tabe_sp DROP CONSTRAINT IF EXISTS tabe_sp_id_empleado_id_fk;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_escuela_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_oficina_central_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_region_id_id;

ALTER TABLE IF EXISTS public.tipo_centro_trabajo DROP CONSTRAINT IF EXISTS tipo_centro_trabajo_supervision_id_id;



DROP TABLE IF EXISTS public.archivos;

CREATE TABLE IF NOT EXISTS public.archivos
(
    id serial NOT NULL,
    fup_id integer,
    nombre character varying(200) COLLATE pg_catalog."default",
    ruta character varying(500) COLLATE pg_catalog."default",
    CONSTRAINT archivos_pk PRIMARY KEY (id)
);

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
    id_numero_empleado serial NOT NULL,
    cedula character varying(50) COLLATE pg_catalog."default",
    anio_egreso smallint DEFAULT 0,
    nivel_maximo_de_estudios_id character varying(10) COLLATE pg_catalog."default" NOT NULL,
    escuela_egreso character varying(75) COLLATE pg_catalog."default",
    area integer NOT NULL,
    act_inact character varying(1) COLLATE pg_catalog."default" NOT NULL,
    email character varying(80) COLLATE pg_catalog."default",
    telefono character varying(15) COLLATE pg_catalog."default",
    nss character varying(80) COLLATE pg_catalog."default",
    curp character varying(30) COLLATE pg_catalog."default",
    genero_id integer,
    estado_civil_id character varying(10) COLLATE pg_catalog."default",
    filiacion_id integer,
    CONSTRAINT empleado_pk PRIMARY KEY (id_numero_empleado)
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

DROP TABLE IF EXISTS public.escuelas;

CREATE TABLE IF NOT EXISTS public.escuelas
(
    id serial NOT NULL,
    supervision_id integer,
    tipo_escuela_id integer,
    numero_alumnos integer,
    numero_grupos integer,
    nombre_escuela character varying(145) COLLATE pg_catalog."default",
    servicio_educativo integer,
    estatus_escuela integer,
    numero_region_educativa character varying(45) COLLATE pg_catalog."default",
    numero_zona_escolar character varying(45) COLLATE pg_catalog."default",
    clave_ct_region_educativa character varying(45) COLLATE pg_catalog."default",
    clave_ct_supervision character varying(45) COLLATE pg_catalog."default",
    nombre_municipio character varying(145) COLLATE pg_catalog."default",
    nombre_localidad character varying(145) COLLATE pg_catalog."default",
    sistema_ct integer,
    id_tipo_centro integer,
    CONSTRAINT escuela_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.estado_civil;

CREATE TABLE IF NOT EXISTS public.estado_civil
(
    id character varying(10) COLLATE pg_catalog."default" NOT NULL,
    descripcion character varying(200) COLLATE pg_catalog."default",
    CONSTRAINT estado_civil_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.filiacion;

CREATE TABLE IF NOT EXISTS public.filiacion
(
    id serial NOT NULL,
    estado_nom character varying(60) COLLATE pg_catalog."default" DEFAULT 32,
    nom_municipio character varying(60) COLLATE pg_catalog."default",
    nom_localidad character varying(60) COLLATE pg_catalog."default",
    nombre_padre character varying(60) COLLATE pg_catalog."default",
    nombre_madre character varying(60) COLLATE pg_catalog."default",
    acta_num character varying(20) COLLATE pg_catalog."default",
    acta_anio smallint,
    acta_foja character varying(20) COLLATE pg_catalog."default",
    acta_llibro character varying(20) COLLATE pg_catalog."default",
    cartilla_num character varying(20) COLLATE pg_catalog."default",
    cartilla_clase character varying(20) COLLATE pg_catalog."default",
    nombre_conyuge character varying(60) COLLATE pg_catalog."default",
    docto_migratorio character varying(60) COLLATE pg_catalog."default",
    fecha date,
    lugar character varying(60) COLLATE pg_catalog."default" DEFAULT 'GUADALUPE, ZACATECAS'::character varying,
    refer_pari_1 character varying(60) COLLATE pg_catalog."default",
    domi_pari_1 character varying(60) COLLATE pg_catalog."default",
    lugar_pari_1 character varying(60) COLLATE pg_catalog."default",
    tel_pari_1 character varying(15) COLLATE pg_catalog."default",
    refer_pari_2 character varying(60) COLLATE pg_catalog."default",
    domi_pari_2 character varying(60) COLLATE pg_catalog."default",
    lugar_pari_2 character varying(60) COLLATE pg_catalog."default",
    tel_pari_2 character varying(15) COLLATE pg_catalog."default",
    refer_ami_1 character varying(60) COLLATE pg_catalog."default",
    dom_ami_1 character varying(60) COLLATE pg_catalog."default",
    lugar_ami_1 character varying(60) COLLATE pg_catalog."default",
    tel_ami_1 character varying(15) COLLATE pg_catalog."default",
    refer_ami_2 character varying(60) COLLATE pg_catalog."default",
    dom_ami_2 character varying(60) COLLATE pg_catalog."default",
    lugar_ami_2 character varying(60) COLLATE pg_catalog."default",
    tel_ami_2 character varying(15) COLLATE pg_catalog."default",
    color character varying(50) COLLATE pg_catalog."default",
    pelo character varying(50) COLLATE pg_catalog."default",
    frente character varying(50) COLLATE pg_catalog."default",
    cejas character varying(50) COLLATE pg_catalog."default",
    ojos character varying(50) COLLATE pg_catalog."default",
    nariz character varying(50) COLLATE pg_catalog."default",
    boca character varying(50) COLLATE pg_catalog."default",
    estatura double precision,
    se_part_visible character varying(500) COLLATE pg_catalog."default",
    documento character varying(50) COLLATE pg_catalog."default" DEFAULT 'Ninguno'::character varying,
    cedula character varying(50) COLLATE pg_catalog."default",
    centro_trabajo_id integer,
    nom_estado_dom character varying(60) COLLATE pg_catalog."default",
    nom_municipio_dom character varying(60) COLLATE pg_catalog."default",
    nom_localidad_dom character varying(60) COLLATE pg_catalog."default",
    fecha_expedicion date,
    lugar_nacimiento character varying(100) COLLATE pg_catalog."default",
    numero_exterior character varying(20) COLLATE pg_catalog."default",
    numero_interior character varying(20) COLLATE pg_catalog."default",
    cp character varying(15) COLLATE pg_catalog."default",
    lugar_domicilio character varying(200) COLLATE pg_catalog."default",
    poblacion character varying(200) COLLATE pg_catalog."default",
    rfc character varying(13) COLLATE pg_catalog."default",
    tipo_persona character varying(20) COLLATE pg_catalog."default",
    telefono character varying(10) COLLATE pg_catalog."default",
    correo_electronico character varying(250) COLLATE pg_catalog."default",
    nombre character varying(200) COLLATE pg_catalog."default",
    apellido_paterno character varying(100),
    apellido_materno character varying(100),
    CONSTRAINT filiacion_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.fup;

CREATE TABLE IF NOT EXISTS public.fup
(
    id serial NOT NULL,
    rfc character varying,
    region character varying,
    tipo_nomina character varying(30) COLLATE pg_catalog."default",
    asignacion_percibo_reduccion_concepto character varying,
    asignacion_percibo_reduccion_importe character varying,
    compensacion_partida double precision,
    compensacion_total double precision,
    compensacion_impuesto double precision,
    compensacion_total_a_pagar double precision,
    compensacion_desde character varying,
    compensacion_hasta character varying,
    observaciones character varying,
    fecha date,
    movimiento_puesto character varying,
    movimiento_clave_federal character varying,
    movimiento_tipo_movimiento_id character varying COLLATE pg_catalog."default",
    movimiento_desde character varying(10) COLLATE pg_catalog."default",
    movimiento_hasta character varying(10) COLLATE pg_catalog."default",
    movimiento_tipo_movimiento_2_id character varying COLLATE pg_catalog."default",
    motivo_movimiento_id integer,
    codigo_plaza character varying,
    movimiento_desde_2 character varying,
    movimiento_hasta_2 character varying,
    descripcion_puesto_o_categoria character varying,
    nuevo_centro_de_trabajo character varying,
    datos_rfc character varying,
    datos_motivo character varying,
    datos_desde character varying,
    datos_hasta character varying,
    recurso_desde character varying,
    recurso_hasta character varying,
    estatus integer,
    cumple_reglas boolean,
    empleado_id integer,
    nombre character varying(150),
    apellido_paterno character varying(150),
    apellido_materno character varying(150),
    CONSTRAINT fup_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.genero;

CREATE TABLE IF NOT EXISTS public.genero
(
    id serial NOT NULL,
    tipo character varying(50) COLLATE pg_catalog."default",
    CONSTRAINT genero_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.nivel_maximo_de_estudios;

CREATE TABLE IF NOT EXISTS public.nivel_maximo_de_estudios
(
    codigo character varying(10) COLLATE pg_catalog."default" NOT NULL,
    estudios character varying(200) COLLATE pg_catalog."default",
    CONSTRAINT nivel_maximo_de_estudios_pk PRIMARY KEY (codigo)
);

DROP TABLE IF EXISTS public.oficinas_centrales;

CREATE TABLE IF NOT EXISTS public.oficinas_centrales
(
    id serial NOT NULL,
    nombre character varying COLLATE pg_catalog."default",
    direccion character varying(255) COLLATE pg_catalog."default",
    contacto character varying(255) COLLATE pg_catalog."default",
    CONSTRAINT oficinas_centrales_pkey PRIMARY KEY (id)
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

DROP TABLE IF EXISTS public.puesto;

CREATE TABLE IF NOT EXISTS public.puesto
(
    id serial NOT NULL,
    nombre character varying COLLATE pg_catalog."default",
    descripcion character varying COLLATE pg_catalog."default",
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

DROP TABLE IF EXISTS public.region;

CREATE TABLE IF NOT EXISTS public.region
(
    id serial NOT NULL,
    numero character varying COLLATE pg_catalog."default",
    direccion character varying COLLATE pg_catalog."default",
    oficinas_centrales_id integer,
    numero_region integer,
    CONSTRAINT region_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.supervision;

CREATE TABLE IF NOT EXISTS public.supervision
(
    id serial NOT NULL,
    nombre character varying COLLATE pg_catalog."default",
    region_id integer,
    CONSTRAINT supervision_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tabe_cp;

CREATE TABLE IF NOT EXISTS public.tabe_cp
(
    id serial NOT NULL,
    cvefed character varying(255) COLLATE pg_catalog."default",
    puesto character varying(255) COLLATE pg_catalog."default",
    cat character varying(255) COLLATE pg_catalog."default",
    sueldo double precision,
    quin double precision,
    asig double precision,
    fort double precision,
    comp double precision,
    i2 double precision,
    cap double precision,
    titu double precision,
    et double precision,
    prev double precision,
    mate double precision,
    desp double precision,
    asid double precision,
    apoyo double precision,
    cpc double precision,
    ctc double precision,
    apoyo_d double precision,
    compgar double precision,
    cpc_a double precision,
    r9 double precision,
    u3 double precision,
    comp_sup double precision,
    column_25 double precision,
    CONSTRAINT tabe_cp_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tabe_sp;

CREATE TABLE IF NOT EXISTS public.tabe_sp
(
    id serial NOT NULL,
    cvefed character varying(255) COLLATE pg_catalog."default",
    puesto character varying(255) COLLATE pg_catalog."default",
    cat character varying(255) COLLATE pg_catalog."default",
    sueldo double precision,
    quin double precision,
    asig double precision,
    fort double precision,
    comp double precision,
    i2 double precision,
    cap double precision,
    titu double precision,
    et double precision,
    prev double precision,
    mate double precision,
    desp double precision,
    asid double precision,
    apoyo double precision,
    cpc double precision,
    ctc double precision,
    apoyo_d double precision,
    compgar double precision,
    cpc_a double precision,
    r9 double precision,
    u3 double precision,
    comp_sup double precision,
    totpersp double precision,
    totgravsp double precision,
    issssp double precision,
    sindsp double precision,
    isptsp double precision,
    hrs double precision,
    empleado_id integer,
    estatus integer,
    CONSTRAINT tabe_sp_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tabi_sp;

CREATE TABLE IF NOT EXISTS public.tabi_sp
(
    id serial NOT NULL,
    modelo character varying(255) COLLATE pg_catalog."default",
    tipnom character varying(255) COLLATE pg_catalog."default",
    cvefed character varying(255) COLLATE pg_catalog."default",
    cate character varying(255) COLLATE pg_catalog."default",
    catemp character varying(255) COLLATE pg_catalog."default",
    sueldosp double precision,
    quin double precision,
    asig double precision,
    fort double precision,
    comp double precision,
    titu double precision,
    forcc double precision,
    totgravsp double precision,
    et double precision,
    prev double precision,
    mate double precision,
    desp double precision,
    asid double precision,
    apoyo double precision,
    cpc double precision,
    ctc double precision,
    apoyo_d double precision,
    cacyprod double precision,
    totpersp double precision,
    issssp double precision,
    sindsp double precision,
    isptsp double precision,
    cresalsp double precision,
    hrs double precision,
    CONSTRAINT tabi_sp_pk PRIMARY KEY (id)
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
    clave_ct character varying(100),
    CONSTRAINT tipo_centro_trabajo_pkey PRIMARY KEY (id_tipo_centro)
);

DROP TABLE IF EXISTS public.tipo_empleado;

CREATE TABLE IF NOT EXISTS public.tipo_empleado
(
    id serial NOT NULL,
    clave_federal character varying(100) COLLATE pg_catalog."default",
    nombre character varying(100) COLLATE pg_catalog."default",
    CONSTRAINT tipo_empleado_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tipo_escuela;

CREATE TABLE IF NOT EXISTS public.tipo_escuela
(
    id serial NOT NULL,
    nombre character varying COLLATE pg_catalog."default",
    codigo character varying,
    CONSTRAINT tipo_escuela_pkey PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tipo_evaluacion;

CREATE TABLE IF NOT EXISTS public.tipo_evaluacion
(
    id serial NOT NULL,
    nombre_evaluacion character varying(200) COLLATE pg_catalog."default",
    nivel_educativo_evaluacion character varying(200) COLLATE pg_catalog."default",
    CONSTRAINT tipo_evaluacion_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.tipo_movimiento;

CREATE TABLE IF NOT EXISTS public.tipo_movimiento
(
    id_tipo_movimiento character varying COLLATE pg_catalog."default" NOT NULL,
    descripcion_larga character varying COLLATE pg_catalog."default",
    descripcion_corta character varying COLLATE pg_catalog."default",
    documentacion text COLLATE pg_catalog."default",
    CONSTRAINT tipo_movimiento_pkey PRIMARY KEY (id_tipo_movimiento)
);

DROP TABLE IF EXISTS public.estructura_organizacional;

CREATE TABLE IF NOT EXISTS public.estructura_organizacional
(
    id serial NOT NULL,
    categoria character varying(250),
    funcion character varying(2),
    personal character varying(250),
    tipo character varying(100),
    "1" integer,
    "2" integer,
    "3" integer,
    "4" integer,
    "5" integer,
    "6" integer,
    "7" integer,
    "8" integer,
    "9" integer,
    "10" integer,
    "11" integer,
    "12" integer,
    "13" integer,
    "14" integer,
    "15" integer,
    "16" integer,
    "17" integer,
    "18" integer,
    "19" integer,
    "20" integer,
    CONSTRAINT estructura_organizacional_pk PRIMARY KEY (id)
);

DROP TABLE IF EXISTS public.motivos_movimiento;

CREATE TABLE IF NOT EXISTS public.motivos_movimiento
(
    id_motivos_movimientos serial NOT NULL,
    tipo_motivo character varying,
    clave_tipo_movimiento character varying,
    descripcion_tipo_movimiento character varying,
    clave_motivo character varying,
    descripcion_motivo character varying,
    documentacion text,
    PRIMARY KEY (id_motivos_movimientos)
);

DROP TABLE IF EXISTS public.ram;

CREATE TABLE IF NOT EXISTS public.ram
(
    id serial NOT NULL,
    grupos_y_docentes integer,
    turno character varying,
    minimo integer,
    maximo integer,
    PRIMARY KEY (id)
);

ALTER TABLE IF EXISTS public.archivos
    ADD CONSTRAINT archivos_fup_id_fup_id_fk FOREIGN KEY (fup_id)
    REFERENCES public.fup (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.contacto
    ADD CONSTRAINT contacto_id_persona_fkey FOREIGN KEY (id_persona)
    REFERENCES public.persona (id_persona) MATCH SIMPLE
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
    ADD CONSTRAINT filiacion_fk FOREIGN KEY (filiacion_id)
    REFERENCES public.filiacion (id) MATCH SIMPLE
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
    ADD CONSTRAINT nivel_maximo_de_estudios_fk FOREIGN KEY (nivel_maximo_de_estudios_id)
    REFERENCES public.nivel_maximo_de_estudios (codigo) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.empleado_asignacion
    ADD CONSTRAINT empleado_asignacion_empleado_id_id FOREIGN KEY (empleado_id)
    REFERENCES public.empleado (id_numero_empleado) MATCH SIMPLE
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


ALTER TABLE IF EXISTS public.filiacion
    ADD CONSTRAINT filiacion_centro_trabajo_id_tipo_centro_trabajo_id_fk FOREIGN KEY (centro_trabajo_id)
    REFERENCES public.tipo_centro_trabajo (id_tipo_centro) MATCH SIMPLE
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


ALTER TABLE IF EXISTS public.tabe_sp
    ADD CONSTRAINT tabe_sp_id_empleado_id_fk FOREIGN KEY (empleado_id)
    REFERENCES public.empleado (id_numero_empleado) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;


ALTER TABLE IF EXISTS public.tipo_centro_trabajo
    ADD CONSTRAINT tipo_centro_trabajo_escuela_id_id FOREIGN KEY (escuela_id)
    REFERENCES public.escuelas (id) MATCH SIMPLE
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

END;