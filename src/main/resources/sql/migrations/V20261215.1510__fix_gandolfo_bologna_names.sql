-- Correct two misspelled member names: Jerett Gandolfo is Jarrett Gandolfo,
-- and Paula Bologna is Paul A. Bologna.
-- Fails if either person is missing or ambiguous instead of skipping silently.
DO $$
DECLARE
    gandolfo_person_id integer;
    bologna_person_id integer;
BEGIN
    SELECT m.person_id INTO STRICT gandolfo_person_id
    FROM public.member m
    JOIN public.session_member sm ON sm.member_id = m.id
    WHERE m.chamber = 'assembly'
      AND sm.lbdc_short_name = 'GANDOLFO'
      AND sm.session_year = 2025
      AND sm.district_code = 7;

    SELECT m.person_id INTO STRICT bologna_person_id
    FROM public.member m
    JOIN public.session_member sm ON sm.member_id = m.id
    WHERE m.chamber = 'assembly'
      AND sm.lbdc_short_name = 'BOLOGNA'
      AND sm.session_year = 2025
      AND sm.district_code = 144;

    UPDATE public.person
    SET first_name = 'Jarrett'
    WHERE id = gandolfo_person_id;

    UPDATE public.person
    SET first_name = 'Paul', middle_name = 'A.'
    WHERE id = bologna_person_id;
END $$;
