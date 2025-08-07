package dev.mvc.member_contact;

import java.util.Map;

public interface MemberContactProcInter {

  /**
   * 연락 내용 정보 삽입
   * 사용되는 map key:
   * - contact_details_title
   * - contact_details_text_content
   * - contact_details_file_name
   * - contact_details_file_path
   * - contact_details_prompt
   * - contact_details_preview_url
   * - contact_details_tags
   *
   * @param map 연락 내용 정보
   * @return 삽입 성공 시 1
   */
  public int insertContactDetailsFromMap(Map map);

  /**
   * 관리자 전송 기록 삽입
   * 사용되는 map key:
   * - member_uuid
   * - staff_uuid
   * - contact_details_id
   * - contact_type
   *
   * @param map 전송 기록 정보
   * @return 삽입 성공 시 1
   */
  public int insertStaffSendFromMap(Map map);
  public int insertStaffSendFromParams(int member_uuid, int staff_uuid, int contact_details_id, String contact_type);
  
  
  /**
   * contact_details_id(PK)로 연락 내용 상세 조회
   * @param contact_details_id 연락 내용 ID
   * @return ContactDetailsVO
   */
  public ContactDetailsVO selectContactDetailsVOFromContactDetailsID(int contact_details_id);

  /**
   * staff_send_id(PK)로 관리자 전송 기록 조회
   * @param staff_send_id 전송 기록 ID
   * @return StaffSendVO
   */
  public StaffSendVO selectStaffSendVOFromStaffSendID(int staff_send_id);
  
//총 staffSendRecord 갯수
  public int countTotalStaffSendRecord();
  
  //당일 staffSendRecord 갯수
  public int countTodayStaffSendRecord();

}