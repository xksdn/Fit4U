package dev.mvc.ip;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter @Getter @ToString
public class MemberConnectVO {
  
  private int member_connect_id;
  
  private int member_uuid;
  
  private int ip_id;
  
  private String connection_date;
  
  private String certification;
  
  private String member_connect_status;
  
  
  // member 테이블과 Join 시 사용 될 변수
  private String member_id;
  
  //join_ip 테이블과 Join 시 사용 될 변수
  private String ip_address;

}
