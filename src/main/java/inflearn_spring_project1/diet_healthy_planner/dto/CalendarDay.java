package inflearn_spring_project1.diet_healthy_planner.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * 📅 캘린더 하루 정보 DTO
 */
public class CalendarDay {
    
    private LocalDate date;
    private boolean hasRecords; // 식단 기록이 있는지 여부
    private double totalCalories; // 총 칼로리
    private double targetCalories; // 목표 칼로리
    private double totalProtein; // 총 단백질
    private double totalCarbs; // 총 탄수화물
    private double totalFat; // 총 지방
    
    // 끼니별 요약
    private MealSummary breakfast;
    private MealSummary lunch;
    private MealSummary dinner;
    
    // 목표 달성률 (0-100%)
    private double calorieAchievementRate;
    private String status; // "UNDER", "GOOD", "OVER"
    
    public CalendarDay() {}
    
    public CalendarDay(LocalDate date) {
        this.date = date;
        this.hasRecords = false;
        this.totalCalories = 0;
        this.targetCalories = 0;
        this.breakfast = new MealSummary();
        this.lunch = new MealSummary();
        this.dinner = new MealSummary();
    }
    
    // 캘린더 표시용 간단 정보
    public static class MealSummary {
        private int foodCount = 0; // 음식 개수
        private double calories = 0; // 칼로리
        
        public int getFoodCount() { return foodCount; }
        public void setFoodCount(int foodCount) { this.foodCount = foodCount; }
        
        public double getCalories() { return calories; }
        public void setCalories(double calories) { this.calories = calories; }
    }
    
    // 편의 메서드
    public void calculateAchievementRate() {
        if (targetCalories > 0) {
            this.calorieAchievementRate = (totalCalories / targetCalories) * 100;
            
            if (calorieAchievementRate < 80) {
                this.status = "UNDER";
            } else if (calorieAchievementRate <= 120) {
                this.status = "GOOD";
            } else {
                this.status = "OVER";
            }
        } else {
            this.calorieAchievementRate = 0;
            this.status = "UNKNOWN";
        }
    }
    
    // Getter & Setter
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public boolean isHasRecords() { return hasRecords; }
    public void setHasRecords(boolean hasRecords) { this.hasRecords = hasRecords; }
    
    public double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }
    
    public double getTargetCalories() { return targetCalories; }
    public void setTargetCalories(double targetCalories) { this.targetCalories = targetCalories; }
    
    public double getTotalProtein() { return totalProtein; }
    public void setTotalProtein(double totalProtein) { this.totalProtein = totalProtein; }
    
    public double getTotalCarbs() { return totalCarbs; }
    public void setTotalCarbs(double totalCarbs) { this.totalCarbs = totalCarbs; }
    
    public double getTotalFat() { return totalFat; }
    public void setTotalFat(double totalFat) { this.totalFat = totalFat; }
    
    public MealSummary getBreakfast() { return breakfast; }
    public void setBreakfast(MealSummary breakfast) { this.breakfast = breakfast; }
    
    public MealSummary getLunch() { return lunch; }
    public void setLunch(MealSummary lunch) { this.lunch = lunch; }
    
    public MealSummary getDinner() { return dinner; }
    public void setDinner(MealSummary dinner) { this.dinner = dinner; }
    
    public double getCalorieAchievementRate() { return calorieAchievementRate; }
    public void setCalorieAchievementRate(double calorieAchievementRate) { this.calorieAchievementRate = calorieAchievementRate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return "CalendarDay{" +
                "date=" + date +
                ", hasRecords=" + hasRecords +
                ", totalCalories=" + totalCalories +
                ", status='" + status + '\'' +
                '}';
    }
}