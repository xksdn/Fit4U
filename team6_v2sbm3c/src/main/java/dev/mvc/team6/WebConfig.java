package dev.mvc.team6;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc; // 보통 Spring Boot에서는 명시적으로 필요하지 않지만, 있어도 무방합니다.
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import dev.mvc.member_info.Member_info;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")  // 모든 api 경로
                        .allowedOrigins("http://localhost:3000", "http://121.78.128.122:3000")
                        .allowedMethods("*")
                        .allowCredentials(true); // 인증 필요시
            }
        };
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // --- 1. 업로드된 이미지 파일을 위한 핸들러 ---
        String uploadDirPath = Member_info.getUploadDir();
        String resourceLocation = "file:///" + uploadDirPath.replace("\\", "/");
        

        registry.addResourceHandler("/profile_images/**") // /profile_images/ 로 시작하는 URL
                .addResourceLocations(resourceLocation); // 실제 서버의 업로드 폴더와 매핑

        // --- 2. 기본 CSS, JavaScript, 이미지 등 정적 리소스 파일을 위한 핸들러 추가 ---
        // 이 부분이 중요합니다. 기존 Spring Boot의 정적 리소스 자동 설정을 대체하기 때문에
        // 명시적으로 /static, /public 등의 경로를 등록해줘야 합니다.
        registry.addResourceHandler("/**") // 모든 정적 파일 요청 (CSS, JS, 기타 이미지 등)
                .addResourceLocations("classpath:/static/", "classpath:/public/", "classpath:/resources/");
                // 주로 사용하는 정적 리소스 폴더들을 여기에 추가합니다.
                // 보통은 'classpath:/static/' 만 있어도 충분한 경우가 많습니다.
                // 만약 /public 이나 /resources 에 파일이 있다면 함께 추가합니다.

        registry.addResourceHandler("/react/**")
                .addResourceLocations("classpath:/static/react/");
    }
}