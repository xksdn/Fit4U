package dev.mvc.inquiry;

import dev.mvc.member.MemberProcInter;
import dev.mvc.staff.StaffProcInter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/inquiry")
public class InquiryRestCont {

  @Autowired
  @Qualifier("dev.mvc.member.MemberProc") // @Service("dev.mvc.member.MemberProc")
  private MemberProcInter memberProc;

  @Autowired
  @Qualifier("dev.mvc.staff.StaffProc")
  private StaffProcInter staffProc;

  @Autowired
  private InquiryProcInter inquiryProc;

  @Autowired
  private InquiryAnswerProcInter inquiryAnswerProc;



  @PostMapping("/inquiry_create")
  public ResponseEntity<?> inquiry_create_proc(@RequestBody InquiryVO inquiryVO) {

    int cnt = this.inquiryProc.create(inquiryVO);

    if (cnt == 1) {
      return ResponseEntity.ok().body(inquiryVO);
    } else {
      return ResponseEntity.status(401).build();
    }
  }


  @GetMapping("/myInquiry/{member_uuid}")
  public ResponseEntity<?> MyInquiry_list (@PathVariable("member_uuid") int member_uuid) {
//    System.out.println("-> 문의사항(회원) member_uuid: " + member_uuid);

    ArrayList<InquiryVO> list = this.inquiryProc.list(member_uuid);
//    System.out.println("-> 보여주는 문의사항 리스트 내용: " + list);

    return ResponseEntity.ok().body(list);
  }

  @GetMapping("/allInquiry")
  public ResponseEntity<?> AllInquiry_list () {


    ArrayList<InquiryVO> list = this.inquiryProc.listAll();
    System.out.println("-> 문의사항 전체 목록(관리자): " + list);

    return ResponseEntity.ok().body(list);
  }


  @PostMapping("/delete/{inquiry_id}")
  public ResponseEntity<?> inquiry_delete(@PathVariable int inquiry_id) {
    int answerDel = this.inquiryAnswerProc.delete(inquiry_id); // 없으면 0
    int inquiryDel = this.inquiryProc.delete(inquiry_id); // 문의는 반드시 있어야


    if (inquiryDel == 1) {
      return ResponseEntity.ok().body(answerDel + inquiryDel);
    } else {
      return ResponseEntity.status(401).build();
    }
  }

  @PutMapping("/update/{inquiry_id}")
  public ResponseEntity<?> updateInquiry(@PathVariable int inquiry_id, @RequestBody InquiryVO inquiryVO) {
    // inquiryVO에는 title, content, category 등이 담겨 있음
    inquiryVO.setInquiry_id(inquiry_id); // 혹시 모르니 명확하게 셋팅

    int cnt = inquiryProc.update(inquiryVO); // update 쿼리 실행

    if (cnt == 1) {
      // 수정된 객체를 그대로 반환
      return ResponseEntity.ok().body(inquiryVO);
    } else {
      return ResponseEntity.status(400).body("수정 실패");
    }
  }

  @GetMapping("/read/{inquiry_id}")
  public ResponseEntity<?> inquiry_read(@PathVariable("inquiry_id") int inquiry_id) {
    InquiryVO inquiry = this.inquiryProc.read(inquiry_id);

    if (inquiry != null) {
      return ResponseEntity.ok().body(inquiry);
    } else {
      // 없는 경우 404
      return ResponseEntity.status(404).body("해당 문의사항이 존재하지 않습니다.");
    }
  }


  @PostMapping("/answer_create")
  public ResponseEntity<?> answer_create_proc(@RequestBody InquiryAnswerVO inquiryAnswerVO) {
    // 1. 답변 등록
    int cnt = this.inquiryAnswerProc.upsert(inquiryAnswerVO);

    if (cnt == 1) {
      // 2. 문의 상태 변경 (예: '대기' → '완료')
      InquiryVO inquiryVO = new InquiryVO();
      inquiryVO.setInquiry_id(inquiryAnswerVO.getInquiry_id());
      inquiryVO.setStatus("완료");
      this.inquiryProc.update_status(inquiryVO);

      return ResponseEntity.ok().body(inquiryAnswerVO);
    } else {
      return ResponseEntity.status(400).body("답변 등록 실패");
    }
  }


  @GetMapping("/answer/{inquiry_id}")
  public ResponseEntity<?> answer_read(@PathVariable("inquiry_id") int inquiry_id) {
    InquiryAnswerVO answer = this.inquiryAnswerProc.readByInquiryId(inquiry_id);
    if (answer != null) {
      return ResponseEntity.ok().body(answer);
    } else {
      return ResponseEntity.ok().body(null);
    }
  }




}
