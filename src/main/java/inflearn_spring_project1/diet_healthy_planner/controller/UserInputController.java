package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.UserInputDTO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 사용자 입력 처리 API 컨트롤러
 */
@RestController
@RequestMapping("/api/user-input")
@CrossOrigin(origins = "*")
public class UserInputController {
    
    /**
     * 사용자 기본 정보 저장 (세션)
     * POST /api/user-input/save
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveUserInput(
            @Valid @RequestBody UserInputDTO userInput,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 건강한 목표인지 검증
            if (!userInput.isHealthyWeightGoal()) {
                double currentBMI = userInput.calculateBMI();
                double targetBMI = userInput.calculateTargetBMI();
                double weightChangePercent = Math.abs(userInput.getTargetWeight() - userInput.getCurrentWeight()) 
                                           / userInput.getCurrentWeight() * 100;
                
                String warningMessage = buildHealthWarningMessage(currentBMI, targetBMI, weightChangePercent);
                
                response.put("success", false);
                response.put("warning", true);
                response.put("message", warningMessage);
                response.put("healthAdvice", getHealthAdvice(currentBMI, targetBMI));
                return ResponseEntity.badRequest().body(response);
            }
            
            // 세션에 사용자 정보 저장
            session.setAttribute("userInput", userInput);
            
            // 계산된 정보 반환
            Map<String, Object> calculatedInfo = new HashMap<>();
            calculatedInfo.put("bmr", Math.round(userInput.calculateBMR()));
            calculatedInfo.put("tdee", Math.round(userInput.calculateTDEE()));
            calculatedInfo.put("targetCalories", Math.round(userInput.calculateTargetCalories()));
            calculatedInfo.put("currentBMI", Math.round(userInput.calculateBMI() * 10) / 10.0);
            calculatedInfo.put("targetBMI", Math.round(userInput.calculateTargetBMI() * 10) / 10.0);
            calculatedInfo.put("weightToLose", userInput.getCurrentWeight() - userInput.getTargetWeight());
            calculatedInfo.put("recommendedWeeklyWeightLoss", calculateRecommendedWeeklyWeightLoss(userInput));
            calculatedInfo.put("estimatedWeeksToGoal", calculateEstimatedWeeks(userInput));
            
            response.put("success", true);
            response.put("message", "사용자 정보가 저장되었습니다.");
            response.put("userInfo", userInput);
            response.put("calculatedInfo", calculatedInfo);
            response.put("healthTips", getHealthTips(userInput));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "정보 저장 중 오류가 발생했습니다.");
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 저장된 사용자 정보 조회
     * GET /api/user-input/info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserInfo(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            UserInputDTO userInput = (UserInputDTO) session.getAttribute("userInput");
            
            if (userInput == null) {
                response.put("success", false);
                response.put("message", "저장된 사용자 정보가 없습니다.");
                response.put("sessionId", session.getId());
                response.put("debug", "Session attribute 'userInput' is null");
                return ResponseEntity.ok(response); // 404 대신 200으로 변경
            }
            
            // 계산된 정보도 함께 반환
            Map<String, Object> calculatedInfo = new HashMap<>();
            calculatedInfo.put("bmr", Math.round(userInput.calculateBMR()));
            calculatedInfo.put("tdee", Math.round(userInput.calculateTDEE()));
            calculatedInfo.put("targetCalories", Math.round(userInput.calculateTargetCalories()));
            calculatedInfo.put("currentBMI", Math.round(userInput.calculateBMI() * 10) / 10.0);
            calculatedInfo.put("targetBMI", Math.round(userInput.calculateTargetBMI() * 10) / 10.0);
            calculatedInfo.put("estimatedWeeksToGoal", calculateEstimatedWeeks(userInput));
            
            response.put("success", true);
            response.put("userInfo", userInput);
            response.put("calculatedInfo", calculatedInfo);
            response.put("healthTips", getHealthTips(userInput));
            response.put("sessionId", session.getId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "사용자 정보 조회 중 오류가 발생했습니다.");
            response.put("error", e.getMessage());
            response.put("sessionId", session.getId());
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 맞춤형 음식 추천을 위한 필터링 조건 생성
     * GET /api/user-input/food-filters
     */
    @GetMapping("/food-filters")
    public ResponseEntity<Map<String, Object>> getFoodFilters(HttpSession session) {
        UserInputDTO userInput = (UserInputDTO) session.getAttribute("userInput");
        
        Map<String, Object> response = new HashMap<>();
        if (userInput == null) {
            response.put("success", false);
            response.put("message", "사용자 정보를 먼저 입력해주세요.");
            return ResponseEntity.badRequest().body(response);
        }
        
        // 사용자 목표에 따른 음식 필터링 조건
        Map<String, Object> filters = new HashMap<>();
        double targetCalories = userInput.calculateTargetCalories();
        
        // 한 끼 권장 칼로리 (일일 칼로리의 약 30-35%)
        double mealCalories = targetCalories * 0.33;
        filters.put("maxCaloriesPerMeal", Math.round(mealCalories));
        
        // 목표에 따른 영양소 비율
        if (userInput.getCurrentWeight() > userInput.getTargetWeight()) {
            // 체중 감량 목표
            filters.put("minProteinPer100g", 15.0); // 단백질 중심
            filters.put("maxSugarPer100g", 5.0);    // 당분 제한
            filters.put("maxSodiumPer100g", 400.0); // 나트륨 제한
            filters.put("recommendedCategories", new String[]{"닭고기", "생선", "채소류", "해조류"});
        } else if (userInput.getCurrentWeight() < userInput.getTargetWeight()) {
            // 체중 증량 목표
            filters.put("minProteinPer100g", 10.0);
            filters.put("minCarbohydratePer100g", 20.0); // 탄수화물 중심
            filters.put("recommendedCategories", new String[]{"곡류", "견과류", "육류", "유제품"});
        } else {
            // 체중 유지 목표
            filters.put("minProteinPer100g", 12.0);
            filters.put("balancedNutrition", true);
            filters.put("recommendedCategories", new String[]{"균형잡힌 식단"});
        }
        
        response.put("success", true);
        response.put("filters", filters);
        response.put("dailyTargets", Map.of(
            "calories", Math.round(targetCalories),
            "protein", Math.round(userInput.getCurrentWeight() * 1.2), // 체중 1kg당 1.2g
            "carbohydrates", Math.round(targetCalories * 0.5 / 4), // 칼로리의 50%
            "fat", Math.round(targetCalories * 0.25 / 9) // 칼로리의 25%
        ));
        
        return ResponseEntity.ok(response);
    }
    
    // Helper methods
    private String buildHealthWarningMessage(double currentBMI, double targetBMI, double weightChangePercent) {
        StringBuilder message = new StringBuilder("건강상 주의가 필요한 목표입니다: ");
        
        if (targetBMI < 18.5) {
            message.append("목표 BMI가 저체중 범위입니다. ");
        }
        if (targetBMI > 25.0) {
            message.append("목표 BMI가 과체중 범위입니다. ");
        }
        if (weightChangePercent > 20) {
            message.append("체중 변화량이 현재 체중의 20%를 초과합니다. ");
        }
        
        message.append("건강한 체중 목표를 다시 설정해 주세요.");
        return message.toString();
    }
    
    private String getHealthAdvice(double currentBMI, double targetBMI) {
        if (currentBMI >= 18.5 && currentBMI <= 24.9) {
            return "현재 건강한 체중 범위입니다. 급격한 체중 변화보다는 근육량 증가와 체력 향상에 집중하는 것을 권장합니다.";
        } else if (currentBMI < 18.5) {
            return "현재 저체중 상태입니다. 균형잡힌 영양 섭취를 통한 건강한 체중 증가를 권장합니다.";
        } else {
            return "점진적인 체중 감량을 권장합니다. 주당 0.5-1kg씩 천천히 감량하는 것이 건강합니다.";
        }
    }
    
    private double calculateRecommendedWeeklyWeightLoss(UserInputDTO userInput) {
        double weightDiff = userInput.getCurrentWeight() - userInput.getTargetWeight();
        if (weightDiff > 0) {
            // 감량 목표
            return Math.min(1.0, Math.max(0.5, weightDiff / 20)); // 주당 0.5-1kg
        } else {
            // 증량 목표
            return Math.max(-0.5, Math.min(-0.3, weightDiff / 20)); // 주당 0.3-0.5kg
        }
    }
    
    private int calculateEstimatedWeeks(UserInputDTO userInput) {
        double weightDiff = Math.abs(userInput.getCurrentWeight() - userInput.getTargetWeight());
        double weeklyChange = Math.abs(calculateRecommendedWeeklyWeightLoss(userInput));
        return (int) Math.ceil(weightDiff / weeklyChange);
    }
    
    private String[] getHealthTips(UserInputDTO userInput) {
        if (userInput.getCurrentWeight() > userInput.getTargetWeight()) {
            return new String[]{
                "규칙적인 식사 시간을 유지하세요",
                "충분한 수분 섭취 (하루 2L 이상)",
                "단백질 섭취를 늘리고 정제된 탄수화물을 줄이세요",
                "주 3-4회 이상 유산소 운동을 하세요",
                "충분한 수면 (7-8시간)을 취하세요"
            };
        } else {
            return new String[]{
                "소량씩 자주 먹기 (하루 5-6회)",
                "단백질과 탄수화물을 함께 섭취하세요",
                "근력 운동을 통한 근육량 증가에 집중하세요",
                "충분한 칼로리 섭취를 유지하세요",
                "스트레스 관리와 충분한 휴식"
            };
        }
    }
}
