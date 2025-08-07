
-- 트레이너 샘플 코드 시작

INSERT INTO Trainer (
    trainer_id, trainer_name, trainer_speech_type, trainer_language,
    trainer_image_path, trainer_tts, trainer_age, trainer_gender, trainer_token_limit
) VALUES (
    trainer_seq.NEXTVAL, 'AI Coach Jisoo', 'Friendly', 'KR',
    '/images/trainers/jisoo.png', '/tts/jisoo_tts.mp3', 28, 'WOMAN', 1500
);

INSERT INTO Trainer (
    trainer_id, trainer_name, trainer_speech_type, trainer_language,
    trainer_image_path, trainer_tts, trainer_age, trainer_gender, trainer_token_limit
) VALUES (
    trainer_seq.NEXTVAL, 'Trainer Mark', 'Motivational', 'EN',
    '/images/trainers/mark.png', '/tts/mark_tts.mp3', 32, 'MAN', 2000
);

INSERT INTO Trainer (
    trainer_id, trainer_name, trainer_speech_type, trainer_language,
    trainer_image_path, trainer_tts, trainer_age, trainer_gender, trainer_token_limit
) VALUES (
    trainer_seq.NEXTVAL, 'Coach Hana', 'Calm', 'KR',
    '/images/trainers/hana.png', '/tts/hana_tts.mp3', 26, 'WOMAN', 1200
);

INSERT INTO Trainer (
    trainer_id, trainer_name, trainer_speech_type, trainer_language,
    trainer_image_path, trainer_tts, trainer_age, trainer_gender, trainer_token_limit
) VALUES (
    trainer_seq.NEXTVAL, 'AI Trainer Alex', 'Strict', 'EN',
    '/images/trainers/alex.png', '/tts/alex_tts.mp3', 29, 'MAN', 1800
);

INSERT INTO Trainer (
    trainer_id, trainer_name, trainer_speech_type, trainer_language,
    trainer_image_path, trainer_tts, trainer_age, trainer_gender, trainer_token_limit
) VALUES (
    trainer_seq.NEXTVAL, 'Coach Minji', 'Encouraging', 'KR',
    '/images/trainers/minji.png', '/tts/minji_tts.mp3', 24, 'WOMAN', 1000
);

-- 트레이너 샘플 코드 종료 

-- 트레이너 채팅 세션 시작
INSERT INTO trainer_chat_session (
    trinaer_chat_id, 
    member_uuid, 
    trainer_id, 
    trainer_chat_title, 
    trainer_chat_session_rdate, 
    trainer_chat_count, 
    trainer_chat_seq, 
    trainer_chat_good, 
    trainer_chat_visible
) VALUES (
    trainer_chat_session_seq.nextval,
    21,
    1,
    '상체 루틴 상담',
    SYSDATE - 3,
    2,
    1,
    'Y',
    'Y'
);

INSERT INTO trainer_chat_session (
    trinaer_chat_id, 
    member_uuid, 
    trainer_id, 
    trainer_chat_title, 
    trainer_chat_session_rdate, 
    trainer_chat_count, 
    trainer_chat_seq, 
    trainer_chat_good, 
    trainer_chat_visible
) VALUES (
    trainer_chat_session_seq.nextval,
    21,
    2,
    '식단 피드백 요청',
    SYSDATE - 2,
    1,
    2,
    'N',
    'Y'
);

INSERT INTO trainer_chat_session (
    trinaer_chat_id, 
    member_uuid, 
    trainer_id, 
    trainer_chat_title, 
    trainer_chat_session_rdate, 
    trainer_chat_count, 
    trainer_chat_seq, 
    trainer_chat_good, 
    trainer_chat_visible
) VALUES (
    trainer_chat_session_seq.nextval,
    21,
    1,
    '하체 루틴 질문',
    SYSDATE - 1,
    0,
    3,
    'N',
    'Y'
);

INSERT INTO trainer_chat_session (
    trinaer_chat_id, 
    member_uuid, 
    trainer_id, 
    trainer_chat_title, 
    trainer_chat_session_rdate, 
    trainer_chat_count, 
    trainer_chat_seq, 
    trainer_chat_good, 
    trainer_chat_visible
) VALUES (
    trainer_chat_session_seq.nextval,
    21,
    3,
    '체중 감소 경과 보고',
    SYSDATE,
    2,
    4,
    'Y',
    'N'
);
-- 트레이너 채팅 세션 종료

-- 메세지 시작

INSERT INTO message (
    message_id,
    message_content,
    message_rdate,
    message_content_type,
    message_token_use
) VALUES (
    TO_CHAR(message_seq.nextval),
    '오늘 상체 루틴 진행했습니다.',
    SYSDATE - 2,
    'TEXT',
    120
);

INSERT INTO message (
    message_id,
    message_content,
    message_rdate,
    message_content_type,
    message_token_use
) VALUES (
    TO_CHAR(message_seq.nextval),
    '식단 관련 질문이 있어요.',
    SYSDATE - 1,
    'TEXT',
    95
);

INSERT INTO message (
    message_id,
    message_content,
    message_rdate,
    message_content_type,
    message_token_use
) VALUES (
    TO_CHAR(message_seq.nextval),
    '다음주 상담 예약 가능한가요?',
    SYSDATE,
    'TEXT',
    80
);

INSERT INTO message (
    message_id,
    message_content,
    message_rdate,
    message_content_type,
    message_token_use
) VALUES (
    TO_CHAR(message_seq.nextval),
    '상담 중 전송된 이미지입니다.',
    SYSDATE,
    'IMAGE',
    0
);
-- 메세지 종료

-- 메세지 전송 시작

INSERT INTO message_send (
    message_send_id,
    message_id,
    trainer_chat_session_id,
    faq_chat_id,
    message_send_rdate,
    message_sender_type
) VALUES (
    message_send_seq.nextval,
    '1',
    1,
    NULL,
    SYSDATE - 2,
    'USER'
);

INSERT INTO message_send (
    message_send_id,
    message_id,
    trainer_chat_session_id,
    faq_chat_id,
    message_send_rdate,
    message_sender_type
) VALUES (
    message_send_seq.nextval,
    '2',
    2,
    NULL,
    SYSDATE - 1,
    'TRAINER'
);

INSERT INTO message_send (
    message_send_id,
    message_id,
    trainer_chat_session_id,
    faq_chat_id,
    message_send_rdate,
    message_sender_type
) VALUES (
    message_send_seq.nextval,
    '3',
    3,
    NULL,
    SYSDATE,
    'USER'
);

INSERT INTO message_send (
    message_send_id,
    message_id,
    trainer_chat_session_id,
    faq_chat_id,
    message_send_rdate,
    message_sender_type
) VALUES (
    message_send_seq.nextval,
    '4',
    4,
    NULL,
    SYSDATE,
    'TRAINER'
);
commit;
-- 메세지 전송 종료