package dev.mvc.calendar;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.mvc.food.FoodDetailProcInter;
import dev.mvc.food.FoodProcInter;
import dev.mvc.member_info.Member_infoProcInter;
import dev.mvc.record.DTO.*;
import dev.mvc.record.exercise.ExRecordDetailProcInter;
import dev.mvc.record.exercise.ExRecordDetailVO;
import dev.mvc.record.exercise.ExRecordProcInter;
import dev.mvc.record.exercise.ExRecordVO;
import dev.mvc.tool.FoodNutritionUtil;
import dev.mvc.tool.Tool;
import dev.mvc.tool.Upload;
import dev.mvc.contents.Contents;
import dev.mvc.record.food.FoodrecordDetailProcInter;
import dev.mvc.record.food.FoodrecordDetailVO;
import dev.mvc.record.food.FoodrecordProcInter;
import dev.mvc.record.food.FoodrecordVO;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("api/cal")
public class CalendarRestCont {

//  @Autowired
//  private CalendarProcInter calendarProc;
//
//  @Autowired
//  private FoodProcInter foodProc;
//
//  @Autowired
//  private FoodDetailProcInter foodDetailProc;

  @Autowired
  private FoodrecordProcInter foodrecordProc;

  @Autowired
  private FoodrecordDetailProcInter foodrecordDetailProc;

  @Autowired
  private ExRecordProcInter exRecordProc;

  @Autowired
  private ExRecordDetailProcInter exRecordDetailProc;

  @Autowired
  @Qualifier("dev.mvc.member_info.Member_infoProc")
  private Member_infoProcInter member_infoProc;



  @PostMapping(value = "/food_create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Long> food_create(
          @ModelAttribute FoodrecordVO foodrecordVO,
          @RequestParam("items") String itemsJson,
          HttpSession session) {

    // 1. 사용자 UUID 가져오기
    Integer member_uuid = foodrecordVO.getMember_uuid();
    if (member_uuid == null) {
      member_uuid = (Integer) session.getAttribute("member_uuid");
    }
    if (member_uuid == null) {
      return ResponseEntity.status(401).build();
    }
    foodrecordVO.setMember_uuid(member_uuid);

    // 2. 날짜 String → Timestamp 변환 (VO에 frecord_date_str이 있으면 변환)
    if (foodrecordVO.getFrecord_date() == null && foodrecordVO.getFrecord_date_str() != null) {
      String dateStr = foodrecordVO.getFrecord_date_str();
      if (dateStr.length() >= 19) {
        Timestamp timestamp = Timestamp.valueOf(dateStr.replace("T", " ").substring(0, 19));
        foodrecordVO.setFrecord_date(timestamp);
      }
    }

    // 3. 파일 업로드 처리
    MultipartFile mf = foodrecordVO.getFile1MF();
    if (mf != null && mf.getSize() > 0 && mf.getOriginalFilename() != null && !mf.getOriginalFilename().isBlank() && Tool.checkUploadFile(mf.getOriginalFilename())) {
      String upDir = Contents.getUploadDir() + "food_record/"; // 폴더명 맞게 지정

      File dir = new File(upDir);
      if (!dir.exists()) {
        dir.mkdir();
      }

      String file1 = mf.getOriginalFilename();
      String file1saved = Upload.saveFileSpring(mf, upDir);
      String thumb1 = Tool.isImage(file1saved) ? Tool.preview(upDir, file1saved, 200, 150) : "";


      foodrecordVO.setFile1(file1);
      foodrecordVO.setFile1saved(file1saved);
      foodrecordVO.setThumb1(thumb1);
      foodrecordVO.setSize1(mf.getSize());
    }

    // 4. 식단 메인 기록 DB 저장
    int result = this.foodrecordProc.create(foodrecordVO);
    if (result != 1) {
      return ResponseEntity.internalServerError().build();
    }
    int savedFrecordId = foodrecordVO.getFrecord_id();

    // 5. 음식 상세리스트 JSON 파싱 & DB 저장
    try {
      ObjectMapper mapper = new ObjectMapper();
      List<FoodrecordDetailDTO> itemList = mapper.readValue(itemsJson, new TypeReference<List<FoodrecordDetailDTO>>() {});
      for (FoodrecordDetailDTO item : itemList) {

        String englishFood = FoodNutritionUtil.translateToEnglish(item.getFood_name() + " " + item.getQuantity_amount()+item.getQuantity_unit());
//        String query = englishFood + " " + item.getQuantity_amount()+item.getQuantity_unit() + "\n";
        System.out.println("-> query: " + englishFood);

        NutritionInfo info = FoodNutritionUtil.searchNutritionix(englishFood);

        if (info != null) {
          item.setCalories((int) Math.ceil(info.getCalories()));
          item.setProtein((int) Math.ceil(info.getProtein()));
          item.setCarbs((int) Math.ceil(info.getCarbs()));
          item.setFat((int) Math.ceil(info.getFat()));
        }

        System.out.println("-> 등록 칼로리: " + item.getCalories());
        System.out.println("-> 등록 단백질: " + item.getProtein());
        System.out.println("-> 등록 탄수화물: " + item.getCarbs());
        System.out.println("-> 등록 지방: " + item.getFat());

        FoodrecordDetailVO vo = new FoodrecordDetailVO();
        vo.setFrecord_id(savedFrecordId);
        vo.setFood_name(item.getFood_name());
        vo.setQuantity_amount(item.getQuantity_amount());
        vo.setQuantity_unit(item.getQuantity_unit());
        vo.setCalories(item.getCalories());
        vo.setProtein(item.getProtein());
        vo.setCarbs(item.getCarbs());
        vo.setFat(item.getFat());
        this.foodrecordDetailProc.create(vo);
      }
    } catch (Exception e) {
      log.error("음식 리스트 파싱 실패", e);
      return ResponseEntity.status(500).build();
    }

    return ResponseEntity.ok((long) savedFrecordId);
  }


  @PostMapping("/food_delete")
  public ResponseEntity<?> food_delete(@RequestBody Map<String, Object> req) {
    int frecord_id = Integer.parseInt(req.get("frecord_id").toString());
    this.foodrecordDetailProc.deleteByRecord(frecord_id);

    int result = foodrecordProc.delete(frecord_id);
    if (result == 1) {
      return ResponseEntity.ok().build();
    } else {
      return ResponseEntity.status(500).body("삭제 실패");
    }
  }


  @PostMapping(value = "/food_update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> food_update(
          @ModelAttribute FoodrecordVO foodrecordVO,
          @RequestParam("items") String itemsJson
  ) {
    int frecord_id = foodrecordVO.getFrecord_id();
    FoodrecordVO vo = this.foodrecordProc.read(frecord_id);

    // 날짜/끼니 등 수정
    if (foodrecordVO.getFrecord_date_str() != null) {
      String dateStr = foodrecordVO.getFrecord_date_str();
      if (dateStr.length() >= 19) {
        Timestamp timestamp = Timestamp.valueOf(dateStr.replace("T", " ").substring(0, 19));
        vo.setFrecord_date(timestamp);
      }
    }
    vo.setMeal_type(foodrecordVO.getMeal_type());

    // (★) 파일 업로드가 있으면 파일도 교체
    MultipartFile mf = foodrecordVO.getFile1MF();
    if (mf != null && mf.getSize() > 0 && mf.getOriginalFilename() != null && !mf.getOriginalFilename().isBlank() && Tool.checkUploadFile(mf.getOriginalFilename())) {
      String upDir = Contents.getUploadDir() + "food_record/";
      String file1 = mf.getOriginalFilename();
      String file1saved = Upload.saveFileSpring(mf, upDir);
      String thumb1 = Tool.isImage(file1saved) ? Tool.preview(upDir, file1saved, 200, 150) : "";
      vo.setFile1(file1);
      vo.setFile1saved(file1saved);
      vo.setThumb1(thumb1);
      vo.setSize1(mf.getSize());
    }
    int result = this.foodrecordProc.update(vo);

    // 상세 음식 전부 삭제 후 재삽입
    this.foodrecordDetailProc.deleteByRecord(frecord_id);

    try {
      ObjectMapper mapper = new ObjectMapper();
      List<FoodrecordDetailDTO> itemList = mapper.readValue(itemsJson, new TypeReference<List<FoodrecordDetailDTO>>() {});
      for (FoodrecordDetailDTO item : itemList) {
        String englishFood = FoodNutritionUtil.translateToEnglish(item.getFood_name() + " " + item.getQuantity_amount()+item.getQuantity_unit());
//        String query = englishFood + " " + item.getQuantity_amount()+item.getQuantity_unit();

        System.out.println("-> query: " + englishFood);
        NutritionInfo info = FoodNutritionUtil.searchNutritionix(englishFood);

        if (info != null) {
          item.setCalories((int) Math.ceil(info.getCalories()));
          item.setProtein((int) Math.ceil(info.getProtein()));
          item.setCarbs((int) Math.ceil(info.getCarbs()));
          item.setFat((int) Math.ceil(info.getFat()));
        }
        System.out.println("-> 수정 칼로리: " + item.getCalories());
        System.out.println("-> 수정 단백질: " + item.getProtein());
        System.out.println("-> 수정 탄수화물: " + item.getCarbs());
        System.out.println("-> 수정 지방: " + item.getFat());

        FoodrecordDetailVO detailVO = new FoodrecordDetailVO();
        detailVO.setFrecord_id(frecord_id);
        detailVO.setFood_name(item.getFood_name());
        detailVO.setQuantity_amount(item.getQuantity_amount());
        detailVO.setQuantity_unit(item.getQuantity_unit());
        detailVO.setCalories(item.getCalories());
        detailVO.setProtein(item.getProtein());
        detailVO.setCarbs(item.getCarbs());
        detailVO.setFat(item.getFat());
        this.foodrecordDetailProc.create(detailVO);
      }
    } catch (Exception e) {
      log.error("음식 리스트 파싱 실패", e);
      return ResponseEntity.status(500).build();
    }

    if (result == 1) {
      return ResponseEntity.ok().build();
    } else {
      return ResponseEntity.status(500).body("수정 실패");
    }
  }




  @GetMapping("/food_list")
  public ResponseEntity<?> food_list (@RequestParam("member_uuid") int member_uuid) {

    ArrayList<FoodrecordVO> foodlist = this.foodrecordProc.list(member_uuid);

    Map<String, String> mealTypeMap = Map.of(
            "breakfast", "아침",
            "lunch",     "점심",
            "dinner",    "저녁"
    );

    List<Map<String, Object>> events = new ArrayList<>();
    for (FoodrecordVO record : foodlist) {
      Map<String, Object> event = new HashMap<>();

      event.put("id", record.getFrecord_id());
      String mealType = mealTypeMap.getOrDefault(record.getMeal_type(), record.getMeal_type());
      event.put("title", mealType+"식사");
      event.put("start", record.getFrecord_date().toLocalDateTime().toString());

      events.add(event);
    }


//    System.out.println("-> 식단 헤더 정보 전송: " + events);
    return ResponseEntity.ok(events);
  }


  @GetMapping("/food_detail")
  public ResponseEntity<?> food_detail (@RequestParam("frecord_id") int frecord_id) {
    FoodrecordVO record = this.foodrecordProc.read(frecord_id);
    ArrayList<FoodrecordDetailVO> detailVOList = this.foodrecordDetailProc.list(frecord_id);

    Map<String, String> mealTypeMap = Map.of(
            "breakfast", "아침",
            "lunch",     "점심",
            "dinner",    "저녁"
    );

    Map<String, Object> result = new HashMap<>();
    String mealType = mealTypeMap.getOrDefault(record.getMeal_type(), record.getMeal_type());
    result.put("meal_type", mealType);
    result.put("frecord_date", record.getFrecord_date().toLocalDateTime().toString());
    result.put("items", detailVOList);


    result.put("file1", record.getFile1());
    result.put("file1saved", record.getFile1saved());
    result.put("thumb1", record.getThumb1());


//    System.out.println("-> 식단 세부 정보 전송: " + result);
    return ResponseEntity.ok(result);
  }


  @PostMapping("ex_create")
  public ResponseEntity<?> ex_create (@RequestBody ExRecordDTO exRecordDTO, HttpSession session) {

    Integer member_uuid = exRecordDTO.getMember_uuid();

    ExRecordVO exRecordVO = new ExRecordVO();
    exRecordVO.setMember_uuid(member_uuid);

    String dateStr = exRecordDTO.getExrecord_date();
    Timestamp timestamp = ParseDate.parseDate(dateStr);

    exRecordVO.setExrecord_date(timestamp);

    int result = this.exRecordProc.create(exRecordVO);
    if (result != 1) {
      return ResponseEntity.internalServerError().build();
    }

    int savedExrecord_id = exRecordVO.getExrecord_id();

    for (ExRecordDetailDTO item : exRecordDTO.getItems()) {
      ExRecordDetailVO vo = new ExRecordDetailVO();
      vo.setExrecord_id(savedExrecord_id);
      vo.setEx_name(item.getEx_name());
      vo.setSet_cnt(item.getSet_cnt());
      vo.setCnt(item.getCnt());
      vo.setEx_unit(item.getEx_unit());

      this.exRecordDetailProc.create(vo);
    }
    return ResponseEntity.ok((long)savedExrecord_id);
  }


  @PostMapping("/ex_update")
  public ResponseEntity<?> ex_update(@RequestBody ExRecordDTO exRecordDTO) {
    int exrecord_id = exRecordDTO.getExrecord_id();

    ExRecordVO vo = this.exRecordProc.read(exrecord_id);
    vo.setExrecord_date(ParseDate.parseDate(exRecordDTO.getExrecord_date()));
    int result = this.exRecordProc.update(vo);

    this.exRecordDetailProc.deleteByRecord(exrecord_id);
    for (ExRecordDetailDTO item : exRecordDTO.getItems()) {
      ExRecordDetailVO detailVO = new ExRecordDetailVO();
      detailVO.setExrecord_id(exrecord_id);
      detailVO.setEx_name(item.getEx_name());
      detailVO.setSet_cnt(item.getSet_cnt());
      detailVO.setCnt(item.getCnt());
      detailVO.setEx_unit(item.getEx_unit());

      this.exRecordDetailProc.create(detailVO);
    }

    if (result == 1) {
      return ResponseEntity.ok().build();
    } else {
      return ResponseEntity.status(500).body("수정 실패");
    }
  }

  @PostMapping("/ex_delete")
  public ResponseEntity<?> ex_delete(@RequestBody Map<String, Object> req) {
    int exrecord_id = Integer.parseInt(req.get("exrecord_id").toString());
    this.exRecordDetailProc.deleteByRecord(exrecord_id);

    int result = this.exRecordProc.delete(exrecord_id);
    if (result == 1) {
      return ResponseEntity.ok().build();
    } else {
      return ResponseEntity.status(500).body("삭제 실패");
    }
  }


  @GetMapping("/ex_list")
  public ResponseEntity<?> ex_list(@RequestParam("member_uuid") int member_uuid) {

    ArrayList<ExRecordVO> exList = this.exRecordProc.list(member_uuid);

    List<Map<String, Object>> events = new ArrayList<>();
    for (ExRecordVO record : exList) {
      Map<String, Object> event = new HashMap<>();

      event.put("id", record.getExrecord_id());
      event.put("title", "운동기록");
      event.put("start", record.getExrecord_date().toLocalDateTime().toString());

      events.add(event);
    }

    return ResponseEntity.ok(events);
  }


  @GetMapping("/ex_detail")
  public ResponseEntity<?> ex_detail(@RequestParam("exrecord_id") int exrecord_id) {

    ExRecordVO record = this.exRecordProc.read(exrecord_id);
    ArrayList<ExRecordDetailVO> detailVOS = this.exRecordDetailProc.list(exrecord_id);

    Map<String, Object> result = new HashMap<>();
    result.put("exrecord_date", record.getExrecord_date().toLocalDateTime().toString());
    result.put("items", detailVOS);

    return ResponseEntity.ok(result);
  }


  @GetMapping("/all_list")
  public ResponseEntity<?> all_list(@RequestParam("member_uuid") int member_uuid) {
    ArrayList<FoodrecordVO> foodlist = this.foodrecordProc.list(member_uuid);

    Map<String, String> mealTypeMap = Map.of(
            "breakfast", "아침",
            "lunch",     "점심",
            "dinner",    "저녁"
    );

    List<Map<String, Object>> events = new ArrayList<>();
    for (FoodrecordVO record : foodlist) {
      Map<String, Object> event = new HashMap<>();

      event.put("id", "food_" + record.getFrecord_id());
      String mealType = mealTypeMap.getOrDefault(record.getMeal_type(), record.getMeal_type());
      event.put("title", mealType+"식사");
      event.put("start", record.getFrecord_date().toLocalDateTime().toString());
      event.put("type", "food");

      events.add(event);
    }


    ArrayList<ExRecordVO> exList = this.exRecordProc.list(member_uuid);

    for (ExRecordVO record : exList) {
      Map<String, Object> event = new HashMap<>();

      event.put("id", "ex_" + record.getExrecord_id());
      event.put("title", "운동기록");
      event.put("start", record.getExrecord_date().toLocalDateTime().toString());
      event.put("type", "exercise");

      events.add(event);
    }


    return ResponseEntity.ok(events);
  }

}
