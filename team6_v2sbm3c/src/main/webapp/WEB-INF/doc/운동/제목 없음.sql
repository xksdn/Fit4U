INSERT INTO exercise (
    routine_id, member_uuid, routine_name, goal, goal_weight, edate, diff, period, tdee, avg_kcal
) VALUES (
    10001, 21, '체중감량 루틴', '체중감량', 68, TO_DATE('2025-07-15', 'YYYY-MM-DD'), 1, 7, 2267, 198
);

-- Day 1
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '실내 자전거(좌식)', 1, 30, '분', 180, NULL, 1);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '스탠딩 힙 어브덕션', 3, 15, '개', 30, NULL, 1);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '브릿지', 3, 15, '개', 30, NULL, 1);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '데드버그', 3, 12, '개', 25, NULL, 1);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '고양이-소 스트레칭', 2, 10, '회', 5, NULL, 1);

-- Day 2
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '암 서클(팔 돌리기)', 3, 30, '초', 10, NULL, 2);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '시팅 카프레이즈', 3, 20, '개', 15, NULL, 2);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '푸쉬업(무릎 대고)', 3, 10, '개', 20, NULL, 2);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '백 익스텐션(맨몸)', 3, 12, '개', 20, NULL, 2);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '시팅 니업(의자에 앉아 무릎 들어올리기)', 3, 15, '개', 15, NULL, 2);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '목 스트레칭', 2, 10, '회', 2, NULL, 2);

-- Day 3
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '실내 자전거(좌식)', 1, 30, '분', 180, NULL, 3);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '슈퍼맨 자세', 3, 12, '개', 20, NULL, 3);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '팔꿈치 플랭크(무릎 대고)', 3, 20, '초', 10, NULL, 3);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '시팅 트위스트(의자에 앉아 상체 비틀기)', 3, 15, '개', 10, NULL, 3);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '고양이-소 스트레칭', 2, 10, '회', 5, NULL, 3);

-- Day 4
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '전신 스트레칭', 3, 5, '분', 10, NULL, 4);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '목 스트레칭', 2, 10, '회', 2, NULL, 4);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '어깨 스트레칭', 2, 10, '회', 2, NULL, 4);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '고양이-소 스트레칭', 2, 10, '회', 5, NULL, 4);

-- Day 5
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '실내 자전거(좌식)', 1, 30, '분', 180, NULL, 5);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '푸쉬업(무릎 대고)', 3, 10, '개', 20, NULL, 5);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '데드버그', 3, 12, '개', 25, NULL, 5);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '시팅 트위스트(의자에 앉아 상체 비틀기)', 3, 15, '개', 10, NULL, 5);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '고양이-소 스트레칭', 2, 10, '회', 5, NULL, 5);

-- Day 6
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '암 서클(팔 돌리기)', 3, 30, '초', 10, NULL, 6);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '슈퍼맨 자세', 3, 12, '개', 20, NULL, 6);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '팔꿈치 플랭크(무릎 대고)', 3, 20, '초', 10, NULL, 6);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '시팅 니업(의자에 앉아 무릎 들어올리기)', 3, 15, '개', 15, NULL, 6);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '목 스트레칭', 2, 10, '회', 2, NULL, 6);

-- Day 7
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '실내 자전거(좌식)', 1, 30, '분', 180, NULL, 7);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '브릿지', 3, 15, '개', 30, NULL, 7);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '데드버그', 3, 12, '개', 25, NULL, 7);
INSERT INTO exercise_detail VALUES (exercise_detail_seq.NEXTVAL, 10001, '고양이-소 스트레칭', 2, 10, '회', 5, NULL, 7);


    SELECT title, contentsno
    FROM contents
    WHERE member_uuid = 1
    ORDER BY contentsno DESC
    