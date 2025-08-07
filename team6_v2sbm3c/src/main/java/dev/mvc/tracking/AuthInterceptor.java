package dev.mvc.tracking;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    
    return true; // 로그인 상태면 정상 진행
  }

  // 컨트롤러 로직 실행 후, 뷰 렌더링 전에 호출
  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
      ModelAndView modelAndView) throws Exception {
//    System.out.println("✅ postHandle: 컨트롤러 처리 후 실행됨");
  }

  // 뷰 렌더링까지 다 끝난 후 실행 (예외가 있든 없든 무조건 실행)
  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
      throws Exception {
//    System.out.println("🔚 afterCompletion: 응답 완료 후 실행됨");
  }
}
