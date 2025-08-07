package dev.mvc.chat;

import lombok.Data;

@Data
public class TrainerChatSessionVO {

    private int trainer_chat_id;               // 채팅 세션 ID (PK)
    private int member_uuid;                 // 회원 UUID (FK)
    private int trainer_id;                  // 트레이너 ID (FK)
    private String trainer_chat_title;          // 트레이너 채팅 제목
    private String trainer_chat_session_rdate;  // 세션 생성일
    private int trainer_chat_count;             // 채팅 메시지 수
    private int trainer_chat_seq;               // 채팅 시퀀스
    private String trainer_chat_good;           // 좋아요 여부 (Y/N)
    private String trainer_chat_visible;        // 사용자 삭제 요청 처리 여부 (Y/N)
    
    private String trainer_name; //조인전용
}
