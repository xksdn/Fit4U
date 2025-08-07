package dev.mvc.team6;

import java.io.File;
import java.util.List;
import dev.mvc.tool.Tool;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class ServerFilePathInitializer {

  private final String windowBasePath = "C:/kd/deploy";
  private final String linuxBasePath = "/home/ubuntu/deploy";

  private String osBasePath;

  @PostConstruct
  public void initializeFileDirectories() {
    String osName = System.getProperty("os.name").toLowerCase();

    if (osName.contains("win")) {
      osBasePath = windowBasePath;
    } else {
      osBasePath = linuxBasePath; // Mac과 Linux를 동일하게 처리
    }

    List<String> subPaths = List.of("mms/generated_image", // MMS 전송 시 이미지 경로
        "mms", // MMS 전송 디렉토리
        "images/food_analysis", // 음식 분석 이미지 저장소
        "team6/contents/storage" // 게시글 작성 시 파일 저장소
    );

    for (String subPath : subPaths) {
      String fullPath = osBasePath + File.separator + subPath.replace("/", File.separator);
      File dir = new File(fullPath);
      if (!dir.exists()) {
        boolean created = dir.mkdirs();
        System.out.println("경로 생성됨: " + fullPath + " → 성공 여부: " + created);
      } else {
        System.out.println("경로 존재함: " + fullPath);
      }
    }
  }
  
  
  

}
