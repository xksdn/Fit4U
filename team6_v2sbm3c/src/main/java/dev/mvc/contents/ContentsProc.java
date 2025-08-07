package dev.mvc.contents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.mvc.tool.Security;

@Mapper
@Service("dev.mvc.contents.ContentsProc") // 선택적으로 명시
public class ContentsProc implements ContentsProcInter {

    @Autowired
    private ContentsDAOInter contentsDAO;
    @Autowired
    Security security;
    
    @Override
    public String pagingBox( int now_page, String word, String list_file, int search_count, int record_per_page,
        int page_per_block) {
      String prefix = list_file.contains("?") ? "&" : "?";
      // 전체 페이지 수: (double)1/10 -> 0.1 -> 1 페이지, (double)12/10 -> 1.2 페이지 -> 2 페이지
      int total_page = (int) (Math.ceil((double) search_count / record_per_page));
      // 전체 그룹 수: (double)1/10 -> 0.1 -> 1 그룹, (double)12/10 -> 1.2 그룹-> 2 그룹
      int total_grp = (int) (Math.ceil((double) total_page / page_per_block));
      // 현재 그룹 번호: (double)13/10 -> 1.3 -> 2 그룹
      int now_grp = (int) (Math.ceil((double) now_page / page_per_block));

      // 1 group: 1, 2, 3 ... 9, 10
      // 2 group: 11, 12 ... 19, 20
      // 3 group: 21, 22 ... 29, 30
      int start_page = ((now_grp - 1) * page_per_block) + 1; // 특정 그룹의 시작 페이지
      int end_page = (now_grp * page_per_block); // 특정 그룹의 마지막 페이지

      StringBuffer str = new StringBuffer(); // String class 보다 문자열 추가등의 편집시 속도가 빠름

      str.append("<DIV id='paging'>");
//      str.append("현재 페이지: " + nowPage + " / " + totalPage + "  "); 

      // 이전 10개 페이지로 이동
      // now_grp: 1 (1 ~ 10 page)
      // now_grp: 2 (11 ~ 20 page)
      // now_grp: 3 (21 ~ 30 page)
      // 현재 2그룹일 경우: (2 - 1) * 10 = 1그룹의 마지막 페이지 10
      // 현재 3그룹일 경우: (3 - 1) * 10 = 2그룹의 마지막 페이지 20
      int _now_page = (now_grp - 1) * page_per_block;
      if (now_grp >= 2) {
        str.append("<span class='span_box_1'><A href='" + list_file + prefix + "word=" + word + "&now_page=" + _now_page
            + "'>이전</A></span>");
      }

      // 중앙의 페이지 목록
      for (int i = start_page; i <= end_page; i++) {
        if (i > total_page) break;

        if (now_page == i) {
          str.append("<span class='span_box_2'>" + i + "</span>");
        } else {
          str.append("<span class='span_box_1'><A href='" + list_file + prefix + "word=" + word + "&now_page=" + i
              + "'>" + i + "</A></span>");
        }
      }

      // 10개 다음 페이지로 이동
      // nowGrp: 1 (1 ~ 10 page), nowGrp: 2 (11 ~ 20 page), nowGrp: 3 (21 ~ 30 page)
      // 현재 페이지 5일경우 -> 현재 1그룹: (1 * 10) + 1 = 2그룹의 시작페이지 11
      // 현재 페이지 15일경우 -> 현재 2그룹: (2 * 10) + 1 = 3그룹의 시작페이지 21
      // 현재 페이지 25일경우 -> 현재 3그룹: (3 * 10) + 1 = 4그룹의 시작페이지 31
      _now_page = (now_grp * page_per_block) + 1;
      if (now_grp < total_grp) {
        str.append("<span class='span_box_1'><A href='" + list_file + prefix + "word=" + word + "&now_page=" + _now_page
            + "'>다음</A></span>");
      }
      str.append("</DIV>");

      return str.toString();
    }

    @Override // 추상 메소드를 구현했음.
    public int create(ContentsVO contentsVO) {
      // -------------------------------------------------------------------
      String passwd = contentsVO.getPasswd();
      String passwd_encoded = this.security.aesEncode(passwd);
      contentsVO.setPasswd(passwd_encoded);
      // -------------------------------------------------------------------
      
      int cnt = this.contentsDAO.create(contentsVO);
      return cnt;
    }

    @Override
    public List<ContentsVO> list_all() {
        return contentsDAO.list_all();
    }
    
    @Override
    public ContentsVO read(int contentsno) {
        return contentsDAO.read(contentsno);
    }
    
    @Override
    public int map(HashMap<String, Object> map) {
      int cnt = this.contentsDAO.map(map);
      return cnt;
    }

    @Override
    public int youtube(HashMap<String, Object> map) {
      int cnt = this.contentsDAO.youtube(map);
      return cnt;
    }
    
    @Override
    public int password_check(HashMap<String, Object> map) {
      System.out.println("map 1 : "+map);
      String passwd = (String)map.get("passwd");
      passwd = this.security.aesEncode(passwd);
      map.put("passwd", passwd);
      System.out.println("map 2 : "+map);
      int cnt = this.contentsDAO.password_check(map);
      System.out.println("cnt : "+cnt);
      return cnt;
    }

    @Override
    public int update_text(ContentsVO contentsVO) {
      int cnt = this.contentsDAO.update_text(contentsVO);
      return cnt;
    }
    
    @Override
    public int update_file(ContentsVO contentsVO) {
      int cnt = this.contentsDAO.update_file(contentsVO);
      return cnt;
    }
    
    @Override
    public ArrayList<ContentsVO> list_by_contentno_search(HashMap<String, Object> hashMap) {
      ArrayList<ContentsVO> list = this.contentsDAO.list_by_contentno_search(hashMap);
      return list;
    }

    @Override
    public int list_by_contentno_search_count(HashMap<String, Object> hashMap) {
      int cnt = this.contentsDAO.list_by_contentno_search_count(hashMap);
      return cnt;
    }

    @Override
    public ArrayList<ContentsVO> list_by_contentno_search_paging(HashMap<String, Object> map) {

      int begin_of_page = ((int)map.get("now_page") - 1) * Contents.RECORD_PER_PAGE;
      int start_num = begin_of_page + 1;
      int end_num = begin_of_page + Contents.RECORD_PER_PAGE;

      map.put("start_num", start_num);
      map.put("end_num", end_num);

      ArrayList<ContentsVO> list = this.contentsDAO.list_by_contentno_search_paging(map);

      return list;
    }
    
    @Override
    public int delete(int contentsno) {
      int cnt = this.contentsDAO.delete(contentsno);
      return cnt;
    }
    
    @Override
    public int increaseRecom(int contentsno) {
      int cnt = this.contentsDAO.increaseRecom(contentsno);
      return cnt;
    }

    @Override
    public int decreaseRecom(int contentsno) {
      int cnt = this.contentsDAO.decreaseRecom(contentsno);
      return cnt;
    }
    
    @Override
    public int increaseReplycnt(int contentsno) {
      int count = contentsDAO.increaseReplycnt(contentsno);
      return count;
    }

    @Override
    public int decreaseReplycnt(int contentsno) {
      int count = contentsDAO.decreaseReplycnt(contentsno);
      return count;
    }
    
    @Override
    public int increaseCnt(int contentsno) {
      int cnt = contentsDAO.increaseCnt(contentsno);
      return cnt;
    }

}
