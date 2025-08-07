package dev.mvc.member_contact;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("dev.mvc.member_contact.MemberContactProc")
public class MemberContactProc implements MemberContactProcInter {

  @Autowired
  private MemberContactDAOInter memberContactDAO;

  @Override
  public int insertContactDetailsFromMap(Map map) {
    ContactDetailsVO contactDetailsVO = new ContactDetailsVO();

    contactDetailsVO.setContact_details_title(getStringOrEmpty(map.get("title")));
    contactDetailsVO.setContact_details_text_content(getStringOrEmpty(map.get("content"))); 
    contactDetailsVO.setContact_details_file_name(getStringOrEmpty(map.get("filename")));
    contactDetailsVO.setContact_details_file_path(getStringOrEmpty(map.get("filepath")));
    contactDetailsVO.setContact_details_text_prompt(getStringOrEmpty(map.get("text_prompt")));
    contactDetailsVO.setContact_details_image_prompt(getStringOrEmpty(map.get("image_prompt")));
    contactDetailsVO.setContact_details_preview_url(getStringOrEmpty(map.get("contact_details_preview_url")));
    contactDetailsVO.setContact_details_tags(getStringOrEmpty(map.get("contact_details_tags")));

    int success_flag = this.memberContactDAO.insertContactDetailsFromVO(contactDetailsVO);

    if (success_flag == 1) {
      return contactDetailsVO.getContact_details_id();
    }

    return 0;
  }

  @Override
  public int insertStaffSendFromMap(Map map) {
      StaffSendVO staffSendVO = new StaffSendVO();

      staffSendVO.setMember_uuid(getIntOrZero(map.get("member_uuid")));
      staffSendVO.setStaff_uuid(getIntOrZero(map.get("staff_uuid")));
      staffSendVO.setContact_details_id(getIntOrZero(map.get("contact_details_id")));
      staffSendVO.setContact_type(getStringOrEmpty(map.get("contact_type")));

      // 이후 insert 로직 수행 (예시)
      int success_flag=  this.memberContactDAO.insertStaffSendFromVO(staffSendVO);
      
      if(success_flag == 1) {
        return staffSendVO.getStaff_send_id();
      }
      
      return 0;
  }
  
  @Override
  public int insertStaffSendFromParams(int member_uuid, int staff_uuid, int contact_details_id, String contact_type) {
      StaffSendVO staffSendVO = new StaffSendVO();

      staffSendVO.setMember_uuid(getIntOrZero(member_uuid));
      staffSendVO.setStaff_uuid(getIntOrZero(staff_uuid));
      staffSendVO.setContact_details_id(getIntOrZero(contact_details_id));
      staffSendVO.setContact_type(getStringOrEmpty(contact_type));

      // 이후 insert 로직 수행 (예시)
      int success_flag=  this.memberContactDAO.insertStaffSendFromVO(staffSendVO);
      
      if(success_flag == 1) {
        return staffSendVO.getStaff_send_id();
      }
      
      return 0;
  }

  @Override
  public ContactDetailsVO selectContactDetailsVOFromContactDetailsID (int contact_details_id) {
    
    System.out.println("selectContactDetailsVOFromContactDetailsID - contact_details_id : "  +  contact_details_id);
    
    System.out.println("IsContactDetailsIDExist(contact_details_id) : " + IsContactDetailsIDExist(contact_details_id));
    
    if(IsContactDetailsIDExist(contact_details_id)) {
      System.out.println("selectContactDetailsVOFromContactDetailsID if passed");
      return this.memberContactDAO.selectContactDetailsVOFromContactDetailsID(contact_details_id);
    } 
    
    return new ContactDetailsVO(); //비어 있는 contactDetailsVO 리턴
  }

  @Override
  public StaffSendVO selectStaffSendVOFromStaffSendID(int staff_send_id) {
    
    if(IsStaffSendIDExist(staff_send_id)) {
      return this.memberContactDAO.selectStaffSendVOFromStaffSendID(staff_send_id);
    }
    
    return new StaffSendVO();

  }
  
  private boolean IsContactDetailsIDExist(int contact_details_id) {
    int success_flag = this.memberContactDAO.countContactDetailsIDFromContactDetailsID(contact_details_id);
    
    System.out.println("IsContactDetailsIDExist - success_flag : " + success_flag);
    
    if(success_flag != 0) {
      return true;
    }
    
    return false;
  }
  
  private boolean IsStaffSendIDExist(int staff_send_id) {
    int success_flag = this.memberContactDAO.countStaffSendIDFromStaffSendID(staff_send_id);
    
    if(success_flag != 0) {
      return true;
    }
    
    return false;
  }

  private String getStringOrEmpty(Object obj) {
    return (obj == null) ? "" : obj.toString();
  }

  private int getIntOrZero(Object obj) {
    if (obj == null)
      return 0;
    try {
      return Integer.parseInt(obj.toString());
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  @Override
  public int countTotalStaffSendRecord() {
    /**
     * @Author : soldesk
     * @Date : 2025. 7. 29.
     * @Method : countTotalStaffSendRecord
     * @return : return 0;
     */
    return this.memberContactDAO.countTotalStaffSendRecord();
  }

  @Override
  public int countTodayStaffSendRecord() {
    /**
     * @Author : soldesk
     * @Date : 2025. 7. 29.
     * @Method : countTodayStaffSendRecord
     * @return : return 0;
     */
   return this.memberContactDAO.countTodayStaffSendRecord();
  }

}
