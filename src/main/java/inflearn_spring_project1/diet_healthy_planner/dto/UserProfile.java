package inflearn_spring_project1.diet_healthy_planner.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 사용자 프로필 DTO
 * 건강한 다이어트 목표 설정을 위한 계산 로직 포함
 */
public class UserProfile {
    
    private Long id;
    private Long userId;
    
    // 신체 정보
    private BigDecimal height; // cm
    private BigDecimal currentWeight; // kg
    private BigDecimal targetWeight; // kg
    private String activityLevel; // sedentary, light, moderate, active, very_active
    private String goalType; // lose, maintain, gain, muscle
    
    // 자동 계산 값들
    private BigDecimal bmr; // 기초대사율
    private BigDecimal tdee; // 총 일일 에너지 소비량
    private Integer dailyCalorieGoal;
    private BigDecimal dailyProteinGoal;
    private BigDecimal dailyCarbsGoal;
    private BigDecimal dailyFatGoal;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 조인된 사용자 정보
    private String userName;
    private String userGender;
    private Integer userAge;
    
    public UserProfile() {}
    
    /**
     * BMI 계산 (체질량지수)
     */
    public double calculateBMI() {
        if (height != null && currentWeight != null && height.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal heightInMeters = height.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            return currentWeight.divide(heightInMeters.multiply(heightInMeters), 1, RoundingMode.HALF_UP).doubleValue();
        }
        return 0.0;
    }
    
    /**
     * 기초대사율(BMR) 계산 - Harris-Benedict 공식 사용
     * 건강한 최소 칼로리 기준 제공
     */
    public double calculateBMR() {
        if (currentWeight == null || height == null || userAge == null) {
            return 0.0;
        }
        
        double weight = currentWeight.doubleValue();
        double heightCm = height.doubleValue();
        int age = userAge;
        
        if ("male".equals(userGender)) {
            return 88.362 + (13.397 * weight) + (4.799 * heightCm) - (5.677 * age);
        } else {
            return 447.593 + (9.247 * weight) + (3.098 * heightCm) - (4.330 * age);
        }
    }
    
    /**
     * 총 일일 에너지 소비량(TDEE) 계산
     */
    public double calculateTDEE() {
        double bmr = calculateBMR();
        if (bmr == 0.0) return 0.0;
        
        double activityMultiplier = switch (activityLevel != null ? activityLevel : "moderate") {
            case "sedentary" -> 1.2;
            case "light" -> 1.375;
            case "moderate" -> 1.55;
            case "active" -> 1.725;
            case "very_active" -> 1.9;
            default -> 1.55;
        };
        
        return bmr * activityMultiplier;
    }
    
    /**
     * 건강한 일일 칼로리 목표 계산
     * 극단적인 칼로리 제한 방지 로직 포함
     */
    public int calculateDailyCalorieGoal() {
        double tdee = calculateTDEE();
        if (tdee == 0.0) return 2000; // 기본값
        
        double bmr = calculateBMR();
        
        return switch (goalType != null ? goalType : "maintain") {
            case "lose" -> {
                // 체중 감량: TDEE에서 500kcal 차감, 단 BMR 이하로는 내려가지 않음
                double targetCalories = tdee - 500;
                yield Math.max((int) targetCalories, (int) bmr); // BMR 이하로 내려가지 않음
            }
            case "gain" -> (int) (tdee + 300); // 체중 증가: 300kcal 추가
            case "muscle" -> (int) (tdee + 200); // 근육 증가: 200kcal 추가
            default -> (int) tdee; // 유지
        };
    }
    
    /**
     * 일일 단백질 목표 계산 (체중 1kg당 1.2-2.0g)
     */
    public double calculateDailyProteinGoal() {
        if (currentWeight == null) return 0.0;
        
        double weight = currentWeight.doubleValue();
        return switch (goalType != null ? goalType : "maintain") {
            case "muscle" -> weight * 2.0; // 근육 증가 시 높은 단백질
            case "lose" -> weight * 1.6; // 체중 감량 시 근육 손실 방지
            default -> weight * 1.2; // 일반적인 경우
        };
    }
    
    /**
     * 일일 탄수화물 목표 계산 (총 칼로리의 45-65%)
     */
    public double calculateDailyCarbsGoal() {
        int calories = calculateDailyCalorieGoal();
        return (calories * 0.5) / 4; // 칼로리의 50%를 탄수화물로, 1g = 4kcal
    }
    
    /**
     * 일일 지방 목표 계산 (총 칼로리의 20-35%)
     */
    public double calculateDailyFatGoal() {
        int calories = calculateDailyCalorieGoal();
        return (calories * 0.25) / 9; // 칼로리의 25%를 지방으로, 1g = 9kcal
    }
    
    // Getter & Setter 메서드들
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }
    
    public BigDecimal getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(BigDecimal currentWeight) { this.currentWeight = currentWeight; }
    
    public BigDecimal getTargetWeight() { return targetWeight; }
    public void setTargetWeight(BigDecimal targetWeight) { this.targetWeight = targetWeight; }
    
    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }
    
    public String getGoalType() { return goalType; }
    public void setGoalType(String goalType) { this.goalType = goalType; }
    
    public BigDecimal getBmr() { return bmr; }
    public void setBmr(BigDecimal bmr) { this.bmr = bmr; }
    
    public BigDecimal getTdee() { return tdee; }
    public void setTdee(BigDecimal tdee) { this.tdee = tdee; }
    
    public Integer getDailyCalorieGoal() { return dailyCalorieGoal; }
    public void setDailyCalorieGoal(Integer dailyCalorieGoal) { this.dailyCalorieGoal = dailyCalorieGoal; }
    
    public BigDecimal getDailyProteinGoal() { return dailyProteinGoal; }
    public void setDailyProteinGoal(BigDecimal dailyProteinGoal) { this.dailyProteinGoal = dailyProteinGoal; }
    
    public BigDecimal getDailyCarbsGoal() { return dailyCarbsGoal; }
    public void setDailyCarbsGoal(BigDecimal dailyCarbsGoal) { this.dailyCarbsGoal = dailyCarbsGoal; }
    
    public BigDecimal getDailyFatGoal() { return dailyFatGoal; }
    public void setDailyFatGoal(BigDecimal dailyFatGoal) { this.dailyFatGoal = dailyFatGoal; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    
    public String getUserGender() { return userGender; }
    public void setUserGender(String userGender) { this.userGender = userGender; }
    
    public Integer getUserAge() { return userAge; }
    public void setUserAge(Integer userAge) { this.userAge = userAge; }
}
