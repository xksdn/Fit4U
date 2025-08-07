package dev.mvc.reply.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter @ToString
public class ReplyDTO {
  /** 댓글 번호 */
  private int replyno;
  
  /** 회원 번호 */
  private int member_uuid;
  
  /** 내용 */
  private String title;
  
  /** 내용 */
  private String content;
  
  /** 등록일 */
  private String rdate;
  
  /** 내용 */
  private String author;
  
  /** 관련 글 번호 */
  private int contentsno;
  
  private int id;

}