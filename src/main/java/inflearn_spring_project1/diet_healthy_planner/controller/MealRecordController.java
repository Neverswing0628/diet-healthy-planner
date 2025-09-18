package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.MealRecord;
import inflearn_spring_project1.diet_healthy_planner.service.MealRecordService;
import inflearn_spring_project1.diet_healthy_planner.dto.UserInputDTO;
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
 * 🍽️ 식단 관리 API 컨트롤러 (기존 /api/meals + 새로운 /api/meal-records)
 */
@RestController
@CrossOrigin(origins = "*")
public class MealRecordController {
    
    @Autowired
    private MealRecordService mealRecordService;
    
    // ===== 기존 API (/api/meals) =====
    
    /**
     * 음식을 끼니에 추가
     * POST /api/meals/add
     */
    @PostMapping("/api/meals/add")
    public ResponseEntity<Map<String, Object>> addFoodToMeal(
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        
        try {
            // 세션에서 사용자 정보 가져오기
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            // 요청 데이터 파싱
            Long foodId = Long.valueOf(request.get("foodId").toString());
            String mealType = request.get("mealType").toString();
            Double amount = Double.valueOf(request.get("amount").toString());
            
            // 식단 기록 추가
            MealRecord mealRecord = mealRecordService.addFoodToMeal(
                session.getId(), foodId, mealType, amount);
            
            // 오늘 식단 정보와 함께 응답
            Map<String, Object> todayMeals = getTodayMealSummary(session.getId(), userInfo);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "음식이 추가되었습니다.");
            response.put("mealRecord", mealRecord);
            response.putAll(todayMeals);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "음식 추가 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 오늘의 식단 조회
     * GET /api/meals/today
     */
    @GetMapping("/api/meals/today")
    public ResponseEntity<Map<String, Object>> getTodayMeals(HttpSession session) {
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            Map<String, Object> response = getTodayMealSummary(session.getId(), userInfo);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "식단 조회 중 오류가 발생했습니다."));
        }
    }
    
    /**
     * 끼니별 칼로리 목표 조회
     * GET /api/meals/targets
     */
    @GetMapping("/api/meals/targets")
    public ResponseEntity<Map<String, Object>> getMealTargets(HttpSession session) {
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            double targetCalories = userInfo.calculateTargetCalories();
            
            Map<String, Object> targets = new HashMap<>();
            targets.put("totalTarget", Math.round(targetCalories));
            targets.put("breakfast", Math.round(targetCalories * 0.25)); // 25%
            targets.put("lunch", Math.round(targetCalories * 0.40));     // 40%
            targets.put("dinner", Math.round(targetCalories * 0.35));    // 35%
            
            return ResponseEntity.ok(Map.of("success", true, "targets", targets));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "목표 칼로리 조회 중 오류가 발생했습니다."));
        }
    }
    
    // ===== 새로운 API (/api/meal-records) - JavaScript에서 호출하는 형태 =====
    
    /**
     * 새로운 식사 기록 추가 (JavaScript에서 호출)
     * POST /api/meal-records
     */
    @PostMapping("/api/meal-records")
    public ResponseEntity<Map<String, Object>> createMealRecord(
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        
        try {
            System.out.println("🍽️ DB API: 식사 기록 추가 요청: " + request);
            
            String userSession = session.getId();
            System.out.println("🔑 세션 ID: " + userSession);
            
            // 요청 데이터 유효성 검사
            if (!request.containsKey("foodId") || !request.containsKey("mealType") || !request.containsKey("amount")) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "필수 필드가 누락되었습니다: foodId, mealType, amount"));
            }
            
            // 요청 데이터 파싱
            Long foodId = Long.valueOf(request.get("foodId").toString());
            String mealType = request.get("mealType").toString();
            Double amount = Double.valueOf(request.get("amount").toString());
            
            System.out.println("📊 파싱된 데이터 - Food ID: " + foodId + ", Meal Type: " + mealType + ", Amount: " + amount);
            
            // 식단 기록 추가
            System.out.println("💾 데이터베이스 서비스 호출 시도...");
            MealRecord mealRecord = mealRecordService.addFoodToMeal(
                userSession, foodId, mealType, amount);
            
            System.out.println("✅ DB API: 식사 기록 추가 성공: " + mealRecord.getId());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "식사 기록이 추가되었습니다.",
                "id", mealRecord.getId(),
                "foodName", mealRecord.getFoodName() != null ? mealRecord.getFoodName() : "Unknown",
                "calories", mealRecord.getTotalCalories()
            ));
            
        } catch (NumberFormatException e) {
            System.err.println("❌ DB API: 숫자 형식 오류: " + e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "잘못된 숫자 형식입니다: " + e.getMessage()));
        } catch (Exception e) {
            System.err.println("❌ DB API: 식사 기록 추가 실패: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "error", "데이터베이스 오류: " + e.getMessage(),
                    "type", "DATABASE_ERROR",
                    "suggestion", "데이터베이스 연결을 확인하거나 Mock API를 사용해주세요."
                ));
        }
    }
    
    /**
     * 특정 날짜의 식사 기록 조회 (JavaScript에서 호출)
     * GET /api/meal-records/date/2025-09-08
     */
    @GetMapping("/api/meal-records/date/{dateString}")
    public ResponseEntity<?> getMealRecordsByDate(
            @PathVariable String dateString,
            HttpSession session) {
        
        try {
            System.out.println("📅 DB API: 식사 기록 조회 - 날짜: " + dateString);
            
            String userSession = session.getId();
            LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
            
            List<MealRecord> mealRecords = mealRecordService.getMealsByDate(userSession, date);
            
            System.out.println("✅ DB API: 식사 기록 조회 성공 - " + mealRecords.size() + "개 발견");
            
            return ResponseEntity.ok(mealRecords);
            
        } catch (Exception e) {
            System.err.println("❌ DB API: 식사 기록 조회 실패: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "error", "데이터베이스 오류: " + e.getMessage(),
                    "type", "DATABASE_ERROR"
                ));
        }
    }
    
    /**
     * 식사 기록 삭제 (JavaScript에서 호출)
     * DELETE /api/meal-records/{recordId}
     */
    @DeleteMapping("/api/meal-records/{recordId}")
    public ResponseEntity<Map<String, Object>> deleteMealRecord(
            @PathVariable Long recordId,
            HttpSession session) {
        
        try {
            String userSession = session.getId();
            mealRecordService.removeFoodFromMeal(recordId, userSession);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "식사 기록이 삭제되었습니다."
            ));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("error", "식사 기록 삭제 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 식단에서 음식 삭제 (기존 API)
     * DELETE /api/meals/{mealRecordId}
     */
    @DeleteMapping("/api/meals/{mealRecordId}")
    public ResponseEntity<Map<String, Object>> removeFoodFromMeal(
            @PathVariable Long mealRecordId,
            HttpSession session) {
        
        try {
            UserInputDTO userInfo = (UserInputDTO) session.getAttribute("userInput");
            if (userInfo == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "사용자 정보를 먼저 입력해주세요."));
            }
            
            mealRecordService.removeFoodFromMeal(mealRecordId, session.getId());
            
            // 업데이트된 식단 정보 반환
            Map<String, Object> todayMeals = getTodayMealSummary(session.getId(), userInfo);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "음식이 삭제되었습니다.");
            response.putAll(todayMeals);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "음식 삭제 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    // Helper method: 오늘 식단 요약 정보
    private Map<String, Object> getTodayMealSummary(String sessionId, UserInputDTO userInfo) {
        LocalDate today = LocalDate.now();
        
        // 끼니별 기록 조회
        List<MealRecord> breakfastRecords = mealRecordService.getTodayMealsByType(sessionId, "BREAKFAST");
        List<MealRecord> lunchRecords = mealRecordService.getTodayMealsByType(sessionId, "LUNCH");
        List<MealRecord> dinnerRecords = mealRecordService.getTodayMealsByType(sessionId, "DINNER");
        List<MealRecord> snackRecords = mealRecordService.getTodayMealsByType(sessionId, "SNACK");
        
        // 목표 칼로리 계산 (아침 25%, 점심 40%, 저녁 35%)
        double targetCalories = userInfo.calculateTargetCalories();
        double breakfastTarget = targetCalories * 0.25;
        double lunchTarget = targetCalories * 0.40;
        double dinnerTarget = targetCalories * 0.35;
        
        // 현재 섭취 영양소 계산
        double breakfastCalories = mealRecordService.calculateMealCalories(breakfastRecords);
        double lunchCalories = mealRecordService.calculateMealCalories(lunchRecords);
        double dinnerCalories = mealRecordService.calculateMealCalories(dinnerRecords);
        double snackCalories = mealRecordService.calculateMealCalories(snackRecords);
        double totalCalories = breakfastCalories + lunchCalories + dinnerCalories + snackCalories;
        
        double breakfastProtein = mealRecordService.calculateMealProtein(breakfastRecords);
        double lunchProtein = mealRecordService.calculateMealProtein(lunchRecords);
        double dinnerProtein = mealRecordService.calculateMealProtein(dinnerRecords);
        double snackProtein = mealRecordService.calculateMealProtein(snackRecords);
        double totalProtein = breakfastProtein + lunchProtein + dinnerProtein + snackProtein;
        
        double breakfastCarbs = mealRecordService.calculateMealCarbs(breakfastRecords);
        double lunchCarbs = mealRecordService.calculateMealCarbs(lunchRecords);
        double dinnerCarbs = mealRecordService.calculateMealCarbs(dinnerRecords);
        double snackCarbs = mealRecordService.calculateMealCarbs(snackRecords);
        double totalCarbs = breakfastCarbs + lunchCarbs + dinnerCarbs + snackCarbs;
        
        double breakfastFat = mealRecordService.calculateMealFat(breakfastRecords);
        double lunchFat = mealRecordService.calculateMealFat(lunchRecords);
        double dinnerFat = mealRecordService.calculateMealFat(dinnerRecords);
        double snackFat = mealRecordService.calculateMealFat(snackRecords);
        double totalFat = breakfastFat + lunchFat + dinnerFat + snackFat;
        
        Map<String, Object> summary = new HashMap<>();
        
        // 전체 요약 (영양소 정보 포함)
        summary.put("totalTarget", Math.round(targetCalories));
        summary.put("totalConsumed", Math.round(totalCalories));
        summary.put("totalRemaining", Math.round(targetCalories - totalCalories));
        summary.put("totalProtein", Math.round(totalProtein * 10.0) / 10.0); // 소수점 1자리
        summary.put("totalCarbs", Math.round(totalCarbs * 10.0) / 10.0);
        summary.put("totalFat", Math.round(totalFat * 10.0) / 10.0);
        
        // 끼니별 요약
        Map<String, Object> meals = new HashMap<>();
        
        meals.put("breakfast", Map.of(
            "target", Math.round(breakfastTarget),
            "consumed", Math.round(breakfastCalories),
            "remaining", Math.round(breakfastTarget - breakfastCalories),
            "foods", breakfastRecords
        ));
        
        meals.put("lunch", Map.of(
            "target", Math.round(lunchTarget),
            "consumed", Math.round(lunchCalories),
            "remaining", Math.round(lunchTarget - lunchCalories),
            "foods", lunchRecords
        ));
        
        meals.put("dinner", Map.of(
            "target", Math.round(dinnerTarget),
            "consumed", Math.round(dinnerCalories),
            "remaining", Math.round(dinnerTarget - dinnerCalories),
            "foods", dinnerRecords
        ));
        
        meals.put("snack", Map.of(
            "target", 0, // 간식은 별도 목표 없음
            "consumed", Math.round(snackCalories),
            "remaining", 0,
            "foods", snackRecords
        ));
        
        summary.put("meals", meals);
        summary.put("date", today.toString());
        
        return summary;
    }
}
