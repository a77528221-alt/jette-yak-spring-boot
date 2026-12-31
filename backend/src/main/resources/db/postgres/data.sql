-- 연습용 데이터. 실제 사람이나 실제 약이 아니며, 복약 판단에 쓰면 안 된다.
-- 여러 번 실행해도 같은 데이터가 두 번 들어가지 않는다.
-- 연습용 비밀번호는 모두 practice1234. 예전 SHA-256 값이며, 처음 로그인하면 BCrypt로 바뀐다.

INSERT INTO families (family_id, family_name) VALUES (1, '연습 가족') ON CONFLICT DO NOTHING;

INSERT INTO users (user_id, login_id, password_hash, email, nickname, role, is_admin, is_virtual, family_id, birthdate, sex, is_pregnant) VALUES
 (1, 'test12', '6e1a4e7225904334a8014bcb264b809839eebc2cf36789bdc855f14e7b14660f', 'test12@example.com', '연습이', 'GUAR', 'N', 'N', 1, '1998-03-02', 'F', 0),
 (2, 'friend12', '6e1a4e7225904334a8014bcb264b809839eebc2cf36789bdc855f14e7b14660f', 'friend12@example.com', '친구', 'USER', 'N', 'N', NULL, '1997-07-07', 'M', 0),
 (3, 'admin12', '6e1a4e7225904334a8014bcb264b809839eebc2cf36789bdc855f14e7b14660f', 'admin12@example.com', '관리자', 'USER', 'Y', 'N', NULL, '1990-01-01', 'F', 0),
 (4, NULL, NULL, 'virtual_demo@example.com', '할머니', 'PROT', 'N', 'Y', 1, '1950-05-05', 'F', 0)
ON CONFLICT DO NOTHING;
INSERT INTO family_members (family_id, user_id) VALUES (1, 1), (1, 4) ON CONFLICT DO NOTHING;
INSERT INTO family_groups (family_id) VALUES (1) ON CONFLICT DO NOTHING;
INSERT INTO user_meal_times (user_id, day_type, breakfast_time, lunch_time, dinner_time, bedtime) VALUES
 (1, 'WEEKDAY', '07:30', '12:00', '18:30', '22:00'),
 (1, 'WEEKEND', '09:00', '13:00', '19:00', '23:00'),
 (4, 'WEEKDAY', '08:00', '12:00', '18:00', '21:00')
ON CONFLICT DO NOTHING;

INSERT INTO medications (medication_id, edi_code, item_name, entp_name, class_name, material_name, etc_otc_code, efficacy, usage_dosage) VALUES
 ('900000001', '990000001', '연습감기정(가나다성분)', '연습제약', '연습용 감기약', '가나다성분', '일반의약품', '연습용 효능 설명입니다.', '연습용 복용 방법입니다.'),
 ('900000002', '990000002', '연습소화정(라마바성분)', '연습제약', '연습용 소화제', '라마바성분', '일반의약품', '연습용 효능 설명입니다.', '연습용 복용 방법입니다.'),
 ('900000003', '990000003', '연습혈압정(사아자성분)', '샘플약품', '연습용 혈압약', '사아자성분', '전문의약품', '연습용 효능 설명입니다.', '연습용 복용 방법입니다.'),
 ('900000004', '990000004', '연습비타민 C정', '샘플약품', '연습용 비타민', '차카타성분/파하성분', '일반의약품', '연습용 효능 설명입니다.', '연습용 복용 방법입니다.')
ON CONFLICT DO NOTHING;
INSERT INTO medication_interactions (interaction_id, ingr_a_name, ingr_b_name, taboo_type, taboo_effect, grade) VALUES
 (1, '가나다성분', '사아자성분', 4, '연습용 병용금기 설명', NULL)
ON CONFLICT DO NOTHING;
INSERT INTO ingredient_master (ingredient_id, canonical_name, normalized_name) VALUES
 (1, '가나다성분', '가나다성분'), (2, '라마바성분', '라마바성분'), (3, '사아자성분', '사아자성분'),
 (4, '차카타성분', '차카타성분'), (5, '파하성분', '파하성분')
ON CONFLICT DO NOTHING;
INSERT INTO ingredient_aliases (normalized_alias, ingredient_id, alias_name)
 SELECT normalized_name, ingredient_id, canonical_name FROM ingredient_master WHERE ingredient_id <= 5
ON CONFLICT DO NOTHING;
INSERT INTO medication_ingredients (medication_id, normalized_raw_name, raw_name, ingredient_id) VALUES
 ('900000001', '가나다성분', '가나다성분', 1), ('900000002', '라마바성분', '라마바성분', 2),
 ('900000003', '사아자성분', '사아자성분', 3), ('900000004', '차카타성분', '차카타성분', 4),
 ('900000004', '파하성분', '파하성분', 5)
ON CONFLICT DO NOTHING;

INSERT INTO prescriptions (prescription_id, user_id, dispensed_date, total_days, ai_summary_json) VALUES
 (1, 1, CAST(kst_now() AS DATE), 5, '{"hospitalName":"연습의원","nickname":"연습 감기약"}')
ON CONFLICT DO NOTHING;
INSERT INTO prescription_items (item_id, prescription_id, medication_id, daily_dose, daily_frequency, total_days, usage_timing) VALUES
 (1, 1, '900000001', 1, 3, 5, '식후 30분'), (2, 1, '900000002', 1, 3, 5, '식후 30분')
ON CONFLICT DO NOTHING;

-- 위에서 번호를 직접 넣었으므로 다음 자동 번호를 뒤로 맞춘다.
SELECT setval(pg_get_serial_sequence('families','family_id'), (SELECT MAX(family_id) FROM families));
SELECT setval(pg_get_serial_sequence('users','user_id'), (SELECT MAX(user_id) FROM users));
SELECT setval(pg_get_serial_sequence('prescriptions','prescription_id'), (SELECT MAX(prescription_id) FROM prescriptions));
SELECT setval(pg_get_serial_sequence('prescription_items','item_id'), (SELECT MAX(item_id) FROM prescription_items));
SELECT setval(pg_get_serial_sequence('medication_interactions','interaction_id'), (SELECT MAX(interaction_id) FROM medication_interactions));
SELECT setval('ingredient_master_seq', (SELECT MAX(ingredient_id) FROM ingredient_master));
