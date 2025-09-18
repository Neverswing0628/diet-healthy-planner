package inflearn_spring_project1.diet_healthy_planner.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import inflearn_spring_project1.diet_healthy_planner.mapper.FoodMapper;

import java.util.Map;

/**
 * 시스템 상태 확인용 컨트롤러
 */
@RestController
@RequestMapping("/api/health")
public class HealthCheckController {
    
    @Autowired
    private FoodMapper foodMapper;
    
    /**
     * 시스템 상태 확인
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        try {
            // 데이터베이스 연결 테스트
            int foodCount = foodMapper.countSearchResults("");
            
            return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "message", "Spring Boot 서버가 정상 실행중입니다",
                "database", "connected",
                "totalFoods", foodCount,
                "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "status", "partial",
                "message", "서버는 실행중이지만 데이터베이스 연결에 문제가 있습니다",
                "error", e.getMessage(),
                "timestamp", System.currentTimeMillis()
            ));
        }
    }
    
    /**
     * 간단한 API 테스트
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> simpleTest() {
        return ResponseEntity.ok(Map.of(
            "message", "Spring Boot API가 정상 작동중입니다!",
            "version", "1.0.0",
            "framework", "Spring Boot 3.5.5"
        ));
    }
}
