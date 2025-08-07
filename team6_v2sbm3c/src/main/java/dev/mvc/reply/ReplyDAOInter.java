package dev.mvc.reply;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReplyDAOInter {

  public int create(ReplyVO replyVO); 
  
  public List<ReplyMemberVO> list_by_contentsno_join(int contentsno);
  
  public List<ReplyMemberVO> list_by_contentsno_join_500(int contentsno);
  
  public ReplyVO read (int replyno);
  
  public int update(ReplyVO replyVO);
  
  public int delete(int replyno);
  
  public int delete_all(int contentsno);
}