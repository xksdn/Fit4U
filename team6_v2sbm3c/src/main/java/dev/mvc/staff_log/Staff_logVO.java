package dev.mvc.staff_log;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class Staff_logVO {
//  CREATE TABLE staff_log (
//      staff_log_uuid  NUMBER(7) NOT NULL,
//      staff_uuid  NUMBER(7) NOT NULL,
//      staff_login_date  DATE  NOT NULL,
//      staff_login_ip  VARCHAR(30) NOT NULL
//    );
  /** 관리자 로그 번호 */
  private int staff_log_uuid = 0;
  /** 관리자 UUID */
  private int staff_uuid = 0;
  /** 관리자 로그 날짜 */
  private String staff_login_date = "";
  /** 관리자 로그 ip */
  private String staff_login_ip = "";
  
}
