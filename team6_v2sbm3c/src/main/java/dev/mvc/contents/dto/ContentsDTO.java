package dev.mvc.contents.dto;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class ContentsDTO {
  
  private int id;
  
  private String title;
  
  private String author; // JOIN 결과로 가져올 멤버 이름
  
  private Date rdate;
  
  private String summary;
}
