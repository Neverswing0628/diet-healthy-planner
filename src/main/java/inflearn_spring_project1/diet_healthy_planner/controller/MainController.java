package inflearn_spring_project1.diet_healthy_planner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * 메인 페이지 컨트롤러 - 사용자 정보 입력 및 음식 검색 화면
 */
@Controller
public class MainController {
    
    /**
     * 메인 페이지 (사용자 정보 입력)
     */
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }
    
    /**
     * 검색 결과 페이지
     */
    @GetMapping("/search")
    public String search() {
        return "forward:/search.html";
    }
    
    /**
     * 건강 정보 확인 페이지
     */
    @GetMapping("/health-info")
    public String healthInfo() {
        return "forward:/health-info.html";
    }
}
