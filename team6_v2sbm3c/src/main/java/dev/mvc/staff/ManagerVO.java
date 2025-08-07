package dev.mvc.staff;

import lombok.Data;

@Data
public class ManagerVO {
  private int manager_id;
  private int staff_uuid;
  private String manager_name;
  private String manager_phone;
  private String manager_email;
  private String manager_status;
  private String manager_rdate;
  private String manager_releaseDate;

}
