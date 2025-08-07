package dev.mvc.member;

import lombok.Data;

@Data
public class MemberPwdHistoryVO {

  private int pwd_history_id; // 비밀번호 이력 ID (PK)
  private int member_uuid; // 회원 UUID (FK)
  private String member_pwd =  ""; // 암호화된 비밀번호
  private String pwd_history_rdate = ""; // 비밀번호 생성일
  private String pwd_expired_date = ""; // 비밀번호 만료일
  private String pwd_expired_reason = ""; // 만료 사유
  private String pwd_member_use = ""; // 현재 사용 여부 (Y/N)
  private String password_version = ""; // 해시 알고리즘 또는 정책 버전
  
  private String member_id; // 조인 전용 변수
  
  
  public MemberPwdHistoryVO(int member_uuid, String member_pwd, String pwd_member_use, String password_version) {
    this.member_uuid = member_uuid;
    this.member_pwd = member_pwd;
    this.pwd_member_use = pwd_member_use;
    this.password_version = password_version;
  }



}