package dev.mvc.staff;

import lombok.Data;

@Data
public class StaffDashBoardDTO {
    
    // IP 주소 관련 통계
    private int totalIpCount;        // 전체 IP 수
    private int blockedIpCount;      // 차단된 IP 수

    // IP 연결 관련 통계
    private int activeIpConnections;     // 활성 연결 수
    private int abnormalIpConnections;  // 비정상 연결 수

    // 회원 연결 관련 통계
    private int connectedMembers;       // 접속 회원 수
    private int deniedMembers;    // 서버 상태 퍼센트 (ex. "95%")

    // 로그인 로그 관련 통계
    private int allLoginCount;        // 전체 로그인 횟수
    private int todayLoginCount;    // 당일 로그인 횟수

    // 회원 연락 관리 관련 통계
    private int unansweredInquiries;    // 미처리 문의 수
    private String responseRate;        // 응답률 (ex. "98%")
    
    private int totalMemberCount; //총합 회원 수
    private int monthMemberCount; // 이달 회원 수
    
    private int todayStaffSendCount; //오늘 MMS/SMS/EMAIL 홍보문자 전달 수
    private int totalStaffSendCount;  // 총 MMS/SMS/EMAIL 홍보문자 전달 수

    // 시스템 상태 관련 정보
    private String serverStatus;        // 서버 상태 (ex. "정상")
    private String cpuUsageRate;        // CPU 사용률 (ex. "72%")
}