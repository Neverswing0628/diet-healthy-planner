package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.*;

/**
 * 🧪 Mock 식단 관리 API 컨트롤러 (실제 음식 데이터 사용)
 * 실제 FoodService를 사용하여 CSV에서 로드된 음식 데이터도 처리
 */
@RestController
@RequestMapping("/api/mock-meal-records")
@CrossOrigin(origins = "*")
public class MockMealRecordController {
    
    @Autowired
    private FoodService foodService; // 실제 음식 서비스 주입
    
    // 메모리에 저장할 Mock 식단 기록들 (세션별, 날짜별 분리)
    private static Map<String, Map<String, List<Map<String, Object>>>> sessionMealRecords = new HashMap<>();
    
    /**
     * 🍽️ Mock 식단 기록 추가 (실제 음식 데이터 사용)
     * POST /api/mock-meal-records
     */
    @PostMapping("")
    public ResponseEntity<Map<String, Object>> addMockMealRecord(
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        
        try {
            String sessionId = session.getId();
            System.out.println("🍽️ Mock 식단 기록 요청: " + request);
            
            // 요청 데이터 파싱
            Long foodId = Long.valueOf(request.get("foodId").toString());
            String mealType = request.get("mealType").toString();
            Double amount = Double.valueOf(request.get("amount").toString());
            
            System.out.println("📊 요청 정보 - Food ID: " + foodId + ", Meal Type: " + mealType + ", Amount: " + amount + "g");
            
            // ✅ 실제 데이터베이스에서 음식 데이터 조회
            Food food = foodService.getFoodDetails(foodId);
            if (food == null) {
                System.err.println("❌ 해당 ID의 음식을 찾을 수 없음: " + foodId);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "해당 ID의 음식을 찾을 수 없습니다: " + foodId));
            }
            
            System.out.println("✅ 음식 찾음: " + food.getName() + " (" + food.getCaloriesPer100g() + "kcal/100g)");
            
            // 영양소 계산 (실제 Food 객체 사용)
            double ratio = amount / 100.0;
            double calories = food.getCaloriesPer100g().doubleValue() * ratio;
            double protein = food.getProteinPer100g().doubleValue() * ratio;
            double carbs = food.getCarbsPer100g().doubleValue() * ratio;
            double fat = food.getFatPer100g().doubleValue() * ratio;
            
            // 기록 날짜 설정 (요청에서 받거나 오늘 날짜 사용)
            String recordDate;
            if (request.containsKey("recordDate")) {
                recordDate = request.get("recordDate").toString();
            } else {
                recordDate = java.time.LocalDate.now().toString(); // 오늘 날짜
            }
            
            System.out.println("📅 기록 날짜: " + recordDate);
            
            // Mock 기록 생성
            Map<String, Object> mealRecord = new HashMap<>();
            mealRecord.put("id", System.currentTimeMillis()); // 유니크 ID
            mealRecord.put("foodId", foodId);
            mealRecord.put("foodName", food.getName());
            mealRecord.put("mealType", mealType);
            mealRecord.put("amount", amount);
            mealRecord.put("totalCalories", Math.round(calories * 100.0) / 100.0);
            mealRecord.put("totalProtein", Math.round(protein * 100.0) / 100.0);
            mealRecord.put("totalCarbs", Math.round(carbs * 100.0) / 100.0);
            mealRecord.put("totalFat", Math.round(fat * 100.0) / 100.0);
            mealRecord.put("recordDate", recordDate); // 날짜 정보 추가
            mealRecord.put("recordedAt", new Date());
            
            // 세션별, 날짜별 기록에 추가
            sessionMealRecords.computeIfAbsent(sessionId, k -> new HashMap<>())
                .computeIfAbsent(recordDate, k -> new ArrayList<>())
                .add(mealRecord);
            
            System.out.println("✅ Mock 식단 기록 추가 성공: " + food.getName() + " - " + calories + "kcal");
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "식사 기록이 추가되었습니다.",
                "id", mealRecord.get("id"),
                "foodName", food.getName(),
                "calories", mealRecord.get("totalCalories")
            ));
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Mock 식단 기록 추가 오류: " + e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "식사 기록 추가 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 📅 특정 날짜의 Mock 식단 기록 조회 (프론트엔드 호환)
     * GET /api/mock-meal-records/date/2025-09-12
     */
    @GetMapping("/date/{dateString}")
    public ResponseEntity<List<Map<String, Object>>> getMockMealRecordsByDate(
            @PathVariable String dateString,
            HttpSession session) {
        
        try {
            String sessionId = session.getId();
            System.out.println("📅 Mock 식단 기록 조회: " + dateString + " (세션: " + sessionId + ")");
            
            // 날짜별 구조에서 특정 날짜의 기록만 조회
            Map<String, List<Map<String, Object>>> sessionData = sessionMealRecords.getOrDefault(sessionId, new HashMap<>());
            List<Map<String, Object>> records = sessionData.getOrDefault(dateString, new ArrayList<>());
            
            System.out.println("📊 조회된 기록 수: " + records.size());
            
            // 프론트엔드가 기대하는 형식으로 변환
            List<Map<String, Object>> formattedRecords = new ArrayList<>();
            for (Map<String, Object> record : records) {
                Map<String, Object> formatted = new HashMap<>();
                formatted.put("id", record.get("id"));
                formatted.put("foodName", record.get("foodName"));
                formatted.put("mealType", record.get("mealType"));
                formatted.put("amount", record.get("amount"));
                formatted.put("totalCalories", record.get("totalCalories"));
                formatted.put("totalProtein", record.get("totalProtein"));
                formatted.put("totalCarbs", record.get("totalCarbs"));
                formatted.put("totalFat", record.get("totalFat"));
                formattedRecords.add(formatted);
            }
            
            return ResponseEntity.ok(formattedRecords);
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Mock 식단 기록 조회 오류: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 🗑️ Mock 식단 기록 삭제 (프론트엔드 호환)
     * DELETE /api/mock-meal-records/{recordId}
     */
    @DeleteMapping("/{recordId}")
    public ResponseEntity<Map<String, Object>> deleteMockMealRecord(
            @PathVariable Long recordId,
            HttpSession session) {
        
        try {
            String sessionId = session.getId();
            System.out.println("🗑️ Mock 식단 기록 삭제: " + recordId);
            
            // 모든 날짜의 기록에서 해당 ID를 찾아 삭제
            Map<String, List<Map<String, Object>>> sessionData = sessionMealRecords.getOrDefault(sessionId, new HashMap<>());
            boolean removed = false;
            
            for (List<Map<String, Object>> dayRecords : sessionData.values()) {
                if (dayRecords.removeIf(record -> record.get("id").equals(recordId))) {
                    removed = true;
                    break;
                }
            }
            
            if (removed) {
                System.out.println("✅ Mock 기록 삭제 성공: " + recordId);
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "식사 기록이 삭제되었습니다."
                ));
            } else {
                System.err.println("❌ 삭제할 기록을 찾을 수 없음: " + recordId);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "삭제할 기록을 찾을 수 없습니다."));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("error", "식사 기록 삭제 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    /**
     * 🧪 Mock 데이터 초기화 (디버깅용)
     * DELETE /api/mock-meal-records/test/clear
     */
    @DeleteMapping("/test/clear")
    public ResponseEntity<Map<String, Object>> clearMockData(HttpSession session) {
        String sessionId = session.getId();
        sessionMealRecords.remove(sessionId);
        System.out.println("🗑️ Mock 데이터 초기화: " + sessionId);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Mock 데이터가 초기화되었습니다."
        ));
    }
    
    /**
     * 📅 월간 캘린더 데이터 조회 (캘린더 연동용)
     * GET /api/mock-meal-records/monthly/2025/9
     */
    @GetMapping("/monthly/{year}/{month}")
    public ResponseEntity<List<Map<String, Object>>> getMonthlyCalendarData(
            @PathVariable int year,
            @PathVariable int month,
            HttpSession session) {
        
        try {
            String sessionId = session.getId();
            System.out.println("📅 월간 캘린더 데이터 조회: " + year + "년 " + month + "월");
            
            Map<String, List<Map<String, Object>>> sessionData = sessionMealRecords.getOrDefault(sessionId, new HashMap<>());
            List<Map<String, Object>> calendarDays = new ArrayList<>();
            
            // 해당 월의 모든 날짜에 대해 캘린더 데이터 생성
            java.time.LocalDate startDate = java.time.LocalDate.of(year, month, 1);
            java.time.LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
            
            for (java.time.LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                String dateString = date.toString();
                List<Map<String, Object>> dayRecords = sessionData.getOrDefault(dateString, new ArrayList<>());
                
                // 일일 총합 계산
                double totalCalories = 0;
                double totalProtein = 0;
                double totalCarbs = 0;
                double totalFat = 0;
                
                for (Map<String, Object> record : dayRecords) {
                    totalCalories += (Double) record.getOrDefault("totalCalories", 0.0);
                    totalProtein += (Double) record.getOrDefault("totalProtein", 0.0);
                    totalCarbs += (Double) record.getOrDefault("totalCarbs", 0.0);
                    totalFat += (Double) record.getOrDefault("totalFat", 0.0);
                }
                
                // 캘린더 데이터 생성
                Map<String, Object> calendarDay = new HashMap<>();
                calendarDay.put("date", dateString);
                calendarDay.put("hasRecords", !dayRecords.isEmpty());
                calendarDay.put("totalCalories", Math.round(totalCalories * 100.0) / 100.0);
                calendarDay.put("totalProtein", Math.round(totalProtein * 100.0) / 100.0);
                calendarDay.put("totalCarbs", Math.round(totalCarbs * 100.0) / 100.0);
                calendarDay.put("totalFat", Math.round(totalFat * 100.0) / 100.0);
                calendarDay.put("mealCount", dayRecords.size());
                
                // 목표 칼로리 대비 달성률 계산 (기본 2000kcal)
                double targetCalories = 2000.0;
                double achievementRate = targetCalories > 0 ? (totalCalories / targetCalories) * 100 : 0;
                String status = "UNKNOWN";
                
                if (totalCalories > 0) {
                    if (achievementRate < 80) {
                        status = "UNDER";
                    } else if (achievementRate <= 120) {
                        status = "GOOD";
                    } else {
                        status = "OVER";
                    }
                }
                
                calendarDay.put("targetCalories", targetCalories);
                calendarDay.put("achievementRate", Math.round(achievementRate * 10.0) / 10.0);
                calendarDay.put("status", status);
                
                calendarDays.add(calendarDay);
            }
            
            System.out.println("✅ 월간 캘린더 데이터 생성 완료: " + calendarDays.size() + "개 날짜");
            return ResponseEntity.ok(calendarDays);
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ 월간 캘린더 데이터 조회 오류: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 📊 세션별 Mock 데이터 현황 조회 (디버깅용)
     * GET /api/mock-meal-records/test/status
     */
    @GetMapping("/test/status")
    public ResponseEntity<Map<String, Object>> getMockDataStatus(HttpSession session) {
        String sessionId = session.getId();
        Map<String, List<Map<String, Object>>> sessionData = sessionMealRecords.getOrDefault(sessionId, new HashMap<>());
        
        // 모든 날짜의 기록 수 계산
        int totalRecords = sessionData.values().stream()
            .mapToInt(List::size)
            .sum();
        
        Map<String, Object> status = new HashMap<>();
        status.put("sessionId", sessionId);
        status.put("recordCount", totalRecords);
        status.put("dateCount", sessionData.size());
        status.put("recordsByDate", sessionData);
        status.put("allSessions", sessionMealRecords.keySet());
        
        return ResponseEntity.ok(status);
    }
}