package dev.mvc.member_contact;

import lombok.Data;

@Data
public class StaffSendVO {
    private int staff_send_id;
    private int member_uuid;
    private int staff_uuid;
    private int contact_details_id;
    private String send_rdate;
    private String contact_type; // 예: email, sms, mms 등
    
    
    private String staff_id; //조인 전용 변수
    private String member_id; //조인 전용 뵨수
}