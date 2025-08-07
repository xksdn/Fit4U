package dev.mvc.chat;

import lombok.Data;

@Data
public class MessageVO {

    private int message_id;              // 메시지 ID (PK)
    private String message_content;         // 메시지 내용
    private String message_rdate;           // 메시지 생성 일자
    private String message_content_type;    // 메시지 타입 (기본 'TEXT')
    private long message_token_use;         // 메시지 사용 토큰 수

}


