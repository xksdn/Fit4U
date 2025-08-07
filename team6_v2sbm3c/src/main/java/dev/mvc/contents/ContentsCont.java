package dev.mvc.contents;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.mvc.contentsgood.ContentsgoodProcInter;
import dev.mvc.contentsgood.ContentsgoodVO;
import dev.mvc.member.MemberVO;
import dev.mvc.reply.ReplyProcInter;
import dev.mvc.tool.ImageConverter;
import dev.mvc.tool.LLMKey;
import dev.mvc.tool.Tool;
import dev.mvc.tool.Upload;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@RequestMapping(value = "/contents")
@Controller
public class ContentsCont {
  
  private RestTemplate restTemplate;

  private final String openai_ip = "http://121.78.128.122:8000";

  public ContentsCont(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
    System.out.println("-> this.restTemplate hashCode: " + this.restTemplate.hashCode());
    System.out.println("-> ContentsCont created.");
  }
  
  
  @Autowired
  @Qualifier("dev.mvc.contents.ContentsProc")
  private ContentsProcInter contentsProc;
  
  @Autowired
  @Qualifier("dev.mvc.contentsgood.ContentsgoodProc")
  private ContentsgoodProcInter contentsgoodProc;
  
  @Autowired
  @Qualifier("dev.mvc.reply.ReplyProc")
  private ReplyProcInter replyProc;
  
  @GetMapping(value = "/post2get")
  public String post2get(Model model, 
      @ModelAttribute("url") String url) {
    
    return url; // forward, /templates/...
  }

  /**
   * GET 방식으로 작성 폼 이동
   */
  @GetMapping(value = "/create")
  public String create(Model model, 
      HttpSession session,
      RedirectAttributes ra,
      HttpServletRequest request,
      @ModelAttribute("contentsVO") ContentsVO contentsVO) {
    Integer member_uuid = (Integer) session.getAttribute("member_uuid");
    Integer staff_uuid = (Integer) session.getAttribute("staff_uuid");
    
    System.out.println("staff_uuid : " + staff_uuid);
    System.out.println("member_uuid : " + member_uuid);
    
    if (member_uuid == null && staff_uuid == null) {
      String url = request.getRequestURI();
      ra.addFlashAttribute("code", "no_permission");
      return "redirect:/member/login_msg?url="+url;
    }
    return "contents/create_copy"; // 템플릿 경로
  }

  /**
   * POST 방식으로 게시글 + 파일 업로드 처리
   */
  @PostMapping(value = "/create")
  public String create(HttpServletRequest request, 
                       HttpSession session, 
                       Model model, 
                       @ModelAttribute("contentsVO") ContentsVO contentsVO,
                       RedirectAttributes ra) {
    System.out.println("==> 1. 시작"); 

    Integer uuid = null;

    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
    
    System.out.println("==> 2. UUID 설정 완료");
    // 파일 처리
    String file1 = "";
    String file1saved = "";
    String thumb1 = "";

    String upDir = Contents.getUploadDir();
    MultipartFile mf = contentsVO.getFile1MF();
    file1 = mf.getOriginalFilename();
    
    System.out.println("==> 3. 파일 정보: " + (mf != null ? mf.getOriginalFilename() : "파일 없음"));
    File uploadedFile = new File(upDir + file1saved);  // 저장된 파일
    File convertedFile = new File(upDir + "converted_" + file1saved);  // 변환 파일

    boolean converted = ImageConverter.convertToStandardJpeg(uploadedFile, convertedFile);
    if (converted) {
        uploadedFile.delete();  // 원본 삭제
        convertedFile.renameTo(uploadedFile);  // 변환본을 원래 이름으로
        System.out.println("✅ 이미지 변환 성공");
    } else {
        System.out.println("❌ 이미지 변환 실패");
    }
    
    long size1 = mf.getSize();
    System.out.println("==> 4. 파일 크기: " + size1);
    if (size1 > 0 && Tool.checkUploadFile(file1)) {
      file1saved = Upload.saveFileSpring(mf, upDir);
      System.out.println("==> 저장된 파일 경로: " + upDir + file1saved);

      if (Tool.isImage(file1saved)) {
        thumb1 = Tool.preview(upDir, file1saved, 200, 150);
      }

      contentsVO.setFile1(file1);
      contentsVO.setFile1saved(file1saved);
      contentsVO.setThumb1(thumb1);
      contentsVO.setSize1(size1);
    }

    System.out.println("==> 5. 파일 저장 전");
    contentsVO.setMember_uuid(uuid); // FK 설정
    int cnt = contentsProc.create(contentsVO);

    System.out.println("==> 6. DB 저장 결과: " + cnt);

    if (cnt == 1) {
      System.out.println("성공");
      return "redirect:/contents/list_by_contentno";
    } else {
      System.out.println("실패");
      ra.addFlashAttribute("code", Tool.CONTENTS_CREATE_FAIL);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
  }

  
  @GetMapping(value = "/read", produces = "application/json; charset=UTF-8")
  public String read(HttpSession session, Model model, 
      @RequestParam(name="contentsno", defaultValue = "0") int contentsno, 
      @RequestParam(name="word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {
    
    contentsProc.increaseCnt(contentsno);
    // 2. 게시글 데이터 조회
    ContentsVO contentsVO = this.contentsProc.read(contentsno);

    // 3. 특수 문자 필터링 (선택적 기능)
//    String title = Tool.convertChar(contentsVO.getTitle());
//    String content = Tool.convertChar(contentsVO.getContent());
//    contentsVO.setTitle(title);
//    contentsVO.setContent(content);

    // 4. 파일 사이즈 단위 변환
    long size1 = contentsVO.getSize1();
    String size1_label = Tool.unit(size1);
    contentsVO.setSize1_label(size1_label);

    // 5. 게시글 정보 모델에 전달
    model.addAttribute("contentsVO", contentsVO);

    // 7. 댓글 목록 추가 (필요시 사용)
//    ArrayList<ReplyVO> reply_list = this.replyProc.list_contents(contentsno);
//    model.addAttribute("reply_list", reply_list);

    // 8. 현재 검색어와 페이지 정보 유지
    model.addAttribute("word", word);
    model.addAttribute("now_page", now_page);

    // 9. 추천수 관련 로직 (회원 로그인한 경우만 처리)
    HashMap<String, Object> map = new HashMap<>();
    map.put("contentsno", contentsno);
   
    Integer uuid = null;
    Integer staff_check = 0;

    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        staff_check = 1;
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
    
    int hartCnt = 0;
    
    if (uuid != null) {
        map.put("member_uuid", uuid);
        hartCnt = this.contentsgoodProc.hartCnt(map);
    }
    
    model.addAttribute("hartCnt", hartCnt);
    model.addAttribute("member_uuid", uuid);
    model.addAttribute("staff_check", staff_check);
    return "contents/read_copy";
  }
  
  /**
   * 맵 등록/수정/삭제 폼
   * http://localhost:9093/contents/map?contentsno=1
   */
  @GetMapping(value = "/map")
  public String map(Model model, 
      HttpSession session,
      RedirectAttributes ra,
      @RequestParam(name="contentsno", defaultValue="0") int contentsno) {
       
    Integer uuid = null;
    Integer check_n = null;

    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        check_n = 1;
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }
    
    ContentsVO contentsVO = this.contentsProc.read(contentsno); // 기존 contents 정보
    
    if (uuid != contentsVO.getMember_uuid() && check_n != 1) {
      System.out.println("사용자가 일치하지 않습니다.");
      ra.addFlashAttribute("code", Tool.AUTHOR_MISMATCH);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
    
    model.addAttribute("contentsVO", contentsVO); // 등록된 맵 값 포함
    
    return "contents/map_copy"; // /templates/contents/map.html
  }

  /**
   * MAP 등록/수정/삭제 처리
   * http://localhost:9093/contents/map
   */
  @PostMapping(value = "/map")
  public String map_update(Model model, 
      RedirectAttributes ra,
      @RequestParam(name="contentsno", defaultValue="0") int contentsno,
      @RequestParam(name="map", defaultValue = "") String map) {
    
    HashMap<String, Object> hashMap = new HashMap<>();
    hashMap.put("contentsno", contentsno);
    hashMap.put("map", map);

    int cnt = this.contentsProc.map(hashMap); // DB update 처리
    
    if (cnt == 1) {
      System.out.println("성공");
      return "redirect:/contents/read?contentsno=" + contentsno; 
    } else {
      System.out.println("실패");
      ra.addFlashAttribute("code", Tool.UPDATE_FAIL);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
  }
  
  @GetMapping(value = "/youtube")
  public String youtube(Model model,
      HttpSession session,
      RedirectAttributes ra,
      @RequestParam(name = "contentsno", defaultValue = "0") int contentsno,
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {
    
    Integer uuid = null;
    Integer check_n = null;

    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        check_n = 1;
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }

    ContentsVO contentsVO = this.contentsProc.read(contentsno); // 해당 게시물
    
    if (uuid != contentsVO.getMember_uuid() && check_n != 1) {
      System.out.println("사용자가 일치하지 않습니다.");
      ra.addFlashAttribute("code", Tool.AUTHOR_MISMATCH);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
    
    model.addAttribute("contentsVO", contentsVO);
    model.addAttribute("word", word);
    model.addAttribute("now_page", now_page);

    return "contents/youtube_copy"; // /templates/contents/youtube.html
  }

  @PostMapping(value = "/youtube")
  public String youtube_update(Model model,
      RedirectAttributes ra,
      @RequestParam(name = "contentsno", defaultValue = "0") int contentsno,
      @RequestParam(name = "youtube", defaultValue = "") String youtube,
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {

    // 유튜브 iframe 크기 조절 (삭제 제외)
    if (youtube.trim().length() > 0) {
      youtube = Tool.youtubeResize(youtube, 640); // width=640 기준
    }

    HashMap<String, Object> map = new HashMap<>();
    map.put("contentsno", contentsno);
    map.put("youtube", youtube);

    int cnt = this.contentsProc.youtube(map); // DB 업데이트

    ra.addAttribute("contentsno", contentsno);
    ra.addAttribute("word", word);
    ra.addAttribute("now_page", now_page);
    
    if (cnt == 1) {
      System.out.println("성공");
      return "redirect:/contents/read";
    } else {
      System.out.println("실패");
      ra.addFlashAttribute("code", Tool.UPDATE_FAIL);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
  }

  @GetMapping(value = "/update_text")
  public String update_text(HttpSession session, Model model, RedirectAttributes ra,
      @RequestParam(name = "contentsno", defaultValue = "0") int contentsno,
      @RequestParam(name = "search_word", defaultValue = "") String search_word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {
    
      Integer uuid = null;
      Integer check_n = null;

      if (session.getAttribute("member_uuid") != null) {
          uuid = (Integer) session.getAttribute("member_uuid");
          System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
      } else if (session.getAttribute("staff_uuid") != null) {
          uuid = (Integer) session.getAttribute("staff_uuid");
          check_n = 1;
          System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
      }

      ContentsVO contentsVO = this.contentsProc.read(contentsno);
      
      if (uuid != contentsVO.getMember_uuid() && check_n != 1) {
        System.out.println("사용자가 일치하지 않습니다.");
        ra.addFlashAttribute("code", Tool.AUTHOR_MISMATCH);
        ra.addFlashAttribute("cnt", 0);
        ra.addFlashAttribute("url", "/contents/msg");
        return "redirect:/contents/post2get";
      }

      model.addAttribute("contentsVO", contentsVO);
      model.addAttribute("word", search_word);
      model.addAttribute("now_page", now_page);

      return "contents/update_text_copy"; // 수정 폼
//    } else {
//      // 로그인 후 자동 이동
//      return "redirect:/user/login_cookie_need?url=/contents/update_text?contentsno=" + contentsno;
//    }
  }

  @PostMapping(value = "/update_text")
  public String update_text(HttpSession session, Model model,
      ContentsVO contentsVO,
      RedirectAttributes ra,
      @RequestParam(name = "search_word", defaultValue = "") String search_word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {

      ra.addAttribute("word", search_word);
      ra.addAttribute("now_page", now_page);
  
      int cnt = this.contentsProc.update_text(contentsVO); // 내용 수정

      ra.addAttribute("contentsno", contentsVO.getContentsno());
      
      if (cnt == 1) {
        System.out.println("성공");
        return "redirect:/contents/read";
      } else {
        System.out.println("실패");
        ra.addFlashAttribute("code", Tool.UPDATE_FAIL);
        ra.addFlashAttribute("cnt", 0);
        ra.addFlashAttribute("url", "/contents/msg");
        return "redirect:/contents/post2get";
      }
  }

//    } else {
//      return "redirect:/user/login_cookie_need?url=/contents/update_text?contentsno=" + contentsVO.getContentsno();

  @GetMapping(value = "/update_file")
  public String update_file(HttpSession session, Model model,
      RedirectAttributes ra,
      @RequestParam(name = "contentsno", defaultValue = "0") int contentsno,
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {

      Integer uuid = null;
      Integer check_n = null;

      if (session.getAttribute("member_uuid") != null) {
          uuid = (Integer) session.getAttribute("member_uuid");
          System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
      } else if (session.getAttribute("staff_uuid") != null) {
          uuid = (Integer) session.getAttribute("staff_uuid");
          check_n = 1;
          System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
      }

      ContentsVO contentsVO = this.contentsProc.read(contentsno);
      
      if (uuid != contentsVO.getMember_uuid() && check_n != 1) {
        System.out.println("사용자가 일치하지 않습니다.");
        ra.addFlashAttribute("code", Tool.AUTHOR_MISMATCH);
        ra.addFlashAttribute("cnt", 0);
        ra.addFlashAttribute("url", "/contents/msg");
        return "redirect:/contents/post2get";
      }
 
      model.addAttribute("contentsVO", contentsVO);
      model.addAttribute("word", word);
      model.addAttribute("now_page", now_page);

      return "contents/update_file_copy"; // 템플릿 경로
//    } else {
//      // 로그인 유도
//      return "redirect:/member/login_cookie_need?url=/contents/update_file?contentsno=" + contentsno;
//    }
  }

  @PostMapping(value = "/update_file")
  public String update_file(HttpSession session, Model model, RedirectAttributes ra,
      ContentsVO contentsVO,
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {

      // 기존 파일 정보 읽기
      ContentsVO contentsVO_old = contentsProc.read(contentsVO.getContentsno());

      // 삭제할 파일 정보
      String file1saved = contentsVO_old.getFile1saved();
      String thumb1 = contentsVO_old.getThumb1();
      long size1 = 0;

      String upDir = Contents.getUploadDir();

      Tool.deleteFile(upDir, file1saved);
      Tool.deleteFile(upDir, thumb1);

      // 새 파일 업로드
      String file1 = "";
      MultipartFile mf = contentsVO.getFile1MF();

      file1 = mf.getOriginalFilename();
      size1 = mf.getSize();

      if (size1 > 0) {
        file1saved = Upload.saveFileSpring(mf, upDir);

        if (Tool.isImage(file1saved)) {
          thumb1 = Tool.preview(upDir, file1saved, 250, 200);
        }
      } else {
        file1 = "";
        file1saved = "";
        thumb1 = "";
        size1 = 0;
      }

      contentsVO.setFile1(file1);
      contentsVO.setFile1saved(file1saved);
      contentsVO.setThumb1(thumb1);
      contentsVO.setSize1(size1);

      int cnt = this.contentsProc.update_file(contentsVO);

      ra.addAttribute("contentsno", contentsVO.getContentsno());
      ra.addAttribute("word", word);
      ra.addAttribute("now_page", now_page);
      
      if (cnt == 1) {
        System.out.println("성공");
        return "redirect:/contents/read";
      } else {
        System.out.println("실패");
        ra.addFlashAttribute("code", Tool.UPDATE_FAIL);
        ra.addFlashAttribute("cnt", 0);
        ra.addFlashAttribute("url", "/contents/msg");
        return "redirect:/contents/post2get";
      }
  }

  @GetMapping(value = "/list_by_contentno")
  public String list_by_contentno_search_paging(HttpSession session, Model model, 
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {
    
    word = Tool.checkNull(word).trim();

    HashMap<String, Object> map = new HashMap<>();
    map.put("word", word);
    map.put("now_page", now_page);
    model.addAttribute("isGrid", false);
    
    ArrayList<ContentsVO> list = this.contentsProc.list_by_contentno_search_paging(map);
    model.addAttribute("list", list);
    model.addAttribute("word", word);

    int search_count = this.contentsProc.list_by_contentno_search_count(map);
    String paging = this.contentsProc.pagingBox(now_page, word, "/contents/list_by_contentno", search_count,
        Contents.RECORD_PER_PAGE, Contents.PAGE_PER_BLOCK);
    model.addAttribute("paging", paging);
    model.addAttribute("now_page", now_page);
    model.addAttribute("search_count", search_count);

    // 일련 변호 생성: 레코드 갯수 - ((현재 페이지수 -1) * 페이지당 레코드 수)
    int no = search_count - ((now_page - 1) * Contents.RECORD_PER_PAGE);
    model.addAttribute("no", no);

    return "contents/list_by_contentno_search_paging_copy"; // /templates/contents/list_by_contentno_search_paging.html
  }
  
  @GetMapping(value = "/list_by_contentno_grid")
  public String list_by_contentno_search_paging_grid(HttpSession session, Model model,
      @RequestParam(name = "word", defaultValue = "") String word,
      @RequestParam(name = "now_page", defaultValue = "1") int now_page) {

    word = Tool.checkNull(word).trim();

    HashMap<String, Object> map = new HashMap<>();
    map.put("word", word);
    map.put("now_page", now_page);
    model.addAttribute("isGrid", true);
    
    ArrayList<ContentsVO> list = this.contentsProc.list_by_contentno_search_paging(map);
    model.addAttribute("list", list);

    // System.out.println("-> size: " + list.size());
    model.addAttribute("word", word);

    int search_count = this.contentsProc.list_by_contentno_search_count(map);
    String paging = this.contentsProc.pagingBox(now_page, word, "/contents/list_by_contentno_grid", search_count,
        Contents.RECORD_PER_PAGE, Contents.PAGE_PER_BLOCK);
    model.addAttribute("paging", paging);
    model.addAttribute("now_page", now_page);

    model.addAttribute("search_count", search_count);

    // 일련 변호 생성: 레코드 갯수 - ((현재 페이지수 -1) * 페이지당 레코드 수)
    int no = search_count - ((now_page - 1) * Contents.RECORD_PER_PAGE);
    model.addAttribute("no", no);

    // /templates/contents/list_by_contentno_search_paging_grid.html
    return "contents/list_by_contentno_search_paging_grid_copy";
  }
  
  @GetMapping(value = "/delete")
  public String delete(HttpSession session, 
      Model model, 
      RedirectAttributes ra,
      @RequestParam(name="contentsno", defaultValue = "0") int contentsno, 
      @RequestParam(name="word", defaultValue = "") String word,
      @RequestParam(name="now_page", defaultValue = "1") int now_page   
      ) {
    
      Integer uuid = null;
      Integer check_n = 0;
      
      if (session.getAttribute("member_uuid") != null) {
          uuid = (Integer) session.getAttribute("member_uuid");
          System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
      } else if (session.getAttribute("staff_uuid") != null) {
          uuid = (Integer) session.getAttribute("staff_uuid");
          check_n = 1;
          System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
      }
      
      ContentsVO contentsVO = this.contentsProc.read(contentsno);

      if (uuid != contentsVO.getMember_uuid() && check_n != 1) {
        System.out.println("사용자가 일치하지 않습니다.");
        ra.addFlashAttribute("code", Tool.AUTHOR_MISMATCH);
        ra.addFlashAttribute("cnt", 0);
        ra.addFlashAttribute("url", "/contents/msg");
        return "redirect:/contents/post2get";
      }
      
      model.addAttribute("contentsVO", contentsVO);      
      model.addAttribute("word", word);
      model.addAttribute("now_page", now_page);
      
      return "contents/delete_copy"; // forward
    }

  
  /**
   * 삭제 처리 http://localhost:9091/contents/delete
   * 
   * @return
   */
  @PostMapping(value = "/delete")
  public String delete(
      RedirectAttributes ra,
      Model model,
      @RequestParam(name="contentsno", defaultValue = "0") int contentsno, 
      @RequestParam(name="word", defaultValue = "") String word,
      @RequestParam(name="now_page", defaultValue = "1") int now_page   
      ) {
    
    // -------------------------------------------------------------------
    // 파일 삭제 시작
    // -------------------------------------------------------------------
    // 삭제할 파일 정보를 읽어옴.
    ContentsVO contentsVO_read = contentsProc.read(contentsno);
        
    String file1saved = contentsVO_read.getFile1saved();
    String thumb1 = contentsVO_read.getThumb1();
    
    String uploadDir = Contents.getUploadDir();
    Tool.deleteFile(uploadDir, file1saved);  // 실제 저장된 파일삭제
    Tool.deleteFile(uploadDir, thumb1);     // preview 이미지 삭제
    // -------------------------------------------------------------------
    // 파일 삭제 종료
    // -------------------------------------------------------------------
        
    replyProc.delete_all(contentsno);
    contentsgoodProc.delete_all(contentsno);
    int cnt = this.contentsProc.delete(contentsno); // DBMS 삭제
        
    // -------------------------------------------------------------------------------------
    // 마지막 페이지의 마지막 레코드 삭제시의 페이지 번호 -1 처리
    // -------------------------------------------------------------------------------------    
    // 마지막 페이지의 마지막 10번째 레코드를 삭제후
    // 하나의 페이지가 3개의 레코드로 구성되는 경우 현재 9개의 레코드가 남아 있으면
    // 페이지수를 4 -> 3으로 감소 시켜야함, 마지막 페이지의 마지막 레코드 삭제시 나머지는 0 발생
    
    HashMap<String, Object> map = new HashMap<String, Object>();
    map.put("word", word);
    
    if (this.contentsProc.list_by_contentno_search_count(map) % Contents.RECORD_PER_PAGE == 0) {
      now_page = now_page - 1; // 삭제시 DBMS는 바로 적용되나 크롬은 새로고침등의 필요로 단계가 작동 해야함.
      if (now_page < 1) {
        now_page = 1; // 시작 페이지
      }
    }
    // -------------------------------------------------------------------------------------
    
    ra.addAttribute("word", word);
    ra.addAttribute("now_page", now_page);
    
    if (cnt == 1) {
      System.out.println("성공");
      return "redirect:/contents/list_by_contentno";    
    } else {
      System.out.println("실패");
      ra.addFlashAttribute("code", Tool.UPDATE_FAIL);
      ra.addFlashAttribute("cnt", 0);
      ra.addFlashAttribute("url", "/contents/msg");
      return "redirect:/contents/post2get";
    }
  } 
  
  /**
   * 감정 분석 처리
   * @return
   */
  @PostMapping(value="/emotion")
  @ResponseBody
  public String emotion_proc(HttpSession session, @RequestBody String json_src) {
    System.out.println("-> json_src: " + json_src); // json_src: {"article":"요약할 문장..."}
    JSONObject src = new JSONObject(json_src); // String -> JSON
    // String current_passwd = (String)src.get("current_passwd"); // 값 가져오기
    // System.out.println("-> current_passwd: " + current_passwd);
    
//    if (this.memberProc.isAdmin(session)) {
      // FastAPI 서버 URL (포트는 환경에 맞게 조정)
      String url = openai_ip + "/emotion";
      
      // HTTP 헤더 설정 (JSON)
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      // 요청 바디에 담을 데이터
      Map<String, Object> body = new HashMap<>();
      body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
      body.put("content", src.get("content"));

      // HttpEntity로 헤더 + 바디 묶기
      HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

      // POST 요청 보내고, 결과를 String으로 받기
      String response = restTemplate.postForObject(url, requestEntity, String.class);
      System.out.println("-> response: " + response);
      if (response == null) {
        response = "0";
      }
      
      return response;    
//    } else {
//      return "redirect:/member/login_cookie_need?url=/openai/emotion"; // redirect
//    }   
  }
  

  /**
   * 커뮤니티 요약 처리
   * @return
   */
  @PostMapping(value="/summary", produces = "application/json; charset=UTF-8")
  @ResponseBody
  public String summary_proc(HttpSession session, @RequestBody String json_src) {
    System.out.println("-> json_src: " + json_src); // json_src: {"article":"요약할 문장..."}
    JSONObject src = new JSONObject(json_src); // String -> JSON
    // String current_passwd = (String)src.get("current_passwd"); // 값 가져오기
    // System.out.println("-> current_passwd: " + current_passwd);
    
//    if (this.memberProc.isAdmin(session)) {
      // FastAPI 서버 URL (포트는 환경에 맞게 조정)
      String url = openai_ip + "/summary";

      // HTTP 헤더 설정 (JSON)
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      // 요청 바디에 담을 데이터
      Map<String, Object> body = new HashMap<>();
      body.put("SpringBoot_FastAPI_KEY", new LLMKey().getSpringBoot_FastAPI_KEY());
      body.put("content", src.get("content"));

      // HttpEntity로 헤더 + 바디 묶기
      HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

      // POST 요청 보내고, 결과를 String으로 받기
      String response = restTemplate.postForObject(url, requestEntity, String.class);
      System.out.println("-> response: " + response);
      
      if (response == null) {
        response = "요약실패";
      }
      
      return response;    
  } 
  
  @PostMapping("/password_check")
  @ResponseBody
  public Map<String, Object> passwordCheck(
      @RequestBody Map<String, Object> payload) {
      int contentsno = Integer.parseInt(payload.get("contentsno").toString());
      String passwd = payload.get("passwd").toString();
      System.out.println("입력된 평문 passwd: " + passwd);

      Map<String, Object> result = new HashMap<>();
      HashMap<String, Object> map = new HashMap<>();
      map.put("contentsno", contentsno);
      map.put("passwd", passwd);
      
      System.out.println("map : " + map);
      
      if (contentsProc.password_check(map) == 1) {
          result.put("success", true);
      } else {
          result.put("success", false);
          result.put("massage", "비밀번호가 일치하지 않습니다.");
      }

      return result;
  }
  
  @PostMapping(value = "/good")
  @ResponseBody
  public String good(HttpSession session, Model model, @RequestBody String json_src){
    System.out.println("-> json_src: " + json_src); 
    
    Integer uuid = null;

    if (session.getAttribute("member_uuid") != null) {
        uuid = (Integer) session.getAttribute("member_uuid");
        System.out.println("member_uuid : " + (Integer) session.getAttribute("member_uuid"));
    } else if (session.getAttribute("staff_uuid") != null) {
        uuid = (Integer) session.getAttribute("staff_uuid");
        System.out.println("staff_uuid : " + (Integer) session.getAttribute("staff_uuid"));
    }

    if (uuid == null) {
      JSONObject result = new JSONObject();
      result.put("result", "not_logged_in");
      result.put("hartCnt", 0);
      result.put("recom", -1);
      return result.toString();
  }
    
    JSONObject src = new JSONObject(json_src); // String -> JSON
    int contentsno = (int)src.get("contentsno"); // 값 가져오기
    System.out.println("-> contentsno: " + contentsno);

      HashMap<String, Object> map = new HashMap<String, Object>();
      map.put("contentsno", contentsno);
      map.put("member_uuid", uuid);
      
      int good_cnt = this.contentsgoodProc.hartCnt(map);
      System.out.println("-> good_cnt: " + good_cnt);
      
      if (good_cnt == 1) { // 이미지 추천을 한 회원인지 검사, 이미 추천함.
        System.out.println("-> 추천 해제: " + contentsno + ' ' + uuid);
        
        // Contentsgood 테이블에서 추천한 기록을 찾음
        ContentsgoodVO contentsgoodVO = this.contentsgoodProc.readByContentsnoMember_uuid(map);
        
        this.contentsgoodProc.delete(contentsgoodVO.getContentsgoodno()); // 추천 기록 삭제
        this.contentsProc.decreaseRecom(contentsno); // 추천 카운트 감소
      } else {
        System.out.println("-> 추천: " + contentsno + ' ' + uuid);
        
        ContentsgoodVO contentsgoodVO_new = new ContentsgoodVO();
        contentsgoodVO_new.setContentsno(contentsno);
        contentsgoodVO_new.setMember_uuid(uuid);
        
        this.contentsgoodProc.create(contentsgoodVO_new);
        this.contentsProc.increaseRecom(contentsno); // 카운트 증가
      }
      
      // 추천 여부가 변경되어 다시 새로운 값을 읽어옴.
      int hartCnt = this.contentsgoodProc.hartCnt(map);
      int recom = this.contentsProc.read(contentsno).getRecom();
            
      JSONObject result = new JSONObject();
      result.put("hartCnt", hartCnt); // 추천 여부, 추천:1, 비추천: 0
      result.put("recom", recom);   // 추천인수
      
      System.out.println("-> result.toString(): " + result.toString());
      return result.toString();
      
    } 
}