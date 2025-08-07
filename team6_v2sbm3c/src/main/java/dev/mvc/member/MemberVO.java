package dev.mvc.member;

import lombok.ToString;
import lombok.Getter;
import lombok.Setter;

@Setter @Getter @ToString
public class MemberVO {

    /** 회원 번호 */
    private int member_uuid=0;
    /** 아이디 */
    private String member_id = "";
    /** 회원 닉네임 */
    private String nickname = "";
    /** 비밀번호 */
    private String member_pwd = "";
    /** 이메일 */
    private String email = "";
    /** 전화 번호 */
    private String phone_num = "";
    /** 가입일 */
    private String member_rdate = "";
    /** 광고 수신 동의 */
    private String ad_agree="";
    
    
    //조인 전용 컬럼
    private String MEMBER_CONNECT_STATUS = "";

    
}