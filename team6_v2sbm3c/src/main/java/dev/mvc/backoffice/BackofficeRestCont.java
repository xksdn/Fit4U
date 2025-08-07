package dev.mvc.backoffice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import dev.mvc.contents.Contents;
import dev.mvc.contents.ContentsProcInter;
import dev.mvc.contents.ContentsVO;
import dev.mvc.contents.dto.ContentsDTO;
import dev.mvc.contentsgood.ContentsgoodProcInter;
import dev.mvc.exercise.ExerciseDetailProcInter;
import dev.mvc.exercise.ExerciseProcInter;
import dev.mvc.exercise.dto.ExerciseDTO;
import dev.mvc.food.FoodDetailProcInter;
import dev.mvc.food.FoodProcInter;
import dev.mvc.food.dto.FoodDTO;
import dev.mvc.reply.ReplyProcInter;
import dev.mvc.reply.dto.ReplyDTO;
import dev.mvc.tool.Tool;

@RestController
@RequestMapping("/api/backoffice")
public class BackofficeRestCont {
  @Autowired
  @Qualifier("dev.mvc.backoffice.BackofficeProc")
  private BackofficeProcInter backofficeProc;
  
  @Autowired
  @Qualifier("dev.mvc.contents.ContentsProc")
  private ContentsProcInter contentsProc;
  
  @Autowired
  @Qualifier("dev.mvc.reply.ReplyProc")
  private ReplyProcInter replyProc;
  
  @Autowired
  @Qualifier("dev.mvc.contentsgood.ContentsgoodProc")
  private ContentsgoodProcInter contentsgoodProc;
  
  @Autowired
  @Qualifier("exerciseProc")
  private ExerciseProcInter exerciseProc;
  
  @Autowired
  @Qualifier("exerciseDetailProc")
  private ExerciseDetailProcInter exercisedetailProc;
  
  @Autowired
  @Qualifier("foodProc")
  private FoodProcInter foodProc;
  
  @Autowired
  @Qualifier("foodDetailProc")
  private FoodDetailProcInter fooddetailProc;
  
  public BackofficeRestCont(){ 
    System.out.println("-> BackofficeRestCont Created.");
  }
  
    // -------------------------------
    // 📌 게시글 관련 API
    // -------------------------------
  
    @GetMapping("/contents_list")
    public ArrayList<ContentsDTO> contentsByMember(
        @RequestParam Map<String, Object> data) {
      return backofficeProc.contents_list(data);
    }
    
    @DeleteMapping("/contents/{id}")
    public ResponseEntity<Map<String, Object>> delete_content(@PathVariable("id") int contentsno) {
      Map<String, Object> result = new HashMap<>();
      int cnt = 0;
  
      try {
          // 1️⃣ 파일 정보 읽기
          ContentsVO contentsVO_read = contentsProc.read(contentsno);
          if (contentsVO_read == null) {
            result.put("success", false);
            result.put("message", "게시글을 찾을 수 없습니다.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
          }
  
          // 2️⃣ 파일 삭제
          String file1saved = contentsVO_read.getFile1saved();
          String thumb1 = contentsVO_read.getThumb1();
          String uploadDir = Contents.getUploadDir();
          Tool.deleteFile(uploadDir, file1saved);
          Tool.deleteFile(uploadDir, thumb1);
  
          // 3️⃣ 관련 데이터 삭제 (댓글, 좋아요)
          replyProc.delete_all(contentsno);
          contentsgoodProc.delete_all(contentsno);
  
          // 4️⃣ DB 게시글 삭제
          cnt = contentsProc.delete(contentsno);
  
          result.put("success", cnt == 1);
          result.put("deletedId", contentsno);
  
          return ResponseEntity.ok(result);
  
      } catch (Exception e) {
          e.printStackTrace();
          result.put("success", false);
          result.put("message", "서버 오류 발생");
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
      }
  }


    // -------------------------------
    // 📌 댓글 관련 API
    // -------------------------------
  
    @GetMapping("/reply_list")
    public ArrayList<ReplyDTO> reply_list(
        @RequestParam Map<String, Object> data) {
      return backofficeProc.reply_list(data);
    }


    /**
     * 댓글 삭제 (React용)
     * DELETE http://localhost:9091/api/reply/{replyno}
     */
    @DeleteMapping("/reply/{id}")
    public ResponseEntity<Map<String, Object>> delete_reply(@PathVariable("id") int replyno) {

      Map<String, Object> result = new HashMap<>();
      Integer contentsno = backofficeProc.getContentsNoByReplyNo(replyno);

      // 2️⃣ 댓글 삭제 & 게시글 댓글 수 감소
      int cnt = replyProc.delete(replyno);
      if (cnt == 1) {
        contentsProc.decreaseReplycnt(contentsno);
      }
      
      // 3️⃣ JSON 응답
      result.put("success", cnt == 1);
      result.put("deletedId", replyno);
      result.put("contentsno", contentsno);
      
      System.out.printf("삭제 요청 ID: %d, DB 삭제 결과: %d%n", replyno, cnt);

      return ResponseEntity.ok(result);
    }

  // -------------------------------
  // 📌 운동 루틴 관련 API
  // -------------------------------

  @GetMapping("/exercise_list")
  public ArrayList<ExerciseDTO> exercise_list(
      @RequestParam Map<String, Object> data) {
    return backofficeProc.exercise_list(data);
  }
  
  @DeleteMapping("/exercise/{id}")
  public ResponseEntity<Map<String, Object>> deleteRoutine(
          @PathVariable("id") int routine_id) {

      Map<String, Object> result = new HashMap<>();

      // 2️⃣ 상세 운동 삭제
      exercisedetailProc.delete(routine_id);

      // 3️⃣ 루틴 삭제
      int deleted = exerciseProc.delete(routine_id);

      result.put("success", deleted > 0);
      result.put("deletedId", routine_id);

      return ResponseEntity.ok(result);
  }

  // -------------------------------
  // 📌 식단 루틴 관련 API
  // -------------------------------

  @GetMapping("/food_list")
  public ArrayList<FoodDTO> food_list(
      @RequestParam Map<String, Object> data) {
    System.out.println(backofficeProc.food_list(data));
    return backofficeProc.food_list(data);
  }
//
  @DeleteMapping("/food/{id}")
  public ResponseEntity<Map<String, Object>> deleteFood(
          @PathVariable("id") int food_id) {

      Map<String, Object> result = new HashMap<>();
      
      // 2️⃣ 상세 식단 삭제
      fooddetailProc.delete(food_id);

      // 3️⃣ 식단 루틴 삭제
      int deleted = foodProc.delete(food_id);

      result.put("success", deleted > 0);
      result.put("deletedId", food_id);

      return ResponseEntity.ok(result);
  }
  
}