-- 2027 Senate members, from LBDC's 2027 Senate member list.
-- Members are found by their 2025 short name and district, not by id.
-- District 35 is vacant (see V20261201.1617__stewart_cousins_departure.sql),
-- and KAWAS (SD12) already has a 2027 row (V20261116.1643__add_member_kawas.sql).

-- Returning senators, by 2025 short name. MURRAY, RIVERA and RYAN C get new short names.
WITH returning_senator(district, short_name_2025, short_name_2027) AS (
    VALUES (2, 'MATTERA', 'MATTERA'),
           (3, 'MURRAY', 'MURRAY D'),
           (4, 'MARTINEZ', 'MARTINEZ'),
           (5, 'RHOADS', 'RHOADS'),
           (6, 'BYNOE', 'BYNOE'),
           (10, 'SANDERS', 'SANDERS'),
           (11, 'STAVISKY', 'STAVISKY'),
           (14, 'COMRIE', 'COMRIE'),
           (15, 'ADDABBO', 'ADDABBO'),
           (16, 'LIU', 'LIU'),
           (18, 'SALAZAR', 'SALAZAR'),
           (19, 'PERSAUD', 'PERSAUD'),
           (20, 'MYRIE', 'MYRIE'),
           (21, 'PARKER', 'PARKER'),
           (22, 'SUTTON', 'SUTTON'),
           (23, 'SCARCELLA-SPANTON', 'SCARCELLA-SPANTON'),
           (24, 'LANZA', 'LANZA'),
           (25, 'BRISPORT', 'BRISPORT'),
           (26, 'GOUNARDES', 'GOUNARDES'),
           (28, 'KRUEGER', 'KRUEGER'),
           (29, 'SERRANO', 'SERRANO'),
           (30, 'CLEARE', 'CLEARE'),
           (31, 'JACKSON', 'JACKSON'),
           (32, 'SEPULVEDA', 'SEPULVEDA'),
           (33, 'RIVERA', 'RIVERA G'),
           (34, 'FERNANDEZ', 'FERNANDEZ'),
           (36, 'BAILEY', 'BAILEY'),
           (37, 'MAYER', 'MAYER'),
           (40, 'HARCKHAM', 'HARCKHAM'),
           (41, 'HINCHEY', 'HINCHEY'),
           (42, 'SKOUFIS', 'SKOUFIS'),
           (45, 'STEC', 'STEC'),
           (46, 'FAHY', 'FAHY'),
           (47, 'BOTTCHER', 'BOTTCHER'),
           (48, 'MAY', 'MAY'),
           (49, 'WALCZYK', 'WALCZYK'),
           (50, 'RYAN C', 'RYAN'),
           (52, 'WEBB', 'WEBB'),
           (53, 'GRIFFO', 'GRIFFO'),
           (54, 'HELMING', 'HELMING'),
           (55, 'BROUK', 'BROUK'),
           (56, 'COONEY', 'COONEY'),
           (57, 'BORRELLO', 'BORRELLO'),
           (58, 'O''MARA', 'O''MARA'),
           (59, 'GONZALEZ', 'GONZALEZ'),
           (60, 'GALLIVAN', 'GALLIVAN'),
           (62, 'ORTT', 'ORTT'),
           (63, 'BASKIN', 'BASKIN')
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT m.id, r.short_name_2027, 2027, r.district
FROM returning_senator r
JOIN public.session_member sm
  ON sm.session_year = 2025
 AND sm.lbdc_short_name = r.short_name_2025
 AND sm.district_code = r.district
 AND NOT sm.alternate
JOIN public.member m ON m.id = sm.member_id AND m.chamber = 'senate';

-- Senators from 2025 who are not returning.
UPDATE public.member m
SET incumbent = false
FROM public.session_member sm
WHERE sm.member_id = m.id
  AND m.chamber = 'senate'
  AND sm.session_year = 2025
  AND (sm.district_code, sm.lbdc_short_name) IN (
      VALUES (1, 'PALUMBO'),
             (7, 'MARTINS'),
             (8, 'WEIK'),
             (9, 'CANZONERI-FITZPATRICK'),
             (13, 'RAMOS'),
             (17, 'CHAN'),
             (27, 'KAVANAGH'),
             (38, 'WEBER'),
             (39, 'ROLISON'),
             (43, 'ASHBY'),
             (44, 'TEDISCO'),
             (51, 'OBERACKER'),
             (61, 'ZELLNER')
  );

-- Assembly members moving to the Senate keep their person and get a new senate member.
WITH moving_member(district, short_name, assembly_district, assembly_short_name) AS (
    VALUES (7, 'BLUMENCRANZ', 15, 'BLUMENCRANZ'),
           (8, 'GANDOLFO', 7, 'GANDOLFO'),
           (13, 'GONZALEZ-ROJAS', 34, 'GONZALEZ-ROJAS'),
           (27, 'LEE', 65, 'LEE'),
           (51, 'TAGUE', 102, 'TAGUE'),
           (61, 'RIVERA J', 149, 'RIVERA')
),
assembly_member AS (
    UPDATE public.member m
    SET incumbent = false
    FROM moving_member mv
    JOIN public.session_member sm
      ON sm.session_year = 2025
     AND sm.lbdc_short_name = mv.assembly_short_name
     AND sm.district_code = mv.assembly_district
    WHERE m.id = sm.member_id
      AND m.chamber = 'assembly'
    RETURNING m.person_id, mv.district, mv.short_name
),
senate_member AS (
    INSERT INTO public.member(person_id, chamber, incumbent)
    SELECT person_id, 'senate', true FROM assembly_member
    RETURNING id, person_id
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT s.id, a.short_name, 2027, a.district
FROM senate_member s
JOIN assembly_member a USING (person_id);

-- New senators with no earlier person or member.
WITH new_senator(district, short_name, first_name, middle_name, last_name) AS (
    VALUES (1, 'MURRAY C', 'Christopher', '', 'Murray'),
           (9, 'VIDER', 'Lisa', 'M.', 'Vider'),
           (17, 'HE', 'Larry', '', 'He'),
           (38, 'RAND', 'Joe', '', 'Rand'),
           (39, 'KAUL', 'Lisa', '', 'Kaul'),
           (43, 'LANDER', 'Devin', '', 'Lander'),
           (44, 'ROGERSON', 'Sarah', '', 'Rogerson')
),
p AS (
    INSERT INTO public.person(first_name, middle_name, last_name)
    SELECT first_name, middle_name, last_name FROM new_senator
    RETURNING id, first_name, middle_name, last_name
),
m AS (
    INSERT INTO public.member(person_id, chamber, incumbent)
    SELECT id, 'senate', true FROM p
    RETURNING id, person_id
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT m.id, ns.short_name, 2027, ns.district
FROM m
JOIN p ON p.id = m.person_id
JOIN new_senator ns USING (first_name, middle_name, last_name);

-- Fail unless every district but 35 has exactly one 2027 senator and the
-- incumbent senators are exactly the 2027 senators.
DO $$
BEGIN
    IF (SELECT count(*) <> 62 OR count(DISTINCT sm.district_code) <> 62
               OR bool_or(sm.district_code = 35) OR bool_or(NOT m.incumbent)
        FROM public.session_member sm
        JOIN public.member m ON m.id = sm.member_id
        WHERE sm.session_year = 2027 AND m.chamber = 'senate' AND NOT sm.alternate)
    THEN
        RAISE EXCEPTION '2027 senate session members are not one incumbent per district 1-63 except 35';
    END IF;

    IF EXISTS (SELECT 1
               FROM public.member m
               WHERE m.chamber = 'senate' AND m.incumbent
                 AND NOT EXISTS (SELECT 1 FROM public.session_member sm
                                 WHERE sm.member_id = m.id AND sm.session_year = 2027))
    THEN
        RAISE EXCEPTION 'An incumbent senator has no 2027 session member';
    END IF;
END $$;
