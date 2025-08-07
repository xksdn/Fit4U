package dev.mvc.contents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContentsDAOInter {

    public int create(ContentsVO contentsVO); // 등록
    
    public List<ContentsVO> list_all();
    
    public ContentsVO read(int contentsno);
    
    public int map(HashMap<String, Object> map);

    public int youtube(HashMap<String, Object> map);
    
    public int password_check(HashMap<String, Object> hashMap);
    
    public int update_text(ContentsVO contentsVO);
    
    public int update_file(ContentsVO contentsVO);
    
    public ArrayList<ContentsVO> list_by_contentno_search(HashMap<String, Object> hashMap);
    
    public int list_by_contentno_search_count(HashMap<String, Object> hashMap);
    
    public ArrayList<ContentsVO> list_by_contentno_search_paging(HashMap<String, Object> map);
    
    public int delete(int contentsno);
    
    public int increaseRecom(int contentsno);
    
    public int decreaseRecom(int contentsno);
    
    public int increaseReplycnt(int contentsno);

    public int decreaseReplycnt(int contentsno);
    
    public int increaseCnt(int contentsno);
    
}
