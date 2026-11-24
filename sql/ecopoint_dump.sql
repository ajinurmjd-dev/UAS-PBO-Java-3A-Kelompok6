--
-- PostgreSQL database dump
--

\restrict 7HjzIhfAExziW4eLqPreLmfhK8kUxma4T6Oi7CI2jkxcUhV9xirvCH4C7Ktt5gG

-- Dumped from database version 18.1
-- Dumped by pg_dump version 18.1

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

ALTER TABLE IF EXISTS ONLY public.transaksi DROP CONSTRAINT IF EXISTS transaksi_id_customer_fkey;
ALTER TABLE IF EXISTS ONLY public.transaksi DROP CONSTRAINT IF EXISTS transaksi_id_admin_fkey;
ALTER TABLE IF EXISTS ONLY public.audit_log DROP CONSTRAINT IF EXISTS audit_log_id_admin_fkey;
DROP TRIGGER IF EXISTS trg_transaksi_no_update ON public.transaksi;
DROP TRIGGER IF EXISTS trg_transaksi_no_delete ON public.transaksi;
DROP TRIGGER IF EXISTS trg_audit_log_immutable ON public.audit_log;
DROP INDEX IF EXISTS public.uq_customer_no_hp_digits;
DROP INDEX IF EXISTS public.uq_admin_username_lower;
DROP INDEX IF EXISTS public.idx_transaksi_tanggal_id;
DROP INDEX IF EXISTS public.idx_transaksi_jenis_tanggal_id;
DROP INDEX IF EXISTS public.idx_transaksi_id_customer;
DROP INDEX IF EXISTS public.idx_transaksi_id_admin;
DROP INDEX IF EXISTS public.idx_customer_active_terakhir_setor;
DROP INDEX IF EXISTS public.idx_audit_waktu_id;
DROP INDEX IF EXISTS public.idx_audit_log_id_admin;
ALTER TABLE IF EXISTS ONLY public.transaksi DROP CONSTRAINT IF EXISTS transaksi_pkey;
ALTER TABLE IF EXISTS ONLY public.customer DROP CONSTRAINT IF EXISTS customer_pkey;
ALTER TABLE IF EXISTS ONLY public.customer DROP CONSTRAINT IF EXISTS customer_no_hp_key;
ALTER TABLE IF EXISTS ONLY public.customer DROP CONSTRAINT IF EXISTS customer_kode_member_key;
ALTER TABLE IF EXISTS ONLY public.audit_log DROP CONSTRAINT IF EXISTS audit_log_pkey;
ALTER TABLE IF EXISTS ONLY public.admin DROP CONSTRAINT IF EXISTS admin_username_key;
ALTER TABLE IF EXISTS ONLY public.admin DROP CONSTRAINT IF EXISTS admin_pkey;
ALTER TABLE IF EXISTS public.transaksi ALTER COLUMN id_transaksi DROP DEFAULT;
ALTER TABLE IF EXISTS public.customer ALTER COLUMN id_customer DROP DEFAULT;
ALTER TABLE IF EXISTS public.audit_log ALTER COLUMN id_log DROP DEFAULT;
ALTER TABLE IF EXISTS public.admin ALTER COLUMN id_admin DROP DEFAULT;
DROP SEQUENCE IF EXISTS public.transaksi_id_transaksi_seq;
DROP TABLE IF EXISTS public.transaksi;
DROP SEQUENCE IF EXISTS public.seq_kode_member;
DROP SEQUENCE IF EXISTS public.customer_id_customer_seq;
DROP TABLE IF EXISTS public.customer;
DROP SEQUENCE IF EXISTS public.audit_log_id_log_seq;
DROP TABLE IF EXISTS public.audit_log;
DROP SEQUENCE IF EXISTS public.admin_id_admin_seq;
DROP TABLE IF EXISTS public.admin;
DROP FUNCTION IF EXISTS public.fn_prevent_transaksi_update();
DROP FUNCTION IF EXISTS public.fn_prevent_transaksi_delete();
DROP FUNCTION IF EXISTS public.fn_prevent_audit_log_mutation();
--
-- Name: fn_prevent_audit_log_mutation(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_prevent_audit_log_mutation() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    RAISE EXCEPTION 'audit_log bersifat immutable dan tidak dapat diubah atau dihapus.';
END;
$$;


--
-- Name: fn_prevent_transaksi_delete(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_prevent_transaksi_delete() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    RAISE EXCEPTION 'transaksi bersifat immutable dan tidak dapat dihapus.';
END;
$$;


--
-- Name: fn_prevent_transaksi_update(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.fn_prevent_transaksi_update() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    -- Izinkan hanya FK CASCADE ON DELETE SET NULL saat member dihapus permanen
    IF OLD.id_customer IS NOT NULL
       AND NEW.id_customer IS NULL
       AND NEW.id_transaksi = OLD.id_transaksi
       AND NEW.kode_member_snapshot IS NOT DISTINCT FROM OLD.kode_member_snapshot
       AND NEW.nama_member_snapshot IS NOT DISTINCT FROM OLD.nama_member_snapshot
       AND NEW.id_admin = OLD.id_admin
       AND NEW.jenis_transaksi IS NOT DISTINCT FROM OLD.jenis_transaksi
       AND NEW.kategori_sampah IS NOT DISTINCT FROM OLD.kategori_sampah
       AND NEW.berat_kg IS NOT DISTINCT FROM OLD.berat_kg
       AND NEW.metode_tarik IS NOT DISTINCT FROM OLD.metode_tarik
       AND NEW.poin = OLD.poin
       AND NEW.nilai_rupiah = OLD.nilai_rupiah
       AND NEW.keterangan IS NOT DISTINCT FROM OLD.keterangan
       AND NEW.tanggal IS NOT DISTINCT FROM OLD.tanggal THEN
        RETURN NEW;
    END IF;
    RAISE EXCEPTION 'transaksi bersifat immutable dan tidak dapat diubah.';
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: admin; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admin (
    id_admin integer NOT NULL,
    username character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    nama_admin character varying(100) NOT NULL,
    role character varying(30) DEFAULT 'OPERATOR'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: admin_id_admin_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admin_id_admin_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admin_id_admin_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admin_id_admin_seq OWNED BY public.admin.id_admin;


--
-- Name: audit_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.audit_log (
    id_log integer NOT NULL,
    id_admin integer NOT NULL,
    aksi character varying(40) NOT NULL,
    target_kode_member character varying(20) NOT NULL,
    detail_aktivitas text NOT NULL,
    waktu timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: audit_log_id_log_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.audit_log_id_log_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: audit_log_id_log_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.audit_log_id_log_seq OWNED BY public.audit_log.id_log;


--
-- Name: customer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.customer (
    id_customer integer NOT NULL,
    kode_member character varying(20) NOT NULL,
    nama character varying(100) NOT NULL,
    no_hp character varying(20) NOT NULL,
    status_aktif character varying(15) DEFAULT 'AKTIF'::character varying NOT NULL,
    saldo_poin integer DEFAULT 0 NOT NULL,
    terakhir_setor timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    tanggal_daftar timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT customer_saldo_poin_check CHECK ((saldo_poin >= 0)),
    CONSTRAINT customer_status_aktif_check CHECK (((status_aktif)::text = ANY ((ARRAY['AKTIF'::character varying, 'NONAKTIF'::character varying])::text[])))
);


--
-- Name: customer_id_customer_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.customer_id_customer_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: customer_id_customer_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.customer_id_customer_seq OWNED BY public.customer.id_customer;


--
-- Name: seq_kode_member; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_kode_member
    START WITH 1001
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: transaksi; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.transaksi (
    id_transaksi integer NOT NULL,
    id_customer integer,
    kode_member_snapshot character varying(20) NOT NULL,
    nama_member_snapshot character varying(100) NOT NULL,
    id_admin integer NOT NULL,
    jenis_transaksi character varying(10) NOT NULL,
    kategori_sampah character varying(20),
    berat_kg numeric(10,2),
    metode_tarik character varying(20),
    poin integer NOT NULL,
    nilai_rupiah integer NOT NULL,
    keterangan text,
    tanggal timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_setor_fields CHECK (((((jenis_transaksi)::text = 'SETOR'::text) AND (kategori_sampah IS NOT NULL) AND (berat_kg IS NOT NULL) AND (metode_tarik IS NULL)) OR (((jenis_transaksi)::text = 'TARIK'::text) AND (metode_tarik IS NOT NULL) AND (kategori_sampah IS NULL) AND (berat_kg IS NULL)))),
    CONSTRAINT transaksi_berat_kg_check CHECK (((berat_kg IS NULL) OR (berat_kg > (0)::numeric))),
    CONSTRAINT transaksi_jenis_transaksi_check CHECK (((jenis_transaksi)::text = ANY ((ARRAY['SETOR'::character varying, 'TARIK'::character varying])::text[]))),
    CONSTRAINT transaksi_kategori_sampah_check CHECK (((kategori_sampah IS NULL) OR ((kategori_sampah)::text = ANY ((ARRAY['KERTAS'::character varying, 'PLASTIK'::character varying, 'LOGAM'::character varying])::text[])))),
    CONSTRAINT transaksi_metode_tarik_check CHECK (((metode_tarik IS NULL) OR ((metode_tarik)::text = ANY ((ARRAY['TUNAI'::character varying, 'E-WALLET'::character varying])::text[])))),
    CONSTRAINT transaksi_nilai_rupiah_check CHECK ((nilai_rupiah > 0)),
    CONSTRAINT transaksi_poin_check CHECK ((poin > 0))
);


--
-- Name: transaksi_id_transaksi_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.transaksi_id_transaksi_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: transaksi_id_transaksi_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.transaksi_id_transaksi_seq OWNED BY public.transaksi.id_transaksi;


--
-- Name: admin id_admin; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admin ALTER COLUMN id_admin SET DEFAULT nextval('public.admin_id_admin_seq'::regclass);


--
-- Name: audit_log id_log; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_log ALTER COLUMN id_log SET DEFAULT nextval('public.audit_log_id_log_seq'::regclass);


--
-- Name: customer id_customer; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer ALTER COLUMN id_customer SET DEFAULT nextval('public.customer_id_customer_seq'::regclass);


--
-- Name: transaksi id_transaksi; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi ALTER COLUMN id_transaksi SET DEFAULT nextval('public.transaksi_id_transaksi_seq'::regclass);


--
-- Name: admin admin_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admin
    ADD CONSTRAINT admin_pkey PRIMARY KEY (id_admin);


--
-- Name: admin admin_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admin
    ADD CONSTRAINT admin_username_key UNIQUE (username);


--
-- Name: audit_log audit_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_log
    ADD CONSTRAINT audit_log_pkey PRIMARY KEY (id_log);


--
-- Name: customer customer_kode_member_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer
    ADD CONSTRAINT customer_kode_member_key UNIQUE (kode_member);


--
-- Name: customer customer_no_hp_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer
    ADD CONSTRAINT customer_no_hp_key UNIQUE (no_hp);


--
-- Name: customer customer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.customer
    ADD CONSTRAINT customer_pkey PRIMARY KEY (id_customer);


--
-- Name: transaksi transaksi_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT transaksi_pkey PRIMARY KEY (id_transaksi);


--
-- Name: idx_audit_log_id_admin; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_audit_log_id_admin ON public.audit_log USING btree (id_admin);


--
-- Name: idx_audit_waktu_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_audit_waktu_id ON public.audit_log USING btree (waktu DESC, id_log DESC);


--
-- Name: idx_customer_active_terakhir_setor; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_customer_active_terakhir_setor ON public.customer USING btree (terakhir_setor) WHERE ((status_aktif)::text = 'AKTIF'::text);


--
-- Name: idx_transaksi_id_admin; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transaksi_id_admin ON public.transaksi USING btree (id_admin);


--
-- Name: idx_transaksi_id_customer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transaksi_id_customer ON public.transaksi USING btree (id_customer) WHERE (id_customer IS NOT NULL);


--
-- Name: idx_transaksi_jenis_tanggal_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transaksi_jenis_tanggal_id ON public.transaksi USING btree (jenis_transaksi, tanggal DESC, id_transaksi DESC);


--
-- Name: idx_transaksi_tanggal_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_transaksi_tanggal_id ON public.transaksi USING btree (tanggal DESC, id_transaksi DESC);


--
-- Name: uq_admin_username_lower; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_admin_username_lower ON public.admin USING btree (lower((username)::text));


--
-- Name: uq_customer_no_hp_digits; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_customer_no_hp_digits ON public.customer USING btree (regexp_replace((no_hp)::text, '[^0-9]'::text, ''::text, 'g'::text));


--
-- Name: audit_log trg_audit_log_immutable; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_audit_log_immutable BEFORE DELETE OR UPDATE ON public.audit_log FOR EACH ROW EXECUTE FUNCTION public.fn_prevent_audit_log_mutation();


--
-- Name: transaksi trg_transaksi_no_delete; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_transaksi_no_delete BEFORE DELETE ON public.transaksi FOR EACH ROW EXECUTE FUNCTION public.fn_prevent_transaksi_delete();


--
-- Name: transaksi trg_transaksi_no_update; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_transaksi_no_update BEFORE UPDATE ON public.transaksi FOR EACH ROW EXECUTE FUNCTION public.fn_prevent_transaksi_update();


--
-- Name: audit_log audit_log_id_admin_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.audit_log
    ADD CONSTRAINT audit_log_id_admin_fkey FOREIGN KEY (id_admin) REFERENCES public.admin(id_admin);


--
-- Name: transaksi transaksi_id_admin_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT transaksi_id_admin_fkey FOREIGN KEY (id_admin) REFERENCES public.admin(id_admin);


--
-- Name: transaksi transaksi_id_customer_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.transaksi
    ADD CONSTRAINT transaksi_id_customer_fkey FOREIGN KEY (id_customer) REFERENCES public.customer(id_customer) ON DELETE SET NULL;


--
-- PostgreSQL database dump complete
--

\unrestrict 7HjzIhfAExziW4eLqPreLmfhK8kUxma4T6Oi7CI2jkxcUhV9xirvCH4C7Ktt5gG

