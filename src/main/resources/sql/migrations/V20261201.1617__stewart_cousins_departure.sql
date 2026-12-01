-- Senator Andrea Stewart-Cousins (SD35) left the Senate effective
-- December 1, 2026. Marking her as no longer incumbent leaves her district
-- vacant.
-- Fails if the member is missing or ambiguous instead of skipping silently.
DO $$
DECLARE
    stewart_cousins_member_id integer;
BEGIN
    SELECT m.id INTO STRICT stewart_cousins_member_id
    FROM public.member m
    JOIN public.session_member sm ON sm.member_id = m.id
    WHERE m.chamber = 'senate'
      AND sm.lbdc_short_name = 'STEWART-COUSINS'
      AND sm.session_year = 2025
      AND sm.district_code = 35;

    UPDATE public.member
    SET incumbent = false
    WHERE id = stewart_cousins_member_id;
END $$;
