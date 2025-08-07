package dev.mvc.member_contact;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface MemberContactDAOInter {
  
  
  // INSERT 실행 블록 시작 ---------------------------------------------------------------- //
  
  
  /**
   * contact_details 테이블에 새로운 연락 내용을 삽입합니다.
   *
   * 전달받는 VO 객체에는 다음 필드를 설정해야 합니다:
   * - contact_details_title             : String, 제목
   * - contact_details_text_content  : String, 텍스트 내용
   * - contact_details_file_name     : String, 첨부파일 이름
   * - contact_details_file_path       : String, 첨부파일 경로
   * - contact_details_prompt        : String, 이미지 생성 프롬프트
   * - contact_details_preview_url   : String, 미리보기 이미지 URL
   * - contact_details_tags            : String, 태그 (쉼표로 구분)
   *
   * ※ contact_details_id는 Mapper에서 selectKey로 시퀀스를 통해 자동 생성됩니다.
   * ※ contact_details_rdate, contact_details_mdate는 SYSDATE로 자동 입력됩니다.
   *
   * @param contactDetailsVO 삽입할 연락 내용 정보를 담은 VO 객체
   * @return 삽입 성공 시 1, 실패 시 0
   */
  public int insertContactDetailsFromVO(ContactDetailsVO contactDetailsVO); 
  
  
  /**
   * staff_send 테이블에 연락 전송 기록을 삽입합니다.
   *
   * 전달받는 VO 객체에는 다음 필드를 설정해야 합니다:
   * - member_uuid          : int, 연락을 받는 회원 UUID
   * - staff_uuid               : int, 연락을 보낸 관리자 UUID
   * - contact_details_id     : int, 전송한 연락 내용 ID (contact_details 테이블 참조)
   * - contact_type           : String, 전송 방식 (예: "sms", "mms", "email")
   *
   * ※ staff_send_id는 MyBatis Mapper에서 selectKey로 시퀀스를 통해 자동 생성됩니다.
   * ※ send_rdate는 SYSDATE로 DB에서 자동 입력되므로 VO에 따로 설정할 필요는 없습니다.
   *
   * @param staffSendVO 삽입할 데이터가 담긴 VO 객체
   * @return 삽입 성공 시 1, 실패 시 0
   */
  public int insertStaffSendFromVO(StaffSendVO staffSendVO);
  
  
  // INSERT 실행 블록 종료  ---------------------------------------------------------------- //
  
  
  //SELECT 실행 블록 시작 ---------------------------------------------------------------------//
  
  
  /**
    * @Date : 2025. 6. 13.
    * @Method : selectContactDetailsVOFromContactDetailsID
    * @param : contact_details_id(contact_details PK)
    * @use :  contact_details_id(contact_details 테이블 PK) 를 통해 select 후 저장 된 VO를 리턴
    * @return : return ContactDetailsVO;
   */
  public ContactDetailsVO selectContactDetailsVOFromContactDetailsID(int contact_details_id);
  
  
  /**
    * @Date : 2025. 6. 13.
    * @Method : selectStaffSendVOFromStaffSendID
    * @param : staff_send_id(staff_send PK)
    * @use :  staff_send_id(staff_send_id 테이블 PK) 를 통해 select 후 저장 된 VO를 리턴
    * @return : return ContactDetailsVO;
   */
  public StaffSendVO selectStaffSendVOFromStaffSendID(int staff_send_id);
  
  /**
   * @Date : 2025. 6. 13.
   * @Method : countContactDetailsIDFromContactDetailsID
   * @param : contact_details_id (contact_details 테이블 PK)
   * @use : contact_details_id 존재 여부 확인용 count 리턴 
   * @return : int (해당 ID 존재 시 1, 없으면 0)
   */
  public int countContactDetailsIDFromContactDetailsID(int contact_details_id);
  
  /**
   * @Date : 2025. 6. 13.
   * @Method : countStaffSendIDFromStaffSendID
   * @param : staff_send_id (staff_send 테이블 PK)
   * @use : staff_send_id 존재 여부 확인용 count 리턴
   * @return : int (해당 ID 존재 시 1, 없으면 0)
   */
  public int countStaffSendIDFromStaffSendID(int staff_send_id);



  //해당 관리자 계정에서 보냈던 모든 전송 ID(staff_send_id) 리스트를 가져옴
  public ArrayList<Integer> selectStaffSendIDListFromStaffUUID (int staff_uuid);
  
  //해당 메세지 전송 ID에서 전송 내용을 중복 없이 가져옴
  public ArrayList<Integer> selectContactDetailsIDListFromStaffSendID(int staff_send_id);
  
  //staff_send 페이징 및 검색에 사용 되는 함수
  public List<Map<String, Object>> staff_send_search_paging(Map<String, Object> map);
  public int count_staff_send_record(Map map); 
  
  //총 staffSendRecord 갯수
  public int countTotalStaffSendRecord();
  
  //당일 staffSendRecord 갯수
  public int countTodayStaffSendRecord();
  
  
  
  
  
  
  //SELECT 실행 블록 종료 ---------------------------------------------------------------------//
  
  
  
  
  
}
