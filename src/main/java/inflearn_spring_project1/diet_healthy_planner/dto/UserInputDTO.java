package inflearn_spring_project1.diet_healthy_planner.dto;

import jakarta.validation.constraints.*;

/**
 * 사용자 기본 정보 입력 DTO (세션 전용)
 */
public class UserInputDTO {
    
    @NotNull(message = "성별을 선택해주세요")
    @Pattern(regexp = "^(MALE|FEMALE)$", message = "성별은 MALE 또는 FEMALE이어야 합니다")
    private String gender;
    
    @NotNull(message = "나이를 입력해주세요")
    @Min(value = 10, message = "나이는 10세 이상이어야 합니다")
    @Max(value = 120, message = "나이는 120세 이하여야 합니다")
    private Integer age;
    
    @NotNull(message = "키를 입력해주세요")
    @DecimalMin(value = "100.0", message = "키는 100cm 이상이어야 합니다")
    @DecimalMax(value = "250.0", message = "키는 250cm 이하여야 합니다")
    private Double height;
    
    @NotNull(message = "현재 체중을 입력해주세요")
    @DecimalMin(value = "30.0", message = "체중은 30kg 이상이어야 합니다")
    @DecimalMax(value = "300.0", message = "체중은 300kg 이하여야 합니다")
    private Double currentWeight;
    
    @NotNull(message = "목표 체중을 입력해주세요")
    @DecimalMin(value = "30.0", message = "목표 체중은 30kg 이상이어야 합니다")
    @DecimalMax(value = "300.0", message = "목표 체중은 300kg 이하여야 합니다")
    private Double targetWeight;
    
    @NotNull(message = "활동 수준을 선택해주세요")
    @Pattern(regexp = "^(SEDENTARY|LIGHT|MODERATE|ACTIVE|VERY_ACTIVE)$", 
             message = "활동 수준은 SEDENTARY, LIGHT, MODERATE, ACTIVE, VERY_ACTIVE 중 하나여야 합니다")
    private String activityLevel;
    
    // 기본 생성자
    public UserInputDTO() {}
    
    // 전체 생성자
    public UserInputDTO(String gender, Integer age, Double height, 
                       Double currentWeight, Double targetWeight, String activityLevel) {
        this.gender = gender;
        this.age = age;
        this.height = height;
        this.currentWeight = currentWeight;
        this.targetWeight = targetWeight;
        this.activityLevel = activityLevel;
    }
    
    // BMR 계산 (Mifflin-St Jeor Equation)
    public double calculateBMR() {
        double bmr;
        if ("MALE".equals(gender)) {
            bmr = 10 * currentWeight + 6.25 * height - 5 * age + 5;
        } else {
            bmr = 10 * currentWeight + 6.25 * height - 5 * age - 161;
        }
        return bmr;
    }
    
    // TDEE 계산 (Total Daily Energy Expenditure)
    public double calculateTDEE() {
        double bmr = calculateBMR();
        double activityMultiplier;
        
        switch (activityLevel) {
            case "SEDENTARY":
                activityMultiplier = 1.2;
                break;
            case "LIGHT":
                activityMultiplier = 1.375;
                break;
            case "MODERATE":
                activityMultiplier = 1.55;
                break;
            case "ACTIVE":
                activityMultiplier = 1.725;
                break;
            case "VERY_ACTIVE":
                activityMultiplier = 1.9;
                break;
            default:
                activityMultiplier = 1.2;
        }
        
        return bmr * activityMultiplier;
    }
    
    // 건강한 감량 목표 칼로리 계산
    public double calculateTargetCalories() {
        double tdee = calculateTDEE();
        double bmr = calculateBMR();
        double weightDiff = currentWeight - targetWeight;
        
        // 건강한 감량 속도: 주당 0.5-1kg (하루 250-500kcal 적자)
        double calorieDeficit;
        if (weightDiff > 0) { // 감량
            if (weightDiff <= 5) {
                calorieDeficit = 250; // 완만한 감량
            } else if (weightDiff <= 15) {
                calorieDeficit = 400; // 보통 감량
            } else {
                calorieDeficit = 500; // 적극적 감량
            }
        } else if (weightDiff < 0) { // 증량
            calorieDeficit = Math.abs(weightDiff) > 10 ? -400 : -300; // 증량은 보수적으로
        } else {
            calorieDeficit = 0; // 현재 체중 유지
        }
        
        double targetCalories = tdee - calorieDeficit;
        
        // BMR 이하로 내려가지 않도록 보호
        if (targetCalories < bmr) {
            targetCalories = bmr;
        }
        
        return targetCalories;
    }
    
    // BMI 계산
    public double calculateBMI() {
        double heightInMeters = height / 100.0;
        return currentWeight / (heightInMeters * heightInMeters);
    }
    
    // 목표 BMI 계산
    public double calculateTargetBMI() {
        double heightInMeters = height / 100.0;
        return targetWeight / (heightInMeters * heightInMeters);
    }
    
    // 건강한 체중 범위인지 확인
    public boolean isHealthyWeightGoal() {
        double targetBMI = calculateTargetBMI();
        double currentBMI = calculateBMI();
        double weightChangePercent = Math.abs(targetWeight - currentWeight) / currentWeight * 100;
        
        // BMI가 건강한 범위(18.5-25)이고, 체중 변화가 현재 체중의 20% 이하
        return targetBMI >= 18.5 && targetBMI <= 25.0 && weightChangePercent <= 20.0;
    }
    
    // Getters and Setters
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    
    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }
    
    public Double getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(Double currentWeight) { this.currentWeight = currentWeight; }
    
    public Double getTargetWeight() { return targetWeight; }
    public void setTargetWeight(Double targetWeight) { this.targetWeight = targetWeight; }
    
    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }
    
    @Override
    public String toString() {
        return "UserInputDTO{" +
                "gender='" + gender + '\'' +
                ", age=" + age +
                ", height=" + height +
                ", currentWeight=" + currentWeight +
                ", targetWeight=" + targetWeight +
                ", activityLevel='" + activityLevel + '\'' +
                ", BMI=" + String.format("%.1f", calculateBMI()) +
                ", targetBMI=" + String.format("%.1f", calculateTargetBMI()) +
                ", BMR=" + String.format("%.0f", calculateBMR()) +
                ", TDEE=" + String.format("%.0f", calculateTDEE()) +
                ", targetCalories=" + String.format("%.0f", calculateTargetCalories()) +
                '}';
    }
}
