package dev.mvc.chat;

import lombok.Data;

@Data
public class QuickQuestionVO {

    private int QUICK_QUESTION_ID;         // NUMBER NOT NULL, PK
    private int TRAINER_CHAT_ID;           // NUMBER NOT NULL, FK
    private String QUICK_QUESTION_CONTENT;  // VARCHAR2(200) NOT NULL
    private String CREATED_AT;                // DATE DEFAULT SYSDATE
    private String UPDATED_AT;                // DATE
    private String IS_VISIBLE;              // CHAR(1) DEFAULT 'Y'

}