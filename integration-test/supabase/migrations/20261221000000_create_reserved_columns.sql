-- Table with columns named like PostgREST request options, for the reserved-column filter tests (SDK-3600)
CREATE TABLE IF NOT EXISTS public.reserved_columns (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tag TEXT NOT NULL,
    "limit" INT NOT NULL,
    "order" INT NOT NULL
);

GRANT ALL ON public.reserved_columns TO service_role;

-- Only service_role reaches the table; it bypasses RLS.
ALTER TABLE public.reserved_columns ENABLE ROW LEVEL SECURITY;
