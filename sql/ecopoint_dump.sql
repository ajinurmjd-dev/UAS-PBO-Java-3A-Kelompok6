--
-- PostgreSQL database dump
--

\restrict N0cAC2gxPKnJHGYI8d7XRpk1gG31I9x4AnaNCX8HjkgGLA0O80NffzegIXe89KF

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
-- Data for Name: admin; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.admin (id_admin, username, password_hash, nama_admin, role, created_at) FROM stdin;
1	admin.ecopoint	HKHnR1fACUeH8+hHfsbwiA==:H3hhJ1W9Er+V7HZ2yLsc6cbdpcQXxxLf13zwjPzDMK0=	Admin Utama	SUPER ADMINISTRATOR	2026-11-22 00:57:16.326553
2	admin1	TAPaNlCliRiz34ysbWQo+g==:3y0jxfXqlkAqcu+BYFIfxULBnsVwEx/jUfR8EaCTQHI=	Muhammad Aji Nur Majid	OPERATOR	2026-11-22 00:57:16.326553
3	admin2	bThUSqlIaVnDYSCShUvR5w==:jnt6g1FCGL3jsntjC6WpqmBrSIK8t0vuqULu4O7my+w=	Savina Hayati Ramadhani	OPERATOR	2026-11-22 00:57:16.326553
4	admin3	6hPK6zHRkDEoa1WsM3rCNA==:2UO/aucmbxT9EX/yzvGn9UW85bIreqk0hY3QTOj3cV8=	Line Budiarti	OPERATOR	2026-11-22 00:57:16.326553
\.


--
-- Data for Name: audit_log; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.audit_log (id_log, id_admin, aksi, target_kode_member, detail_aktivitas, waktu) FROM stdin;
1	1	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-22 01:12:11.380892
7	2	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-22 01:44:23.697032
2	1	REGISTER	ECO-1026	Registrasi member baru: QA DB Persistence (0819-7777-8888)	2026-11-22 01:12:13.310115
3	1	SETOR_SAMPAH	ECO-1026	Setor KERTAS 5.00 kg -> +825 pts (Rp 8,250)	2026-11-22 01:12:14.080758
4	1	SETOR_SAMPAH	ECO-1026	Setor PLASTIK 2.00 kg -> +600 pts (Rp 6,000)	2026-11-22 01:12:14.21812
5	1	TARIK_POIN	ECO-1026	Tarik 1000 pts (Rp 10,000) via TUNAI (QA Tarik 1000)	2026-11-22 01:12:14.47061
6	1	DELETE_MEMBER	ECO-1026	Hapus permanen member QA DB Persistence | Sisa poin hangus: 425 pts | Alasan: Uji E2E JDBC selesai	2026-11-22 01:12:14.739186
8	2	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-23 14:03:26.658026
9	2	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-23 14:14:12.785454
10	3	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-23 14:17:51.369412
11	2	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-23 14:36:58.245962
12	2	REGISTER	ECO-1028	Registrasi member baru: Razka Firmansyah (0811-3635 1111)	2026-11-23 14:37:54.988553
13	2	SETOR_SAMPAH	ECO-1028	Setor LOGAM 10.00 kg -> +6300 pts (Rp 63,000)	2026-11-23 14:38:39.357524
14	2	TARIK_POIN	ECO-1028	Tarik 2000 pts (Rp 20,000) via TUNAI (Tunai di loket)	2026-11-23 14:39:06.052104
15	4	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-23 15:25:49.068434
16	1	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-24 15:33:41.874013
17	3	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-24 15:37:32.498722
18	4	LOGIN_ADMIN	SYSTEM	Autentikasi PBKDF2 berhasil	2026-11-24 15:40:43.420307
19	4	REGISTER	ECO-1033	Registrasi member baru: Alexasandra (089622085633)	2026-11-24 15:46:50.016145
20	4	UPDATE_MEMBER	ECO-1021	Update No HP (0813 9931 4022 -> 0813 9931 4022) & status NONAKTIF	2026-11-24 15:52:45.334826
\.


--
-- Data for Name: customer; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.customer (id_customer, kode_member, nama, no_hp, status_aktif, saldo_poin, terakhir_setor, tanggal_daftar) FROM stdin;
2	ECO-1023	Rizky Pratama	0857 1192 0831	AKTIF	1850	2026-11-12 00:57:16.73557	2026-02-22 00:57:16.73557
1	ECO-1024	Nadia Putri	0812 8840 1294	AKTIF	2430	2026-11-20 01:05:32.602974	2026-01-22 00:57:16.73557
4	ECO-1018	Siti Nurhaliza	0896 2201 8845	AKTIF	3210	2026-11-19 01:05:32.602974	2025-12-22 00:57:16.73557
5	ECO-1015	Dimas Saputra	0821 6204 3381	AKTIF	980	2026-11-17 01:05:32.602974	2026-03-22 00:57:16.73557
12	ECO-1028	Razka Firmansyah	0811-3635 1111	AKTIF	4300	2026-11-23 14:38:39.357524	2026-11-23 14:37:54.988553
13	ECO-1033	Alexasandra	089622085633	AKTIF	0	2026-11-24 15:46:50.016145	2026-11-24 15:46:50.016145
3	ECO-1021	Fajar Ramadhan	0813 9931 4022	NONAKTIF	450	2026-07-24 00:57:16.73557	2025-09-22 00:57:16.73557
\.


--
-- Data for Name: transaksi; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.transaksi (id_transaksi, id_customer, kode_member_snapshot, nama_member_snapshot, id_admin, jenis_transaksi, kategori_sampah, berat_kg, metode_tarik, poin, nilai_rupiah, keterangan, tanggal) FROM stdin;
1	1	ECO-1024	Nadia Putri	1	SETOR	KERTAS	5.00	\N	825	8250	Kardus dan kertas arsip (+10% bonus >=5kg)	2026-11-20 00:57:16.75763
2	2	ECO-1023	Rizky Pratama	1	TARIK	\N	\N	E-WALLET	1000	10000	DANA 0857 1192 0831	2026-11-20 00:57:16.75763
3	4	ECO-1018	Siti Nurhaliza	1	SETOR	PLASTIK	4.20	\N	1260	12600	Botol PET bersih terpilah	2026-11-19 00:57:16.75763
4	5	ECO-1015	Dimas Saputra	1	SETOR	LOGAM	1.50	\N	900	9000	Kaleng aluminium dan besi	2026-11-17 00:57:16.75763
5	1	ECO-1024	Nadia Putri	1	SETOR	LOGAM	2.50	\N	1500	15000	Seed kaleng aluminium & tembaga	2026-11-17 01:05:33.231029
6	4	ECO-1018	Siti Nurhaliza	1	SETOR	LOGAM	3.25	\N	1950	19500	Seed logam campuran bersih	2026-11-03 01:05:33.231029
7	2	ECO-1023	Rizky Pratama	1	SETOR	LOGAM	4.75	\N	2850	28500	Seed besi & kaleng bekas	2026-11-12 01:05:33.231029
8	5	ECO-1015	Dimas Saputra	1	SETOR	KERTAS	0.53	\N	80	800	Seed kertas HVS bekas	2026-10-26 01:05:33.231029
9	3	ECO-1021	Fajar Ramadhan	1	SETOR	KERTAS	3.00	\N	450	4500	Seed setoran kertas arsip lama	2026-07-24 01:05:33.231029
10	1	ECO-1024	Nadia Putri	1	SETOR	PLASTIK	0.35	\N	105	1050	Seed saldo awal plastik terpilah	2026-11-12 01:05:33.231029
11	\N	ECO-1026	QA DB Persistence	1	SETOR	KERTAS	5.00	\N	825	8250	QA Kertas 5kg	2026-11-22 01:12:14.080758
12	\N	ECO-1026	QA DB Persistence	1	SETOR	PLASTIK	2.00	\N	600	6000	QA Plastik 2kg	2026-11-22 01:12:14.21812
13	\N	ECO-1026	QA DB Persistence	1	TARIK	\N	\N	TUNAI	1000	10000	QA Tarik 1000	2026-11-22 01:12:14.47061
14	12	ECO-1028	Razka Firmansyah	2	SETOR	LOGAM	10.00	\N	6300	63000	LOGAM 10.00 kg	2026-11-23 14:38:39.357524
15	12	ECO-1028	Razka Firmansyah	2	TARIK	\N	\N	TUNAI	2000	20000	Tunai di loket	2026-11-23 14:39:06.052104
\.


--
-- Name: admin_id_admin_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.admin_id_admin_seq', 4, true);


--
-- Name: audit_log_id_log_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.audit_log_id_log_seq', 20, true);


--
-- Name: customer_id_customer_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.customer_id_customer_seq', 13, true);


--
-- Name: seq_kode_member; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.seq_kode_member', 1033, true);


--
-- Name: transaksi_id_transaksi_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.transaksi_id_transaksi_seq', 15, true);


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

\unrestrict N0cAC2gxPKnJHGYI8d7XRpk1gG31I9x4AnaNCX8HjkgGLA0O80NffzegIXe89KF

