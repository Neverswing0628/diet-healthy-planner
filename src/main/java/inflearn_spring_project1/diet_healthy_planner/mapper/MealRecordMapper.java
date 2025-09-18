package inflearn_spring_project1.diet_healthy_planner.mapper;

import inflearn_spring_project1.diet_healthy_planner.dto.MealRecord;
import inflearn_spring_project1.diet_healthy_planner.dto.CalendarDay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 🍽️ 식단 기록 데이터 접근을 위한 MyBatis 매퍼 (세션 기반)
 */
@Mapper
public interface MealRecordMapper {
    
    /**
     * 식단 기록 추가
     */
    int insertMealRecord(MealRecord mealRecord);
    
    /**
     * ID로 기록 조회
     */
    MealRecord findById(@Param("id") Long id);
    
    /**
     * 특정 날짜의 모든 식단 기록 조회 (세션 기반)
     */
    List<MealRecord> findByUserSessionAndDate(@Param("userSession") String userSession, 
                                            @Param("date") LocalDate date);
    
    /**
     * 특정 날짜, 특정 끼니의 식단 기록 조회
     */
    List<MealRecord> findByUserSessionAndDateAndMealType(@Param("userSession") String userSession, 
                                                       @Param("date") LocalDate date, 
                                                       @Param("mealType") String mealType);
    
    /**
     * 특정 기간의 식단 기록 조회
     */
    List<MealRecord> findByUserSessionAndDateRange(@Param("userSession") String userSession, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);
    
    /**
     * 식단 기록 수정
     */
    int updateMealRecord(MealRecord mealRecord);
    
    /**
     * 식단 기록 삭제
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 세션으로 기록 삭제 (보안을 위한 세션 검증 포함)
     */
    int deleteByIdAndUserSession(@Param("id") Long id, @Param("userSession") String userSession);
    
    /**
     * 일일 영양소 합계 조회
     */
    Map<String, Double> getDailyNutritionSummary(@Param("userSession") String userSession, 
                                               @Param("date") LocalDate date);
    
    /**
     * 오늘의 총 칼로리 조회
     */
    Double getTodayTotalCalories(@Param("userSession") String userSession, @Param("date") LocalDate date);
    
    /**
     * 끼니별 총 칼로리 조회
     */
    Double getMealTotalCalories(@Param("userSession") String userSession, 
                              @Param("date") LocalDate date, 
                              @Param("mealType") String mealType);
    
    // ===== 📅 캘린더 & 리포트용 핵심 메서드들 =====
    
    /**
     * 월간 일별 칼로리 통계 조회 (캘린더용)
     */
    List<CalendarDay> getMonthlyCalendarData(@Param("userSession") String userSession,
                                           @Param("year") int year,
                                           @Param("month") int month);
    
    /**
     * 특정 날짜의 상세 식단 기록 조회 (모달용)
     */
    List<MealRecord> getDayDetailRecords(@Param("userSession") String userSession,
                                       @Param("date") LocalDate date);
    
    // ===== 🚧 추후 구현 예정 메서드들 (현재 주석 처리) =====
    /*
    /**
     * 주간 영양소 평균 조회
     */
    /*
    Map<String, Double> getWeeklyNutritionAverage(@Param("userSession") String userSession, 
                                                @Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate);
    
    /**
     * 주간 영양소 통계 조회 (리포트용)
     */
    /*
    Map<String, Object> getWeeklyNutritionStats(@Param("userSession") String userSession,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);
    
    /**
     * 월간 평균 칼로리 조회
     */
    /*
    Double getMonthlyAverageCalories(@Param("userSession") String userSession,
                                   @Param("year") int year,
                                   @Param("month") int month);
    
    /**
     * 월간 총 식사 횟수 조회
     */
    /*
    Integer getMonthlyMealCount(@Param("userSession") String userSession,
                              @Param("year") int year,
                              @Param("month") int month);
    
    /**
     * 가장 많이 먹은 음식 TOP 5 (기간별)
     */
    /*
    List<Map<String, Object>> getTopFoodsByPeriod(@Param("userSession") String userSession,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate,
                                                 @Param("limit") int limit);
    
    /**
     * 끼니별 평균 칼로리 조회 (기간별)
     */
    /*
    List<Map<String, Object>> getMealTypeAverageCalories(@Param("userSession") String userSession,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);
    
    /**
     * 일별 칼로리 목표 달성률 조회 (기간별)
     */
    /*
    List<Map<String, Object>> getDailyCalorieAchievementRate(@Param("userSession") String userSession,
                                                            @Param("startDate") LocalDate startDate,
                                                            @Param("endDate") LocalDate endDate,
                                                            @Param("targetCalories") double targetCalories);
    
    /**
     * 영양소별 목표 달성 현황 조회
     */
    /*
    Map<String, Object> getNutrientAchievementStatus(@Param("userSession") String userSession,
                                                    @Param("date") LocalDate date,
                                                    @Param("targetCalories") double targetCalories,
                                                    @Param("targetProtein") double targetProtein,
                                                    @Param("targetCarbs") double targetCarbs,
                                                    @Param("targetFat") double targetFat);
    
    /**
     * 주간 체중 변화 추이용 데이터 (식단 기록 빈도)
     */
    /*
    List<Map<String, Object>> getWeeklyMealFrequency(@Param("userSession") String userSession,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);
    */
}
