package dev.mvc.notice;

import java.util.ArrayList;

public interface NoticeProcInter {
  /**
   * 공지사항 작성
   * @param noticeVO
   * @return
   */
  public int create(NoticeVO noticeVO);
  /**
   * 목록
   * @return
   */
  public ArrayList<NoticeVO> list();
  /**
   * 조회
   * @param notice_uuid
   * @return
   */
  public NoticeVO read(int notice_uuid);
  /**
   * 수정
   * @param noticeVO
   * @return
   */
  public int update(NoticeVO noticeVO);
  /**
   * 삭제
   * @param notice_uuid
   * @return
   */
  public int delete(int notice_uuid);
}
