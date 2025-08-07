package dev.mvc.log;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Data
public class LoginLogVO {
  
  private int login_log_id;
  
  private int member_connect_id;
  
  private String login_log_date = "";
  
  private String logout_log_date = "";
  
  //회원 아이디, JOIN 전용 변수
  private String member_id;
  
  //아이피 주소, JOIN 전용 변수
  private String ip_address; 

}
