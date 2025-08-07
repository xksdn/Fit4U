package dev.mvc.staff;

import lombok.ToString;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @ToString
public class StaffVO {

//  CREATE TABLE staff (
//      staff_uuid  NUMBER(7) NOT NULL,
//      staff_id  VARCHAR(15) NOT NULL,
//      staff_pwd VARCHAR(20) NOT NULL,
//      staff_rdate DATE  NOT NULL
//    );
  /** 관리자 UUID */
  private int staff_uuid = 0;
  /** 아이디 */
  private String staff_id = "";
  /** 패스워드 */
  private String staff_pwd = "";
  /** 가입일 */
  private String staff_rdate = "";
  
  private String staff_level = "";
}
