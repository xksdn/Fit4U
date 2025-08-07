package dev.mvc.record.food;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Timestamp;

/**

CREATE TABLE food_record (
        frecord_id      NUMBER(7)       NOT NULL PRIMARY KEY,
        member_uuid     NUMBER(7)       NOT NULL,
        frecord_date    DATE            NOT NULL,
        meal_type       VARCHAR(10)    NOT NULL,
        FOREIGN KEY (member_uuid) REFERENCES member (member_uuid)
 );
 */


@Data
public class FoodrecordVO {

  /** 식사 기록 id */
  private int frecord_id;

  /** 사용자 id */
  private int member_uuid;

  /** 기록 날짜 */
  private Timestamp frecord_date;

  private String frecord_date_str;

  /** 끼니 (아침, 점심, 저녁, 간식) */
  private String meal_type;

  /**
   이미지 파일
   <input type='file' class="form-control" name='file1MF' id='file1MF'
   value='' placeholder="파일 선택">
   */
  private MultipartFile file1MF = null;
  /** 메인 이미지 크기 단위, 파일 크기 */
  private String size1_label = "";
  /** 메인 이미지 */
  private String file1 = "";
  /** 실제 저장된 메인 이미지 */
  private String file1saved = "";
  /** 메인 이미지 preview */
  private String thumb1 = "";
  /** 메인 이미지 크기 */
  private long size1 = 0;

}
