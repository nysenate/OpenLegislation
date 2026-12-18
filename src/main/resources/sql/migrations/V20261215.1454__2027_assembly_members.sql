-- 2027 Assembly members, from LBDC's 2027 Assembly member list.
-- Members are found by their earlier short name and district, not by id.
-- JEREIS (AD90) already has a 2027 row (V20261119.1343__add_member_jereis.sql),
-- and the members who moved to the Senate were retired from the Assembly by
-- V20261215.1439__2027_senate_members.sql.

-- Returning members, by 2025 short name. ROMERO gets a new short name.
WITH returning_member(district, short_name_2025, short_name_2027) AS (
    VALUES (1, 'SCHIAVONI', 'SCHIAVONI'),
           (2, 'GIGLIO', 'GIGLIO'),
           (4, 'KASSAY', 'KASSAY'),
           (5, 'SMITH', 'SMITH'),
           (6, 'RAMOS', 'RAMOS'),
           (8, 'FITZPATRICK', 'FITZPATRICK'),
           (9, 'DURSO', 'DURSO'),
           (10, 'STERN', 'STERN'),
           (11, 'O''PHARROW', 'O''PHARROW'),
           (13, 'LAVINE', 'LAVINE'),
           (17, 'MIKULIN', 'MIKULIN'),
           (18, 'BURROUGHS', 'BURROUGHS'),
           (19, 'RA', 'RA'),
           (20, 'BROWN E', 'BROWN E'),
           (21, 'GRIFFIN', 'GRIFFIN'),
           (22, 'SOLAGES', 'SOLAGES'),
           (24, 'WEPRIN', 'WEPRIN'),
           (25, 'ROZIC', 'ROZIC'),
           (26, 'BRAUNSTEIN', 'BRAUNSTEIN'),
           (27, 'BERGER', 'BERGER'),
           (28, 'HEVESI', 'HEVESI'),
           (29, 'HYNDMAN', 'HYNDMAN'),
           (31, 'ANDERSON', 'ANDERSON'),
           (33, 'VANEL', 'VANEL'),
           (35, 'HOOKS', 'HOOKS'),
           (36, 'MORENO', 'MORENO'),
           (39, 'CRUZ', 'CRUZ'),
           (40, 'KIM', 'KIM'),
           (41, 'YEGER', 'YEGER'),
           (42, 'BICHOTTE HERMELYN', 'BICHOTTE HERMELYN'),
           (43, 'CUNNINGHAM', 'CUNNINGHAM'),
           (44, 'CARROLL R', 'CARROLL R'),
           (47, 'COLTON', 'COLTON'),
           (48, 'EICHENSTEIN', 'EICHENSTEIN'),
           (50, 'GALLAGHER', 'GALLAGHER'),
           (51, 'MITAYNES', 'MITAYNES'),
           (52, 'SIMON', 'SIMON'),
           (53, 'DAVILA', 'DAVILA'),
           (55, 'WALKER', 'WALKER'),
           (57, 'FORREST', 'FORREST'),
           (58, 'CHANDLER-WATERMAN', 'CHANDLER-WATERMAN'),
           (59, 'WILLIAMS', 'WILLIAMS'),
           (60, 'LUCAS', 'LUCAS'),
           (61, 'FALL', 'FALL'),
           (62, 'REILLY', 'REILLY'),
           (63, 'PIROZZOLO', 'PIROZZOLO'),
           (64, 'TANNOUSIS', 'TANNOUSIS'),
           (67, 'ROSENTHAL', 'ROSENTHAL'),
           (70, 'WRIGHT', 'WRIGHT'),
           (71, 'TAYLOR', 'TAYLOR'),
           (72, 'DE LOS SANTOS', 'DE LOS SANTOS'),
           (74, 'POWERS', 'POWERS'),
           (75, 'SIMONE', 'SIMONE'),
           (76, 'SEAWRIGHT', 'SEAWRIGHT'),
           (77, 'DAIS', 'DAIS'),
           (78, 'ALVAREZ', 'ALVAREZ'),
           (79, 'JACKSON', 'JACKSON'),
           (80, 'ZACCARO', 'ZACCARO'),
           (81, 'DINOWITZ', 'DINOWITZ'),
           (82, 'BENEDETTO', 'BENEDETTO'),
           (83, 'HEASTIE', 'HEASTIE'),
           (84, 'SEPTIMO', 'SEPTIMO'),
           (85, 'TORRES', 'TORRES'),
           (86, 'TAPIA', 'TAPIA'),
           (87, 'REYES', 'REYES'),
           (88, 'PAULIN', 'PAULIN'),
           (89, 'PRETLOW', 'PRETLOW'),
           (91, 'OTIS', 'OTIS'),
           (92, 'SHIMSKY', 'SHIMSKY'),
           (93, 'BURDICK', 'BURDICK'),
           (94, 'SLATER', 'SLATER'),
           (95, 'LEVENBERG', 'LEVENBERG'),
           (96, 'CARROLL P', 'CARROLL P'),
           (97, 'WIEDER', 'WIEDER'),
           (98, 'BRABENEC', 'BRABENEC'),
           (99, 'EACHUS', 'EACHUS'),
           (100, 'KAY', 'KAY'),
           (101, 'MAHER', 'MAHER'),
           (103, 'SHRESTHA', 'SHRESTHA'),
           (104, 'JACOBSON', 'JACOBSON'),
           (105, 'BEEPHAN', 'BEEPHAN'),
           (106, 'BARRETT', 'BARRETT'),
           (108, 'MCDONALD', 'MCDONALD'),
           (109, 'ROMERO', 'ROMERO G'),
           (110, 'STECK', 'STECK'),
           (111, 'SANTABARBARA', 'SANTABARBARA'),
           (112, 'WALSH', 'WALSH'),
           (113, 'WOERNER', 'WOERNER'),
           (114, 'SIMPSON', 'SIMPSON'),
           (115, 'CASHMAN', 'CASHMAN'),
           (116, 'GRAY', 'GRAY'),
           (121, 'ANGELINO', 'ANGELINO'),
           (122, 'MILLER', 'MILLER'),
           (124, 'FRIEND', 'FRIEND'),
           (125, 'KELLES', 'KELLES'),
           (127, 'STIRPE', 'STIRPE'),
           (128, 'HUNTER', 'HUNTER'),
           (132, 'PALMESANO', 'PALMESANO'),
           (133, 'BAILEY', 'BAILEY'),
           (134, 'JENSEN', 'JENSEN'),
           (135, 'LUNSFORD', 'LUNSFORD'),
           (136, 'CLARK', 'CLARK'),
           (137, 'MEEKS', 'MEEKS'),
           (138, 'BRONSON', 'BRONSON'),
           (139, 'HAWLEY', 'HAWLEY'),
           (140, 'CONRAD', 'CONRAD'),
           (142, 'BURKE', 'BURKE'),
           (144, 'BOLOGNA', 'BOLOGNA'),
           (146, 'MCMAHON', 'MCMAHON'),
           (147, 'DIPIETRO', 'DIPIETRO'),
           (148, 'SEMPOLINSKI', 'SEMPOLINSKI'),
           (150, 'MOLITOR', 'MOLITOR')
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT m.id, r.short_name_2027, 2027, r.district
FROM returning_member r
JOIN public.session_member sm
  ON sm.session_year = 2025
 AND sm.lbdc_short_name = r.short_name_2025
 AND sm.district_code = r.district
 AND NOT sm.alternate
JOIN public.member m ON m.id = sm.member_id AND m.chamber = 'assembly';

-- Members from 2025 who are not returning.
UPDATE public.member m
SET incumbent = false
FROM public.session_member sm
WHERE sm.member_id = m.id
  AND m.chamber = 'assembly'
  AND sm.session_year = 2025
  AND (sm.district_code, sm.lbdc_short_name) IN (
      VALUES (3, 'DESTEFANO'),
             (12, 'BROWN K'),
             (14, 'MCDONOUGH'),
             (16, 'NORBER'),
             (23, 'PHEFFER AMATO'),
             (30, 'RAGA'),
             (32, 'COOK'),
             (37, 'VALDEZ'),
             (38, 'RAJKUMAR'),
             (45, 'NOVAKHOV'),
             (46, 'BROOK-KRASNY'),
             (49, 'CHANG'),
             (54, 'DILAN'),
             (56, 'ZINERMAN'),
             (66, 'GLICK'),
             (68, 'GIBBS'),
             (69, 'LASHER'),
             (73, 'BORES'),
             (107, 'BENDETT'),
             (117, 'BLANKENBUSH'),
             (118, 'SMULLEN'),
             (119, 'BUTTENSCHON'),
             (120, 'BARCLAY'),
             (123, 'LUPARDO'),
             (126, 'LEMONDES'),
             (129, 'MAGNARELLI'),
             (130, 'MANKTELOW'),
             (131, 'GALLAHAN'),
             (141, 'PEOPLES-STOKES'),
             (143, 'CHLUDZINSKI'),
             (145, 'MORINELLO')
  );

-- Marcus Molinaro returns to the Assembly (AD103 in 2009 and 2011) and keeps his member.
WITH molinaro AS (
    UPDATE public.member m
    SET incumbent = true
    FROM public.session_member sm
    WHERE sm.member_id = m.id
      AND m.chamber = 'assembly'
      AND sm.session_year = 2011
      AND sm.lbdc_short_name = 'MOLINARO'
      AND sm.district_code = 103
    RETURNING m.id
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT id, 'MOLINARO', 2027, 102 FROM molinaro;

-- New members with no earlier person or member.
WITH new_member(district, short_name, first_name, middle_name, last_name) AS (
    VALUES (3, 'SLAUGHTER', 'Joshua', '', 'Slaughter'),
           (7, 'KUHN', 'DawnMarie', '', 'Kuhn'),
           (12, 'HERSKOWITZ', 'Craig', '', 'Herskowitz'),
           (14, 'FREDERICKS', 'Shannon', '', 'Fredericks'),
           (15, 'PIRONI', 'Paulo', '', 'Pironi'),
           (16, 'KEISERMAN', 'Kim', '', 'Keiserman'),
           (23, 'OSINA', 'Pesach', '', 'Osina'),
           (30, 'MARTINEZ', 'Patrick', '', 'Martinez'),
           (32, 'HEZEKIAH', 'Nathaniel', '', 'Hezekiah'),
           (34, 'ROMERO B', 'Brian', '', 'Romero'),
           (37, 'KATTAN', 'Samantha', '', 'Kattan'),
           (38, 'ORKIN', 'David', '', 'Orkin'),
           (45, 'COHEN-SABAN', 'Joey', '', 'Cohen-Saban'),
           (46, 'MCCREIGHT', 'Chris', '', 'McCreight'),
           (49, 'XIE', 'Joyce', '', 'Xie'),
           (54, 'CELESTE TATE', 'Christian', '', 'Celeste Tate'),
           (56, 'HUNTLEY', 'Eon', '', 'Huntley'),
           (65, 'SAIRITUPAC', 'Illapa', '', 'Sairitupac'),
           (66, 'SIFFERT', 'David', '', 'Siffert'),
           (68, 'AYALA', 'Diana', '', 'Ayala'),
           (69, 'NORTHRUP', 'Eli', '', 'Northrup'),
           (73, 'ARONSON', 'Vanessa', '', 'Aronson'),
           (107, 'PIERCE', 'Chloe', '', 'Pierce'),
           (117, 'NABYWANIEC', 'Tammy', '', 'Nabywaniec'),
           (118, 'SCRIBNER', 'Heather', '', 'Scribner'),
           (119, 'GENTILE', 'Michael', '', 'Gentile'),
           (120, 'WEATHERUP', 'Jim', '', 'Weatherup'),
           (123, 'NORTON', 'Dan', '', 'Norton'),
           (126, 'PHILLIPS', 'Ian', '', 'Phillips'),
           (129, 'BROWN M', 'Maurice', '', 'Brown'),
           (130, 'DOBBINS', 'George', '', 'Dobbins'),
           (131, 'BENJAMIN', 'Mark', '', 'Benjamin'),
           (141, 'HALTON-POPE', 'Leah', '', 'Halton-Pope'),
           (143, 'TAUGHRIN', 'Ryan', '', 'Taughrin'),
           (145, 'WYDYSH', 'Becky', '', 'Wydysh'),
           (149, 'BOJAK', 'Adam', '', 'Bojak')
),
p AS (
    INSERT INTO public.person(first_name, middle_name, last_name)
    SELECT first_name, middle_name, last_name FROM new_member
    RETURNING id, first_name, middle_name, last_name
),
m AS (
    INSERT INTO public.member(person_id, chamber, incumbent)
    SELECT id, 'assembly', true FROM p
    RETURNING id, person_id
)
INSERT INTO public.session_member(member_id, lbdc_short_name, session_year, district_code)
SELECT m.id, nm.short_name, 2027, nm.district
FROM m
JOIN p ON p.id = m.person_id
JOIN new_member nm USING (first_name, middle_name, last_name);

-- Fail unless every district has exactly one 2027 member and the incumbent
-- Assembly members are exactly the 2027 members.
DO $$
BEGIN
    IF (SELECT count(*) <> 150 OR count(DISTINCT sm.district_code) <> 150
               OR bool_or(sm.district_code NOT BETWEEN 1 AND 150) OR bool_or(NOT m.incumbent)
        FROM public.session_member sm
        JOIN public.member m ON m.id = sm.member_id
        WHERE sm.session_year = 2027 AND m.chamber = 'assembly' AND NOT sm.alternate)
    THEN
        RAISE EXCEPTION '2027 assembly session members are not one incumbent per district 1-150';
    END IF;

    IF EXISTS (SELECT 1
               FROM public.member m
               WHERE m.chamber = 'assembly' AND m.incumbent
                 AND NOT EXISTS (SELECT 1 FROM public.session_member sm
                                 WHERE sm.member_id = m.id AND sm.session_year = 2027))
    THEN
        RAISE EXCEPTION 'An incumbent assembly member has no 2027 session member';
    END IF;
END $$;
