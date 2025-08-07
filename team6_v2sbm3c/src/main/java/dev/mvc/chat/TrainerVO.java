package dev.mvc.chat;

import lombok.Data;

@Data
public class TrainerVO {

    private int trainer_id;                  // 트레이너 ID (PK)
    private String trainer_name;             // 트레이너 이름
    private String trainer_speech_type;              // 발화 방식
    private String trainer_language;         // 언어 (기본 'KR')
    private String trainer_image_path;       // 트레이너 이미지 경로
    private String trainer_tts;              // 트레이너 TTS 정보
    private int trainer_age;                 // 나이 (기본 25)
    private String trainer_gender;           // 성별 (기본 'MAN')
    private int trainer_token_limit;         // 토큰 제한 (기본 1000)
    private String trainer_visible;

}