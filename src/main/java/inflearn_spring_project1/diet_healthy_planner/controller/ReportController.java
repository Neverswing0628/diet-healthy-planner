package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.*;
import inflearn_spring_project1.diet_healthy_planner.service.ReportService;
import inflearn_spring_project1.diet_healthy_planner.service.MealRecordService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 📊 리포트 및 캘린더 API 컨트롤러
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @Autowired
    private MealRecordService mealRecordService;
    
    /**
     * 월간 캘린더 데이터 조회 (JavaScript에서 호출하는 형태)
     * GET /api/reports/monthly/2025/9
     */
    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<List<CalendarDay>> getMonthlyCalendarData(
            @PathVariable int year,
            @PathVariable int month,
            HttpSession session) {
        
        try {
            String userSession = session.getId();
            List<CalendarDay> calendarData = mealRecordService.getMonthlyCalendarData(userSession, year, month);
            
            return ResponseEntity.ok(calendarData);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 월간 캘린더 데이터 조회 (쿼리 파라미터 방식)
     * GET /api/reports/calendar?year=2025&month=1
     */
    @GetMapping("/calendar")
    public ResponseEntity<Map<String, Object>> getMonthlyCalendar(
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            
            // 현재 날짜를 기본값으로 사용
            LocalDate now = LocalDate.now();
            if (year == 0) year = now.getYear();
            if (month == 0) month = now.getMonthValue();
            
            // 월간 캘린더 데이터 생성
            List<CalendarDay> calendarDays = reportService.getMonthlyCalendar(
                session.getId(), year, month, userInfo);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("year", year);
            response.put("month", month);
            response.put("calendarDays", calendarDays);
            response.put("hasUserInfo", userInfo != null);
            
            if (userInfo != null) {
                response.put("targetCalories", userInfo.calculateTargetCalories());
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "캘린더 데이터 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 특정 날짜의 상세 식단 정보 조회
     * GET /api/reports/day-details?date=2025-01-15
     */
    @GetMapping("/day-details")
    public ResponseEntity<Map<String, Object>> getDayDetails(
            @RequestParam String date,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            
            LocalDate targetDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
            
            Map<String, Object> dayDetails = reportService.getDayDetails(
                session.getId(), targetDate, userInfo);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.putAll(dayDetails);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "일별 상세 정보 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 주간 리포트 조회
     * GET /api/reports/weekly?date=2025-01-15 (해당 주의 아무 날짜)
     */
    @GetMapping("/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyReport(
            @RequestParam(required = false) String date,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            LocalDate targetDate = date != null ? 
                LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE) : 
                LocalDate.now();
            
            WeeklyReport weeklyReport = reportService.getWeeklyReport(
                session.getId(), targetDate, userInfo);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("weeklyReport", weeklyReport);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "주간 리포트 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 주간 리포트 데이터 조회 (간단한 형태)
     * GET /api/reports/weekly-data
     */
    @GetMapping("/weekly-data")
    public ResponseEntity<Map<String, Object>> getWeeklyReportData(HttpSession session) {
        try {
            String userSession = session.getId();
            LocalDate today = LocalDate.now();
            
            // 이번 주 시작일과 종료일 계산 (월요일 시작)
            LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
            LocalDate endOfWeek = startOfWeek.plusDays(6);
            
            // 주간 리포트 생성
            WeeklyReport weeklyReport = mealRecordService.generateWeeklyReport(userSession, startOfWeek, endOfWeek);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("startDate", startOfWeek.toString());
            response.put("endDate", endOfWeek.toString());
            response.put("avgCaloriesPerDay", weeklyReport.getAvgCaloriesPerDay());
            response.put("maxCaloriesPerDay", weeklyReport.getMaxCaloriesPerDay());
            response.put("minCaloriesPerDay", weeklyReport.getMinCaloriesPerDay());
            response.put("activeDays", weeklyReport.getActiveDays());
            response.put("totalMeals", weeklyReport.getTotalMeals());
            response.put("avgMealsPerDay", weeklyReport.getAvgMealsPerDay());
            response.put("topFoods", weeklyReport.getTopFoods());
            response.put("mealTypeStats", weeklyReport.getMealTypeStats());
            response.put("goodDays", weeklyReport.getGoodDays());
            response.put("underDays", weeklyReport.getUnderDays());
            response.put("overDays", weeklyReport.getOverDays());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("error", "주간 리포트 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 월간 요약 통계 조회
     * GET /api/reports/monthly-summary?year=2025&month=1
     */
    @GetMapping("/monthly-summary")
    public ResponseEntity<Map<String, Object>> getMonthlySummary(
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            String userSession = session.getId();
            
            LocalDate now = LocalDate.now();
            if (year == 0) year = now.getYear();
            if (month == 0) month = now.getMonthValue();
            
            // 월간 데이터 조회
            Double avgCalories = mealRecordService.getMonthlyAverageCalories(userSession, year, month);
            Integer mealCount = mealRecordService.getMonthlyMealCount(userSession, year, month);
            
            // 상위 음식 조회 (월간)
            LocalDate startOfMonth = LocalDate.of(year, month, 1);
            LocalDate endOfMonth = startOfMonth.withDayOfMonth(startOfMonth.lengthOfMonth());
            List<Map<String, Object>> topFoods = mealRecordService.getTopFoodsByPeriod(
                userSession, startOfMonth, endOfMonth, 5);
            
            double targetCaloriesPerDay = userInfo != null ? userInfo.calculateTargetCalories() : 2000.0;
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("year", year);
            summary.put("month", month);
            summary.put("avgCaloriesPerDay", Math.round(avgCalories * 10.0) / 10.0);
            summary.put("totalMeals", mealCount);
            summary.put("targetCaloriesPerDay", Math.round(targetCaloriesPerDay));
            summary.put("topFoods", topFoods);
            summary.put("achievementRate", targetCaloriesPerDay > 0 ? 
                Math.round((avgCalories / targetCaloriesPerDay) * 1000.0) / 10.0 : 0);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("summary", summary);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "월간 요약 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 영양소 목표 달성 현황 조회
     * GET /api/reports/nutrient-status?date=2025-01-15
     */
    @GetMapping("/nutrient-status")
    public ResponseEntity<Map<String, Object>> getNutrientStatus(
            @RequestParam(required = false) String date,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            String userSession = session.getId();
            LocalDate targetDate = date != null ? 
                LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE) : 
                LocalDate.now();
            
            // 목표 영양소 계산
            double targetCalories = userInfo.calculateTargetCalories();
            double targetProtein = targetCalories * 0.15 / 4; // 칼로리의 15%를 단백질로
            double targetCarbs = targetCalories * 0.55 / 4;   // 칼로리의 55%를 탄수화물로
            double targetFat = targetCalories * 0.30 / 9;     // 칼로리의 30%를 지방으로
            
            Map<String, Object> nutrientStatus = mealRecordService.getNutrientAchievementStatus(
                userSession, targetDate, targetCalories, targetProtein, targetCarbs, targetFat);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("date", targetDate.toString());
            response.putAll(nutrientStatus);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "영양소 현황 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
}