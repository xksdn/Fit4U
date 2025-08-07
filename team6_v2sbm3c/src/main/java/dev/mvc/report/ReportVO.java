package dev.mvc.report;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ReportVO {

  /** 리포트 고유 번호 (PK) */
  private int report_id;

  /** 유저 고유 번호 (PK) */
  private int member_uuid;

  /** 리포트 이름 */
  private String report_name;

  /** 리포트 분석 시작일 (월요일) */
  private String period_start;

  /** 리포트 분석 종료일 (금요일) */
  private String period_end;

  /** 종합 분석 결과 요약 (AI) */
  private String summary_text;

  /** 목표 달성률 (90%) */
  private int goal_score;

  /** 추천 총 섭취 칼로리 */
  private int kcal_goal;

  /** 실제 섭취 칼로리 */
  private int kcal_actual;

  /** 추천 총 단백질 */
  private int protein_goal;

  /** 실제 섭취 단백질 */
  private int protein_actual;

  /** 추천 총 지방 */
  private int fat_goal;

  /** 실제 섭취 지방 */
  private int fat_actual;

  /** 추천 총 탄수화물 */
  private int carb_goal;

  /** 실제 섭취 탄수화물 */
  private int carb_actual;

  /** 추천 총 운동량(칼로리) */
  private int exercise_goal;

  /** 실제 운동량 (칼로리) */
  private int exercise_actual;

  /** 상세 AI 피드백 (CLOB) */
  private String feedback_json;

  /** 원본 데이터 json */
  private String raw_result_json;

  /** 생성일 */
  private Timestamp create_at;

}
