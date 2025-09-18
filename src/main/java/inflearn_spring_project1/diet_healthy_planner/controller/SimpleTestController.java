package inflearn_spring_project1.diet_healthy_planner.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 최소한의 테스트 컨트롤러 - DB 연결 없이도 실행 가능
 */
@RestController
public class SimpleTestController {
    
    @GetMapping("/test")
    public Map<String, String> simpleTest() {
        return Map.of(
            "status", "OK",
            "message", "Spring Boot 서버가 정상 실행 중입니다!",
            "timestamp", String.valueOf(System.currentTimeMillis())
        );
    }
}
