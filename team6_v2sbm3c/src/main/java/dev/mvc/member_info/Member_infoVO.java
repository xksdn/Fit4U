package dev.mvc.member_info;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;
import lombok.ToString;
import lombok.Getter;
import lombok.Setter;

@Setter @Getter @ToString
public class Member_infoVO {

  /** 유저 UUID */
  private int member_uuid = 0;
  /** 이름 */
  private String realname= "" ;
  /** 나이 */ 
  private int age = 0;
  /** 성별 */
  private String gender = "";
  /** 키 */
  private int height = 0;
  /** 몸무게 */
  private int weight = 0;
  /** 프로필 사진 */
  private MultipartFile profile_photo = null;
  /** 신체 특이사항 */
  private String health_conditions = "";
  /** 식단 특이사항 */ 
  private String diet_conditions = "";
  
//파일 업로드 관련
  // -----------------------------------------------------------------------------------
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
