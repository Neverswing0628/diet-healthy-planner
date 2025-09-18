package inflearn_spring_project1.diet_healthy_planner.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * 🍽️ 식단 기록 DTO - 식단 관리 기능용 (캘린더 및 리포트 기능 포함)
 */
public class MealRecord {
    
    private Long id;
    private String userSession; // 세션 ID로 사용자 구분
    private Long foodId;
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    private BigDecimal amount; // 섭취량 (g)
    private LocalDate recordedDate;
    private LocalTime recordedTime;
    private String notes;
    
    // 🔗 조인된 음식 정보
    private Food food;
    private String foodName;
    private String categoryName;
    
    // 📊 계산된 영양소 정보 (실제 섭취량 기준) - 서비스에서 계산
    private Double calculatedCalories;
    private Double calculatedProtein;
    private Double calculatedCarbs;
    private Double calculatedFat;
    private Double calculatedSugar;
    private Double calculatedFiber;
    
    // 📊 XML 매핑용 계산된 영양소 필드들 (DB 쿼리에서 직접 계산된 값)
    private Double totalCalories;
    private Double totalProtein;
    private Double totalCarbs;
    private Double totalFat;
    private Double totalSugar;
    private Double totalFiber;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public MealRecord() {}
    
    // 🔧 편의 메서드들
    public double getAmountAsDouble() {
        return amount != null ? amount.doubleValue() : 0.0;
    }
    
    public void setAmountFromDouble(double amount) {
        this.amount = BigDecimal.valueOf(amount);
    }
    
    public void setAmountFromDouble(Double amount) {
        this.amount = amount != null ? BigDecimal.valueOf(amount) : null;
    }
    
    // 끼니 타입 한글 변환
    public String getMealTypeKorean() {
        switch (mealType) {
            case "BREAKFAST": return "아침";
            case "LUNCH": return "점심";
            case "DINNER": return "저녁";
            case "SNACK": return "간식";
            default: return mealType;
        }
    }
    
    // 총 영양소 값 우선 반환 (XML에서 계산된 값이 있으면 우선, 없으면 서비스에서 계산된 값)
    public Double getFinalCalories() {
        return totalCalories != null ? totalCalories : calculatedCalories;
    }
    
    public Double getFinalProtein() {
        return totalProtein != null ? totalProtein : calculatedProtein;
    }
    
    public Double getFinalCarbs() {
        return totalCarbs != null ? totalCarbs : calculatedCarbs;
    }
    
    public Double getFinalFat() {
        return totalFat != null ? totalFat : calculatedFat;
    }
    
    // Getter & Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUserSession() { return userSession; }
    public void setUserSession(String userSession) { this.userSession = userSession; }
    
    public Long getFoodId() { return foodId; }
    public void setFoodId(Long foodId) { this.foodId = foodId; }
    
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    
    // amount 관련 메서드들
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public Double getAmountDouble() { 
        return amount != null ? amount.doubleValue() : null; 
    }
    public void setAmountDouble(Double amount) { 
        this.amount = amount != null ? BigDecimal.valueOf(amount) : null; 
    }
    
    public LocalDate getRecordedDate() { return recordedDate; }
    public void setRecordedDate(LocalDate recordedDate) { this.recordedDate = recordedDate; }
    
    public LocalTime getRecordedTime() { return recordedTime; }
    public void setRecordedTime(LocalTime recordedTime) { this.recordedTime = recordedTime; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    // 🔗 조인된 정보
    public Food getFood() { return food; }
    public void setFood(Food food) { 
        this.food = food;
        if (food != null) {
            this.foodName = food.getName();
            this.categoryName = food.getCategoryName();
        }
    }
    
    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    // 📊 서비스에서 계산된 영양소 (기존)
    public Double getCalculatedCalories() { return calculatedCalories; }
    public void setCalculatedCalories(Double calculatedCalories) { this.calculatedCalories = calculatedCalories; }
    
    public Double getCalculatedProtein() { return calculatedProtein; }
    public void setCalculatedProtein(Double calculatedProtein) { this.calculatedProtein = calculatedProtein; }
    
    public Double getCalculatedCarbs() { return calculatedCarbs; }
    public void setCalculatedCarbs(Double calculatedCarbs) { this.calculatedCarbs = calculatedCarbs; }
    
    public Double getCalculatedFat() { return calculatedFat; }
    public void setCalculatedFat(Double calculatedFat) { this.calculatedFat = calculatedFat; }
    
    public Double getCalculatedSugar() { return calculatedSugar; }
    public void setCalculatedSugar(Double calculatedSugar) { this.calculatedSugar = calculatedSugar; }
    
    public Double getCalculatedFiber() { return calculatedFiber; }
    public void setCalculatedFiber(Double calculatedFiber) { this.calculatedFiber = calculatedFiber; }
    
    // 📊 XML 매핑용 총 영양소 (새로 추가)
    public Double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(Double totalCalories) { this.totalCalories = totalCalories; }
    
    public Double getTotalProtein() { return totalProtein; }
    public void setTotalProtein(Double totalProtein) { this.totalProtein = totalProtein; }
    
    public Double getTotalCarbs() { return totalCarbs; }
    public void setTotalCarbs(Double totalCarbs) { this.totalCarbs = totalCarbs; }
    
    public Double getTotalFat() { return totalFat; }
    public void setTotalFat(Double totalFat) { this.totalFat = totalFat; }
    
    public Double getTotalSugar() { return totalSugar; }
    public void setTotalSugar(Double totalSugar) { this.totalSugar = totalSugar; }
    
    public Double getTotalFiber() { return totalFiber; }
    public void setTotalFiber(Double totalFiber) { this.totalFiber = totalFiber; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    @Override
    public String toString() {
        return "MealRecord{" +
                "id=" + id +
                ", userSession='" + userSession + '\'' +
                ", foodName='" + foodName + '\'' +
                ", mealType='" + mealType + '\'' +
                ", amount=" + amount +
                ", totalCalories=" + totalCalories +
                ", recordedDate=" + recordedDate +
                '}';
    }
}
