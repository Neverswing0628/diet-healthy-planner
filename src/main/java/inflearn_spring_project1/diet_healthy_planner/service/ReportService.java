package inflearn_spring_project1.diet_healthy_planner.service;

import inflearn_spring_project1.diet_healthy_planner.dto.*;
import inflearn_spring_project1.diet_healthy_planner.mapper.MealRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 📊 리포트 서비스 - 캘린더 및 통계 기능
 */
@Service
public class ReportService {
    
    @Autowired
    private MealRecordMapper mealRecordMapper;
    
    @Autowired
    private MealRecordService mealRecordService;
    
    /**
     * 월간 캘린더 데이터 생성
     */
    public List<CalendarDay> getMonthlyCalendar(String sessionId, int year, int month, UserInputDTO userInfo) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        // 해당 월의 모든 식단 기록 조회
        List<MealRecord> monthlyRecords = mealRecordMapper.findByUserSessionAndDateRange(
            sessionId, startDate, endDate);
        
        // 날짜별 그룹핑
        Map<LocalDate, List<MealRecord>> recordsByDate = monthlyRecords.stream()
            .collect(Collectors.groupingBy(MealRecord::getRecordedDate));
        
        List<CalendarDay> calendarDays = new ArrayList<>();
        double targetCaloriesPerDay = userInfo != null ? userInfo.calculateTargetCalories() : 2000;
        
        // 월의 모든 날짜에 대해 CalendarDay 생성
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            CalendarDay calendarDay = new CalendarDay(date);
            calendarDay.setTargetCalories(targetCaloriesPerDay);
            
            List<MealRecord> dayRecords = recordsByDate.get(date);
            if (dayRecords != null && !dayRecords.isEmpty()) {
                calendarDay.setHasRecords(true);
                
                // 끼니별 분류
                Map<String, List<MealRecord>> mealsByType = dayRecords.stream()
                    .collect(Collectors.groupingBy(MealRecord::getMealType));
                
                // 끼니별 요약 정보 설정
                setMealSummary(calendarDay.getBreakfast(), mealsByType.get("BREAKFAST"));
                setMealSummary(calendarDay.getLunch(), mealsByType.get("LUNCH"));
                setMealSummary(calendarDay.getDinner(), mealsByType.get("DINNER"));
                
                // 일일 영양소 합계 계산
                double totalCalories = mealRecordService.calculateMealCalories(dayRecords);
                double totalProtein = mealRecordService.calculateMealProtein(dayRecords);
                double totalCarbs = mealRecordService.calculateMealCarbs(dayRecords);
                double totalFat = mealRecordService.calculateMealFat(dayRecords);
                
                calendarDay.setTotalCalories(totalCalories);
                calendarDay.setTotalProtein(totalProtein);
                calendarDay.setTotalCarbs(totalCarbs);
                calendarDay.setTotalFat(totalFat);
            }
            
            calendarDay.calculateAchievementRate();
            calendarDays.add(calendarDay);
        }
        
        return calendarDays;
    }
    
    /**
     * 특정 날짜의 상세 식단 정보 조회
     */
    public Map<String, Object> getDayDetails(String sessionId, LocalDate date, UserInputDTO userInfo) {
        // 해당 날짜의 식단 기록 조회
        List<MealRecord> breakfastRecords = mealRecordMapper.findByUserSessionAndDateAndMealType(sessionId, date, "BREAKFAST");
        List<MealRecord> lunchRecords = mealRecordMapper.findByUserSessionAndDateAndMealType(sessionId, date, "LUNCH");
        List<MealRecord> dinnerRecords = mealRecordMapper.findByUserSessionAndDateAndMealType(sessionId, date, "DINNER");
        
        // 목표 칼로리 계산
        double targetCalories = userInfo != null ? userInfo.calculateTargetCalories() : 2000;
        double breakfastTarget = targetCalories * 0.25;
        double lunchTarget = targetCalories * 0.40;
        double dinnerTarget = targetCalories * 0.35;
        
        // 현재 섭취 칼로리 계산
        double breakfastCalories = mealRecordService.calculateMealCalories(breakfastRecords);
        double lunchCalories = mealRecordService.calculateMealCalories(lunchRecords);
        double dinnerCalories = mealRecordService.calculateMealCalories(dinnerRecords);
        double totalCalories = breakfastCalories + lunchCalories + dinnerCalories;
        
        // 영양소 계산
        List<MealRecord> allRecords = new ArrayList<>();
        allRecords.addAll(breakfastRecords);
        allRecords.addAll(lunchRecords);
        allRecords.addAll(dinnerRecords);
        
        double totalProtein = mealRecordService.calculateMealProtein(allRecords);
        double totalCarbs = mealRecordService.calculateMealCarbs(allRecords);
        double totalFat = mealRecordService.calculateMealFat(allRecords);
        
        Map<String, Object> result = new HashMap<>();
        result.put("date", date.toString());
        result.put("totalTarget", Math.round(targetCalories));
        result.put("totalConsumed", Math.round(totalCalories));
        result.put("totalRemaining", Math.round(targetCalories - totalCalories));
        result.put("totalProtein", Math.round(totalProtein * 10.0) / 10.0);
        result.put("totalCarbs", Math.round(totalCarbs * 10.0) / 10.0);
        result.put("totalFat", Math.round(totalFat * 10.0) / 10.0);
        
        // 끼니별 정보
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
        
        result.put("meals", meals);
        return result;
    }
    
    /**
     * 주간 리포트 생성
     */
    public WeeklyReport getWeeklyReport(String sessionId, LocalDate startDate, UserInputDTO userInfo) {
        // 주 시작일(월요일)과 종료일(일요일) 계산
        LocalDate weekStart = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);
        
        WeeklyReport report = new WeeklyReport(weekStart, weekEnd);
        
        // 해당 주의 모든 식단 기록 조회
        List<MealRecord> weeklyRecords = mealRecordMapper.findByUserSessionAndDateRange(
            sessionId, weekStart, weekEnd);
        
        // 날짜별 그룹핑
        Map<LocalDate, List<MealRecord>> recordsByDate = weeklyRecords.stream()
            .collect(Collectors.groupingBy(MealRecord::getRecordedDate));
        
        double targetCaloriesPerDay = userInfo != null ? userInfo.calculateTargetCalories() : 2000;
        report.setTargetCaloriesPerDay(targetCaloriesPerDay);
        
        // 일별 데이터 생성
        List<CalendarDay> dailyData = new ArrayList<>();
        List<Double> dailyCalories = new ArrayList<>();
        List<String> dayLabels = new ArrayList<>();
        
        double totalCalories = 0;
        double totalProtein = 0;
        double totalCarbs = 0;
        double totalFat = 0;
        int daysWithRecords = 0;
        int daysUnder = 0, daysOn = 0, daysOver = 0;
        
        for (LocalDate date = weekStart; !date.isAfter(weekEnd); date = date.plusDays(1)) {
            CalendarDay calendarDay = new CalendarDay(date);
            calendarDay.setTargetCalories(targetCaloriesPerDay);
            
            List<MealRecord> dayRecords = recordsByDate.get(date);
            if (dayRecords != null && !dayRecords.isEmpty()) {
                calendarDay.setHasRecords(true);
                daysWithRecords++;
                
                double dayCalories = mealRecordService.calculateMealCalories(dayRecords);
                double dayProtein = mealRecordService.calculateMealProtein(dayRecords);
                double dayCarbs = mealRecordService.calculateMealCarbs(dayRecords);
                double dayFat = mealRecordService.calculateMealFat(dayRecords);
                
                calendarDay.setTotalCalories(dayCalories);
                calendarDay.setTotalProtein(dayProtein);
                calendarDay.setTotalCarbs(dayCarbs);
                calendarDay.setTotalFat(dayFat);
                
                totalCalories += dayCalories;
                totalProtein += dayProtein;
                totalCarbs += dayCarbs;
                totalFat += dayFat;
                
                dailyCalories.add(dayCalories);
                
                // 목표 달성 분석
                double achievementRate = (dayCalories / targetCaloriesPerDay) * 100;
                if (achievementRate < 80) daysUnder++;
                else if (achievementRate <= 120) daysOn++;
                else daysOver++;
            } else {
                dailyCalories.add(0.0);
            }
            
            calendarDay.calculateAchievementRate();
            dailyData.add(calendarDay);
            dayLabels.add(date.format(DateTimeFormatter.ofPattern("M/d")));
        }
        
        // 통계 계산
        report.setDailyData(dailyData);
        report.setDailyCalories(dailyCalories);
        report.setDayLabels(dayLabels);
        report.setTotalCalories(totalCalories);
        report.setDaysWithRecords(daysWithRecords);
        report.setDaysUnderTarget(daysUnder);
        report.setDaysOnTarget(daysOn);
        report.setDaysOverTarget(daysOver);
        
        if (daysWithRecords > 0) {
            report.setAvgCaloriesPerDay(totalCalories / daysWithRecords);
            report.setAvgProteinPerDay(totalProtein / daysWithRecords);
            report.setAvgCarbsPerDay(totalCarbs / daysWithRecords);
            report.setAvgFatPerDay(totalFat / daysWithRecords);
            
            double totalAchievementRate = (totalCalories / (targetCaloriesPerDay * daysWithRecords)) * 100;
            report.setAchievementRate(totalAchievementRate);
        }
        
        return report;
    }
    
    /**
     * 끼니 요약 정보 설정
     */
    private void setMealSummary(CalendarDay.MealSummary mealSummary, List<MealRecord> records) {
        if (records != null && !records.isEmpty()) {
            mealSummary.setFoodCount(records.size());
            mealSummary.setCalories(mealRecordService.calculateMealCalories(records));
        }
    }
}