package inflearn_spring_project1.diet_healthy_planner.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 📊 주간 리포트 DTO
 */
public class WeeklyReport {
    
    private LocalDate startDate; // 주 시작일 (월요일)
    private LocalDate endDate;   // 주 종료일 (일요일)
    private int weekNumber;      // 주차
    
    // 📈 주간 통계
    private double avgCaloriesPerDay;
    private double totalCalories;
    private double targetCaloriesPerDay;
    private double avgProteinPerDay;
    private double avgCarbsPerDay;
    private double avgFatPerDay;
    
    // 📊 칼로리 통계
    private double maxCaloriesPerDay;
    private double minCaloriesPerDay;
    
    // 🎯 목표 달성 분석
    private int daysWithRecords; // 기록한 날 수 (activeDays)
    private int daysUnderTarget; // 목표 미달 일수 (underDays)
    private int daysOnTarget;    // 목표 달성 일수 (goodDays)
    private int daysOverTarget;  // 목표 초과 일수 (overDays)
    private double achievementRate; // 전체 달성률 (%)
    private double avgAchievementRate; // 평균 달성률
    
    // 🍽️ 식단 통계
    private int totalMeals; // 총 식사 수
    private double avgMealsPerDay; // 하루 평균 식사 수
    private List<Map<String, Object>> topFoods; // 상위 음식 목록
    private List<Map<String, Object>> mealTypeStats; // 끼니별 통계 (List 타입으로 수정)
    private List<Map<String, Object>> dailyAchievementRates; // 일별 달성률
    
    // 📅 일별 상세 데이터
    private List<CalendarDay> dailyData;
    
    // 📊 차트용 데이터
    private List<Double> dailyCalories; // 7일간 칼로리 (일-토)
    private List<String> dayLabels;     // 날짜 레이블
    
    public WeeklyReport() {}
    
    public WeeklyReport(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getter & Setter
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public int getWeekNumber() { return weekNumber; }
    public void setWeekNumber(int weekNumber) { this.weekNumber = weekNumber; }
    
    public double getAvgCaloriesPerDay() { return avgCaloriesPerDay; }
    public void setAvgCaloriesPerDay(double avgCaloriesPerDay) { this.avgCaloriesPerDay = avgCaloriesPerDay; }
    
    public double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }
    
    public double getTargetCaloriesPerDay() { return targetCaloriesPerDay; }
    public void setTargetCaloriesPerDay(double targetCaloriesPerDay) { this.targetCaloriesPerDay = targetCaloriesPerDay; }
    
    public double getAvgProteinPerDay() { return avgProteinPerDay; }
    public void setAvgProteinPerDay(double avgProteinPerDay) { this.avgProteinPerDay = avgProteinPerDay; }
    
    public double getAvgCarbsPerDay() { return avgCarbsPerDay; }
    public void setAvgCarbsPerDay(double avgCarbsPerDay) { this.avgCarbsPerDay = avgCarbsPerDay; }
    
    public double getAvgFatPerDay() { return avgFatPerDay; }
    public void setAvgFatPerDay(double avgFatPerDay) { this.avgFatPerDay = avgFatPerDay; }
    
    // 📊 칼로리 통계
    public double getMaxCaloriesPerDay() { return maxCaloriesPerDay; }
    public void setMaxCaloriesPerDay(double maxCaloriesPerDay) { this.maxCaloriesPerDay = maxCaloriesPerDay; }
    
    public double getMinCaloriesPerDay() { return minCaloriesPerDay; }
    public void setMinCaloriesPerDay(double minCaloriesPerDay) { this.minCaloriesPerDay = minCaloriesPerDay; }
    
    // 🎯 목표 달성 분석 - 기본 필드들
    public int getDaysWithRecords() { return daysWithRecords; }
    public void setDaysWithRecords(int daysWithRecords) { this.daysWithRecords = daysWithRecords; }
    
    public int getDaysUnderTarget() { return daysUnderTarget; }
    public void setDaysUnderTarget(int daysUnderTarget) { this.daysUnderTarget = daysUnderTarget; }
    
    public int getDaysOnTarget() { return daysOnTarget; }
    public void setDaysOnTarget(int daysOnTarget) { this.daysOnTarget = daysOnTarget; }
    
    public int getDaysOverTarget() { return daysOverTarget; }
    public void setDaysOverTarget(int daysOverTarget) { this.daysOverTarget = daysOverTarget; }
    
    // 🎯 목표 달성 분석 - 별칭 getter들
    public int getActiveDays() { return daysWithRecords; }
    public int getUnderDays() { return daysUnderTarget; }
    public int getGoodDays() { return daysOnTarget; }
    public int getOverDays() { return daysOverTarget; }
    
    // 🎯 목표 달성 분석 - 별칭 setter들 (MealRecordService에서 필요)
    public void setActiveDays(int activeDays) { this.daysWithRecords = activeDays; }
    public void setActiveDays(Integer activeDays) { this.daysWithRecords = activeDays != null ? activeDays : 0; }
    public void setUnderDays(int underDays) { this.daysUnderTarget = underDays; }
    public void setGoodDays(int goodDays) { this.daysOnTarget = goodDays; }
    public void setOverDays(int overDays) { this.daysOverTarget = overDays; }
    
    public double getAchievementRate() { return achievementRate; }
    public void setAchievementRate(double achievementRate) { this.achievementRate = achievementRate; }
    
    public double getAvgAchievementRate() { return avgAchievementRate; }
    public void setAvgAchievementRate(double avgAchievementRate) { this.avgAchievementRate = avgAchievementRate; }
    
    // 🍽️ 식단 통계
    public int getTotalMeals() { return totalMeals; }
    public void setTotalMeals(int totalMeals) { this.totalMeals = totalMeals; }
    
    public double getAvgMealsPerDay() { return avgMealsPerDay; }
    public void setAvgMealsPerDay(double avgMealsPerDay) { this.avgMealsPerDay = avgMealsPerDay; }
    
    public List<Map<String, Object>> getTopFoods() { return topFoods; }
    public void setTopFoods(List<Map<String, Object>> topFoods) { this.topFoods = topFoods; }
    
    public List<Map<String, Object>> getMealTypeStats() { return mealTypeStats; }
    public void setMealTypeStats(List<Map<String, Object>> mealTypeStats) { this.mealTypeStats = mealTypeStats; }
    
    // ReportController에서 호출하는 Map 타입용 호환성 메서드
    public void setMealTypeStats(Map<String, Integer> mealTypeStatsMap) {
        // Map을 List로 변환하는 로직은 필요시 구현
    }
    
    public List<Map<String, Object>> getDailyAchievementRates() { return dailyAchievementRates; }
    public void setDailyAchievementRates(List<Map<String, Object>> dailyAchievementRates) { 
        this.dailyAchievementRates = dailyAchievementRates; 
    }
    
    // 📅 일별 상세 데이터
    public List<CalendarDay> getDailyData() { return dailyData; }
    public void setDailyData(List<CalendarDay> dailyData) { this.dailyData = dailyData; }
    
    public List<Double> getDailyCalories() { return dailyCalories; }
    public void setDailyCalories(List<Double> dailyCalories) { this.dailyCalories = dailyCalories; }
    
    public List<String> getDayLabels() { return dayLabels; }
    public void setDayLabels(List<String> dayLabels) { this.dayLabels = dayLabels; }
}
