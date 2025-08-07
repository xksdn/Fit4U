package dev.mvc.chat;

import lombok.Data;

@Data
public class MessageSendVO {

    private int message_send_id;         // 메시지 전송 ID (PK)
    private int message_id;            // 메시지 ID (FK -> message.message_id)
    private int trainer_chat_id;         // 트레이너 채팅 세션 ID (FK -> trainer_chat_session.chat_session_id)
    private int faq_chat_id;             // FAQ 채팅 세션 ID (FK -> faq_chat_session.faq_chat_id)
    private String message_send_rdate;      // 메시지 전송 일시 (기본 SYSDATE)
    private String message_sender_type;   // 메시지 전송 주체 타입 ('USER' / 'AI')

}


