package inflearn_spring_project1.diet_healthy_planner.service;

import inflearn_spring_project1.diet_healthy_planner.dto.MealRecord;
import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.dto.CalendarDay;
import inflearn_spring_project1.diet_healthy_planner.dto.WeeklyReport;
import inflearn_spring_project1.diet_healthy_planner.mapper.MealRecordMapper;
import inflearn_spring_project1.diet_healthy_planner.mapper.FoodMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * 🍽️ 식단 기록 관리 서비스 (캘린더 및 리포트 기능 포함)
 */
@Service
public class MealRecordService {
    
    @Autowired
    private MealRecordMapper mealRecordMapper;
    
    @Autowired
    private FoodMapper foodMapper;
    
    /**
     * 끼니에 음식 추가
     */
    public MealRecord addFoodToMeal(String userSession, Long foodId, String mealType, Double amount) {
        // 음식 정보 조회
        Food food = foodMapper.findById(foodId);
        if (food == null) {
            throw new IllegalArgumentException("존재하지 않는 음식입니다.");
        }
        
        // 유효한 끼니 타입인지 확인
        if (!isValidMealType(mealType)) {
            throw new IllegalArgumentException("올바르지 않은 끼니 타입입니다.");
        }
        
        // 섭취량 유효성 검사
        if (amount == null || amount <= 0 || amount > 1000) {
            throw new IllegalArgumentException("섭취량을 올바르게 입력해주세요 (1-1000g).");
        }
        
        // MealRecord 생성
        MealRecord mealRecord = new MealRecord();
        mealRecord.setUserSession(userSession);
        mealRecord.setFoodId(foodId);
        mealRecord.setMealType(mealType);
        mealRecord.setAmountFromDouble(amount);
        mealRecord.setRecordedDate(LocalDate.now());
        
        // DB에 저장
        mealRecordMapper.insertMealRecord(mealRecord);
        
        // 음식 정보와 함께 반환 (계산된 영양소 포함)
        mealRecord.setFood(food);
        mealRecord.setCalculatedCalories(calculateFoodCalories(food, amount));
        mealRecord.setCalculatedProtein(calculateFoodProtein(food, amount));
        mealRecord.setCalculatedCarbs(calculateFoodCarbs(food, amount));
        mealRecord.setCalculatedFat(calculateFoodFat(food, amount));
        
        return mealRecord;
    }
    
    /**
     * 특정 날짜의 특정 끼니 기록 조회
     */
    public List<MealRecord> getTodayMealsByType(String userSession, String mealType) {
        LocalDate today = LocalDate.now();
        List<MealRecord> records = mealRecordMapper.findByUserSessionAndDateAndMealType(
            userSession, today, mealType);
        
        // 각 기록에 계산된 영양소 정보 추가
        for (MealRecord record : records) {
            if (record.getFood() != null) {
                double amount = record.getAmountAsDouble();
                Food food = record.getFood();
                
                record.setCalculatedCalories(calculateFoodCalories(food, amount));
                record.setCalculatedProtein(calculateFoodProtein(food, amount));
                record.setCalculatedCarbs(calculateFoodCarbs(food, amount));
                record.setCalculatedFat(calculateFoodFat(food, amount));
            }
        }
        
        return records;
    }
    
    /**
     * 특정 날짜의 모든 식단 기록 조회
     */
    public List<MealRecord> getTodayMeals(String userSession) {
        LocalDate today = LocalDate.now();
        return getMealsByDate(userSession, today);
    }
    
    /**
     * 특정 날짜의 모든 식단 기록 조회 (날짜 지정)
     */
    public List<MealRecord> getMealsByDate(String userSession, LocalDate date) {
        List<MealRecord> records = mealRecordMapper.findByUserSessionAndDate(userSession, date);
        
        // 각 기록에 계산된 영양소 정보 추가
        for (MealRecord record : records) {
            if (record.getFood() != null) {
                double amount = record.getAmountAsDouble();
                Food food = record.getFood();
                
                record.setCalculatedCalories(calculateFoodCalories(food, amount));
                record.setCalculatedProtein(calculateFoodProtein(food, amount));
                record.setCalculatedCarbs(calculateFoodCarbs(food, amount));
                record.setCalculatedFat(calculateFoodFat(food, amount));
            }
        }
        
        return records;
    }
    
    /**
     * 식단에서 음식 삭제
     */
    public void removeFoodFromMeal(Long mealRecordId, String userSession) {
        // 본인의 기록인지 확인
        MealRecord record = mealRecordMapper.findById(mealRecordId);
        if (record == null) {
            throw new IllegalArgumentException("존재하지 않는 기록입니다.");
        }
        
        if (!record.getUserSession().equals(userSession)) {
            throw new IllegalArgumentException("본인의 기록만 삭제할 수 있습니다.");
        }
        
        mealRecordMapper.deleteById(mealRecordId);
    }
    
    // ===== 📅 캘린더 & 리포트 기능 =====
    
    /**
     * 월간 캘린더 데이터 조회
     */
    public List<CalendarDay> getMonthlyCalendarData(String userSession, int year, int month) {
        return mealRecordMapper.getMonthlyCalendarData(userSession, year, month);
    }
    
    /**
     * 특정 날짜의 상세 식단 기록 조회 (모달용)
     */
    public List<MealRecord> getDayDetailRecords(String userSession, LocalDate date) {
        return mealRecordMapper.getDayDetailRecords(userSession, date);
    }
    
    /**
     * 주간 리포트 생성 (임시 구현)
     */
    public WeeklyReport generateWeeklyReport(String userSession, LocalDate startDate, LocalDate endDate) {
        WeeklyReport report = new WeeklyReport();
        
        // 기본 정보 설정
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setWeekNumber(getWeekNumber(startDate));
        
        // 🚧 임시 구현 - 추후 실제 DB 쿼리로 대체 예정
        // 주간 영양소 통계 조회 (미구현으로 기본값 설정)
        report.setAvgCaloriesPerDay(1800.0);
        report.setMaxCaloriesPerDay(2200.0);
        report.setMinCaloriesPerDay(1400.0);
        report.setAvgProteinPerDay(80.0);
        report.setAvgCarbsPerDay(220.0);
        report.setAvgFatPerDay(60.0);
        report.setActiveDays(7);
        report.setTotalMeals(21);
        
        // 끼니별 평균 칼로리 (기본값)
        List<Map<String, Object>> mealTypeStats = new ArrayList<>();
        report.setMealTypeStats(mealTypeStats);
        
        // 상위 음식 TOP 5 (기본값)
        List<Map<String, Object>> topFoods = new ArrayList<>();
        report.setTopFoods(topFoods);
        
        // 목표 달성률 계산 (기본값)
        List<Map<String, Object>> achievementRates = new ArrayList<>();
        report.setDailyAchievementRates(achievementRates);
        
        // 주간 요약 계산
        calculateWeeklySummary(report);
        
        return report;
    }
    
    /**
     * 월간 평균 칼로리 조회 (임시 구현)
     */
    public Double getMonthlyAverageCalories(String userSession, int year, int month) {
        // 🚧 TODO: 실제 DB 쿼리 구현 예정
        // return mealRecordMapper.getMonthlyAverageCalories(userSession, year, month);
        return 1800.0; // 임시 기본값
    }
    
    /**
     * 월간 총 식사 횟수 조회 (임시 구현)
     */
    public Integer getMonthlyMealCount(String userSession, int year, int month) {
        // 🚧 TODO: 실제 DB 쿼리 구현 예정
        // return mealRecordMapper.getMonthlyMealCount(userSession, year, month);
        return 90; // 임시 기본값 (한 달 약 90끼)
    }
    
    /**
     * 영양소 목표 달성 현황 조회 (임시 구현)
     */
    public Map<String, Object> getNutrientAchievementStatus(String userSession, LocalDate date, 
                                                           double targetCalories, double targetProtein, 
                                                           double targetCarbs, double targetFat) {
        // 🚧 TODO: 실제 DB 쿼리 구현 예정
        // return mealRecordMapper.getNutrientAchievementStatus(userSession, date, targetCalories, targetProtein, targetCarbs, targetFat);
        
        Map<String, Object> status = new HashMap<>();
        status.put("calorieAchievement", 85.0);
        status.put("proteinAchievement", 90.0);
        status.put("carbsAchievement", 80.0);
        status.put("fatAchievement", 75.0);
        return status;
    }
    
    /**
     * 기간별 상위 음식 조회 (임시 구현)
     */
    public List<Map<String, Object>> getTopFoodsByPeriod(String userSession, LocalDate startDate, 
                                                        LocalDate endDate, int limit) {
        // 🚧 TODO: 실제 DB 쿼리 구현 예정
        // return mealRecordMapper.getTopFoodsByPeriod(userSession, startDate, endDate, limit);
        return new ArrayList<>(); // 임시 빈 리스트
    }
    
    /**
     * 일일 영양소 요약 조회
     */
    public Map<String, Double> getDailyNutritionSummary(String userSession, LocalDate date) {
        return mealRecordMapper.getDailyNutritionSummary(userSession, date);
    }
    
    /**
     * 주간 식사 빈도 데이터 조회 (임시 구현)
     */
    public List<Map<String, Object>> getWeeklyMealFrequency(String userSession, LocalDate startDate, LocalDate endDate) {
        // 🚧 TODO: 실제 DB 쿼리 구현 예정
        // return mealRecordMapper.getWeeklyMealFrequency(userSession, startDate, endDate);
        return new ArrayList<>(); // 임시 빈 리스트
    }
    
    /**
     * 끼니별 총 칼로리 계산
     */
    public double calculateMealCalories(List<MealRecord> mealRecords) {
        double totalCalories = 0.0;
        
        for (MealRecord record : mealRecords) {
            if (record.getFood() != null) {
                totalCalories += calculateFoodCalories(record.getFood(), record.getAmountAsDouble());
            }
        }
        
        return totalCalories;
    }
    
    /**
     * 끼니별 총 단백질 계산
     */
    public double calculateMealProtein(List<MealRecord> mealRecords) {
        double totalProtein = 0.0;
        
        for (MealRecord record : mealRecords) {
            if (record.getFood() != null) {
                totalProtein += calculateFoodProtein(record.getFood(), record.getAmountAsDouble());
            }
        }
        
        return totalProtein;
    }
    
    /**
     * 끼니별 총 탄수화물 계산
     */
    public double calculateMealCarbs(List<MealRecord> mealRecords) {
        double totalCarbs = 0.0;
        
        for (MealRecord record : mealRecords) {
            if (record.getFood() != null) {
                totalCarbs += calculateFoodCarbs(record.getFood(), record.getAmountAsDouble());
            }
        }
        
        return totalCarbs;
    }
    
    /**
     * 끼니별 총 지방 계산
     */
    public double calculateMealFat(List<MealRecord> mealRecords) {
        double totalFat = 0.0;
        
        for (MealRecord record : mealRecords) {
            if (record.getFood() != null) {
                totalFat += calculateFoodFat(record.getFood(), record.getAmountAsDouble());
            }
        }
        
        return totalFat;
    }
    
    // ===== Helper methods =====
    
    /**
     * 영양소 계산 - 칼로리
     */
    private double calculateFoodCalories(Food food, double amount) {
        if (food.getCaloriesPer100g() != null) {
            return food.getCaloriesPer100g().doubleValue() * (amount / 100.0);
        }
        return 0.0;
    }
    
    /**
     * 영양소 계산 - 단백질
     */
    private double calculateFoodProtein(Food food, double amount) {
        if (food.getProteinPer100g() != null) {
            return food.getProteinPer100g().doubleValue() * (amount / 100.0);
        }
        return 0.0;
    }
    
    /**
     * 영양소 계산 - 탄수화물
     */
    private double calculateFoodCarbs(Food food, double amount) {
        if (food.getCarbsPer100g() != null) {
            return food.getCarbsPer100g().doubleValue() * (amount / 100.0);
        }
        return 0.0;
    }
    
    /**
     * 영양소 계산 - 지방
     */
    private double calculateFoodFat(Food food, double amount) {
        if (food.getFatPer100g() != null) {
            return food.getFatPer100g().doubleValue() * (amount / 100.0);
        }
        return 0.0;
    }
    
    /**
     * 유효한 끼니 타입인지 확인
     */
    private boolean isValidMealType(String mealType) {
        return "BREAKFAST".equals(mealType) || 
               "LUNCH".equals(mealType) || 
               "DINNER".equals(mealType) || 
               "SNACK".equals(mealType);
    }
    
    /**
     * 주간 요약 계산
     */
    private void calculateWeeklySummary(WeeklyReport report) {
        // 목표 대비 달성률 계산
        if (report.getDailyAchievementRates() != null && !report.getDailyAchievementRates().isEmpty()) {
            double totalAchievementRate = 0.0;
            int goodDays = 0;
            int underDays = 0;
            int overDays = 0;
            
            for (Map<String, Object> dayData : report.getDailyAchievementRates()) {
                String status = (String) dayData.get("status");
                Double achievementRate = getDoubleValue(dayData.get("achievementRate"));
                
                totalAchievementRate += achievementRate;
                
                switch (status) {
                    case "GOOD": goodDays++; break;
                    case "UNDER": underDays++; break;
                    case "OVER": overDays++; break;
                }
            }
            
            report.setAvgAchievementRate(totalAchievementRate / report.getDailyAchievementRates().size());
            report.setGoodDays(goodDays);
            report.setUnderDays(underDays);
            report.setOverDays(overDays);
        } else {
            // 기본값 설정
            report.setAvgAchievementRate(85.0);
            report.setGoodDays(5);
            report.setUnderDays(1);
            report.setOverDays(1);
        }
        
        // 일일 평균 식사 횟수 계산
        if (report.getActiveDays() > 0) {
            report.setAvgMealsPerDay((double) report.getTotalMeals() / report.getActiveDays());
        }
    }
    
    /**
     * 주차 계산
     */
    private int getWeekNumber(LocalDate date) {
        LocalDate startOfYear = LocalDate.of(date.getYear(), 1, 1);
        return (int) Math.ceil((double) ChronoUnit.DAYS.between(startOfYear, date) / 7) + 1;
    }
    
    /**
     * Double 값 안전하게 추출
     */
    private Double getDoubleValue(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    /**
     * Integer 값 안전하게 추출
     */
    private Integer getIntegerValue(Object value) {
        if (value == null) return 0;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
