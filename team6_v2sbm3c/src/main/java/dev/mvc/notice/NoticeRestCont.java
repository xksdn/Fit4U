package dev.mvc.notice;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.mvc.staff.StaffProcInter;

@RestController
@RequestMapping("/api/notice")
public class NoticeRestCont {
  @Autowired
  @Qualifier("dev.mvc.staff.StaffProc")
  private StaffProcInter staffProc;
  
  @Autowired
  @Qualifier("dev.mvc.notice.NoticeProc")
  private NoticeProcInter noticeProc;
  
  public NoticeRestCont(){ 
    System.out.println("NoticeRestCont 생성됨");
  }
  
  @GetMapping("/list_all")
  public ResponseEntity<ArrayList<NoticeVO>> list_all(){
    System.out.println("React에서 공지사항 목록 조회 GET 요청");
    ArrayList<NoticeVO> notices = noticeProc.list();
    
    return ResponseEntity.ok(notices);
  }
  
  @PostMapping("/create")
  public ResponseEntity<NoticeVO> create(@RequestBody NoticeVO noticeVO){
    int res = this.noticeProc.create(noticeVO);
    
    if(res>0) {   //등록 성공시
      return ResponseEntity.status(201).body(noticeVO);
    }
    else {        //등록 실패시
      return ResponseEntity.badRequest().build();
    }
  }
  
  @GetMapping("/read/{notice_uuid}")
  public ResponseEntity<NoticeVO> read(@PathVariable("notice_uuid") int notice_uuid){
    System.out.println("React에서 공지사항 read GET 요청");
    
    NoticeVO noticeVO=this.noticeProc.read(notice_uuid);
    
    return ResponseEntity.ok(noticeVO);
  }
  
  @PutMapping("/update/{notice_uuid}")
  public ResponseEntity<?> update(@PathVariable("notice_uuid") int notice_uuid, @RequestBody NoticeVO noticeVO){
    System.out.println("React에서 공지사항 수정 PUT 요청 (notice_uuid: " + notice_uuid + ")");
    
    noticeVO.setNotice_uuid(notice_uuid);
    
    int cnt=this.noticeProc.update(noticeVO);
    
    if (cnt == 1) { // 수정 성공
      // 수정된 noticeVO 객체를 다시 반환하거나, 성공 메시지만 보낼 수 있음
      // 여기서는 단순 성공 응답과 함께 수정된 ID를 반환
      return ResponseEntity.ok().body(java.util.Map.of("notice_uuid", notice_uuid, "message", "Notice updated successfully"));
    } else { // 수정 실패
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Failed to update notice"));
    }
  }
  
  @DeleteMapping("delete/{notice_uuid}")
  public ResponseEntity<?> delete(@PathVariable("notice_uuid") int notice_uuid){
    System.out.println("React에서 공지사항 삭제 DELETE 요청 (notice_uuid: " + notice_uuid + ")");
    
    int cnt=this.noticeProc.delete(notice_uuid);
    
    if(cnt == 1) {    //삭제 성공
      return ResponseEntity.ok().body(java.util.Map.of("notice_uuid", notice_uuid, "message", "Notice deleted successfully"));
    }
    else { // 삭제 실패 (해당 UUID의 공지사항이 없거나 DB 오류)
      // 삭제할 공지사항이 없었을 경우 404 Not Found, 그 외 오류는 400 Bad Request
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(java.util.Map.of("message", "Failed to delete notice: Notice not found or an error occurred."));
    }
  }
  
}
