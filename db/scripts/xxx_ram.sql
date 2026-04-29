ALTER TABLE IF EXISTS public.ram
    ADD COLUMN tipo_escuela_id integer,
    ADD FOREIGN KEY (tipo_escuela_id)
    REFERENCES public.tipo_escuela (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;