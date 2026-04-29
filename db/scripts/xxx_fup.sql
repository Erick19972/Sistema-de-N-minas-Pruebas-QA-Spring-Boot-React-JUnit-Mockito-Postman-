--liquibase formatted sql
--changeset alfredo.sierra
--context

ALTER TABLE public.fup ADD COLUMN unidad int;
ALTER TABLE public.fup ADD COLUMN subi int;
ALTER TABLE public.fup ADD COLUMN cat VARCHAR(10);

ALTER TABLE public.fup ADD COLUMN quincena VARCHAR(10);