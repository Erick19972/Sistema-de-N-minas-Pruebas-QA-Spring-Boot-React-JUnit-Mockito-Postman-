ALTER TABLE IF EXISTS public.filiacion
	ADD COLUMN numero_documento_migratorio character varying,
	ADD COLUMN numero_expediente character varying,
	ADD COLUMN calidad_migratoria character varying,
	ADD COLUMN plazo_ampara_permanencia_pais character varying,
	ADD COLUMN "año_acta_nacimiento" character varying,
	ADD COLUMN forma_pago character varying,
 	ADD COLUMN numero_cuenta character varying;