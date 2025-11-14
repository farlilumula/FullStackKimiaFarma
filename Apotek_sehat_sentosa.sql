--
-- PostgreSQL database dump
--

\restrict PPabDLg11AokiUWSj7QxyjS441GWgt2Nf1v9fQ7H7ytDCer0XpRFQJYxxGRTTzQ

-- Dumped from database version 17.6
-- Dumped by pg_dump version 17.6

-- Started on 2025-11-14 16:23:08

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

--
-- TOC entry 4811 (class 1262 OID 16422)
-- Name: apotek_sehat_sentosa; Type: DATABASE; Schema: -; Owner: postgres
--

CREATE DATABASE apotek_sehat_sentosa WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'English_Indonesia.1252';


ALTER DATABASE apotek_sehat_sentosa OWNER TO postgres;

\unrestrict PPabDLg11AokiUWSj7QxyjS441GWgt2Nf1v9fQ7H7ytDCer0XpRFQJYxxGRTTzQ
\connect apotek_sehat_sentosa
\restrict PPabDLg11AokiUWSj7QxyjS441GWgt2Nf1v9fQ7H7ytDCer0XpRFQJYxxGRTTzQ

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

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 218 (class 1259 OID 16424)
-- Name: medicines; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.medicines (
    id integer NOT NULL,
    name character varying(100) NOT NULL,
    unit character varying(20),
    price numeric(12,2) NOT NULL,
    stock integer DEFAULT 0 NOT NULL,
    min_stock integer DEFAULT 10 NOT NULL,
    expiry_date date NOT NULL,
    status character varying(20) DEFAULT 'ACTIVE'::character varying,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.medicines OWNER TO postgres;

--
-- TOC entry 217 (class 1259 OID 16423)
-- Name: medicines_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.medicines_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.medicines_id_seq OWNER TO postgres;

--
-- TOC entry 4812 (class 0 OID 0)
-- Dependencies: 217
-- Name: medicines_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.medicines_id_seq OWNED BY public.medicines.id;


--
-- TOC entry 220 (class 1259 OID 16435)
-- Name: patients; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.patients (
    id integer NOT NULL,
    full_name character varying(100) NOT NULL,
    phone character varying(20),
    address text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.patients OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16434)
-- Name: patients_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.patients_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.patients_id_seq OWNER TO postgres;

--
-- TOC entry 4813 (class 0 OID 0)
-- Dependencies: 219
-- Name: patients_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.patients_id_seq OWNED BY public.patients.id;


--
-- TOC entry 4646 (class 2604 OID 16427)
-- Name: medicines id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.medicines ALTER COLUMN id SET DEFAULT nextval('public.medicines_id_seq'::regclass);


--
-- TOC entry 4651 (class 2604 OID 16438)
-- Name: patients id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.patients ALTER COLUMN id SET DEFAULT nextval('public.patients_id_seq'::regclass);


--
-- TOC entry 4803 (class 0 OID 16424)
-- Dependencies: 218
-- Data for Name: medicines; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.medicines (id, name, unit, price, stock, min_stock, expiry_date, status, created_at) FROM stdin;
2	Paracetamol	Generik	12000.00	200	100	2025-12-17	ACTIVE	2025-11-14 15:55:22.477305
4	Ambeven	Paten	2300.00	9	10	2026-06-09	ACTIVE	2025-11-14 16:05:00.886343
3	Amoxycillin	Generik	5200.00	200	100	2025-11-19	ACTIVE	2025-11-14 15:58:11.315615
\.


--
-- TOC entry 4805 (class 0 OID 16435)
-- Dependencies: 220
-- Data for Name: patients; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.patients (id, full_name, phone, address, created_at) FROM stdin;
1	Farly Cahyadi Lumula	6282238353606	Tilango	2025-11-14 15:58:38.553188
\.


--
-- TOC entry 4814 (class 0 OID 0)
-- Dependencies: 217
-- Name: medicines_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.medicines_id_seq', 4, true);


--
-- TOC entry 4815 (class 0 OID 0)
-- Dependencies: 219
-- Name: patients_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.patients_id_seq', 1, true);


--
-- TOC entry 4654 (class 2606 OID 16433)
-- Name: medicines medicines_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.medicines
    ADD CONSTRAINT medicines_pkey PRIMARY KEY (id);


--
-- TOC entry 4656 (class 2606 OID 16443)
-- Name: patients patients_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.patients
    ADD CONSTRAINT patients_pkey PRIMARY KEY (id);


-- Completed on 2025-11-14 16:23:09

--
-- PostgreSQL database dump complete
--

\unrestrict PPabDLg11AokiUWSj7QxyjS441GWgt2Nf1v9fQ7H7ytDCer0XpRFQJYxxGRTTzQ

