package dev.mvc.chat;

import lombok.Data;

@Data
public class FaqChatSessionVO {

    private int faq_chat_id;          // FAQ 채팅 세션 ID (PK)
    private int ip_id;                // IP 정보 ID (FK -> JOIN_IP.ip_id)
    private int member_uuid;          // 회원 UUID (FK -> member.member_uuid, nullable)
    private String faq_chat_rdate;    // 채팅 세션 생성일
    private int faq_chat_count;       // 채팅 메시지 수 (기본 0)

}

