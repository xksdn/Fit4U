package dev.mvc.tracking;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class MenuVO {
  
  int menu_id;
  
  String menu_name;
  
  String menu_path;
  
  int parent_menu_id;
  
  String menu_rdate;
  
}
