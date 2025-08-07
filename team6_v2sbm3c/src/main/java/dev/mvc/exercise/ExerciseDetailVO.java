package dev.mvc.exercise;


import lombok.Data;

/**
CREATE TABLE exercise_detail(
    exercise_id     NUMBER(7)         NOT NULL,
    routine_id      NUMBER(7)         NOT NULL,
    exercise_name   VARCHAR2(100)         NOT NULL,
    set_cnt         NUMBER(10)         NOT NULL,
    cnt             NUMBER(10)        NOT NULL,
    unit            VARCHAR2(7)       NOT NULL,
    kcal            NUMBER(5)           NOT NULL,
    ex_youtube      VARCHAR2(100)     NULL,
    ex_days         NUMBER(5)         NOT NULL,
    PRIMARY KEY (exercise_id),
    FOREIGN KEY (routine_id) REFERENCES exercise (routine_id)
)
 * */

@Data
public class ExerciseDetailVO {

  private int exercise_id;

  private int routine_id;

  private String exercise_name;
  
  private int cnt;
  
  private int set_cnt;

  private String unit;
  
  private int kcal;
  
  private String ex_youtube = "";
  
  private int ex_days;

}
