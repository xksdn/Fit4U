package dev.mvc.chat;

import lombok.Data;

@Data
public class MessageHistoryDTO {

    private int message_send_id;
    private String message_id;
    private String message_content;
    private String message_content_type;
    private int message_token_use;
    private String message_send_rdate;
    private String message_sender_type;
    private int trainer_chat_session_id;
}

