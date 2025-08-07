package dev.mvc.tracking;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class MemberTrackingLogVO {

  int tracking_id;
  
  int login_log_id;
  
  int menu_id;
  
  String accessed_at;
  
  String exited_at;
  
}
