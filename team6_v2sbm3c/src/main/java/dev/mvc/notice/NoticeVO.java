package dev.mvc.notice;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

@Setter @Getter @ToString
public class NoticeVO {
   /** 공지사항 번호 */
  private int notice_uuid=0;
  /** 관리자 번호 */
  private int staff_uuid=0;
  /** 공지사항 제목*/
  private String notice_title="";
  /** 공지사항 내용*/
  private String notice_content="";
  /** 등록 시간*/
  private String rdate="";
}
