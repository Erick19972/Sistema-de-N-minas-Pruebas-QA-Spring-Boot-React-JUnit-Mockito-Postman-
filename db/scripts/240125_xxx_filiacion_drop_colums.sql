--liquibase formatted sql
--changeset alexis.navarro
--context

ALTER TABLE IF EXISTS public.fup
	DROP COLUMN IF EXISTS movimiento_puesto,
	DROP COLUMN IF EXISTS movimiento_clave_federal,
	DROP COLUMN IF EXISTS movimiento_tipo_movimiento_id,
	DROP COLUMN IF EXISTS movimiento_desde,
 	DROP COLUMN IF EXISTS movimiento_hasta,
	DROP COLUMN IF EXISTS movimiento_tipo_movimiento_2_id,
	DROP COLUMN IF EXISTS motivo_movimiento_id,
	DROP COLUMN IF EXISTS codigo_plaza,
 	DROP COLUMN IF EXISTS movimiento_desde_2,
	DROP COLUMN IF EXISTS movimiento_hasta_2,
	DROP COLUMN IF EXISTS datos_rfc,
	DROP COLUMN IF EXISTS datos_motivo,
	DROP COLUMN IF EXISTS datos_desde,
	DROP COLUMN IF EXISTS datos_hasta,
	DROP COLUMN IF EXISTS recurso_desde,
	DROP COLUMN IF EXISTS recurso_hasta,
	DROP COLUMN IF EXISTS unidad,
 	DROP COLUMN IF EXISTS subi,
	DROP COLUMN IF EXISTS cat;