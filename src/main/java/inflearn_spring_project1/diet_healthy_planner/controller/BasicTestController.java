package inflearn_spring_project1.diet_healthy_planner.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

/**
 * 기본 테스트 컨트롤러 (MyBatis 없이)
 */
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class BasicTestController {
    
    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello, Diet Planner!");
        response.put("status", "success");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> response = new HashMap<>();
        response.put("application", "Diet Healthy Planner");
        response.put("version", "0.0.1");
        response.put("status", "running");
        response.put("port", 8082);
        return ResponseEntity.ok(response);
    }
}
