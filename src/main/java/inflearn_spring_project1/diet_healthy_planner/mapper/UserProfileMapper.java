package inflearn_spring_project1.diet_healthy_planner.mapper;

import inflearn_spring_project1.diet_healthy_planner.dto.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 사용자 프로필 데이터 접근을 위한 MyBatis 매퍼
 */
@Mapper
public interface UserProfileMapper {
    
    /**
     * 사용자 ID로 프로필 조회
     */
    UserProfile findByUserId(@Param("userId") Long userId);
    
    /**
     * 프로필 생성
     */
    int insertProfile(UserProfile profile);
    
    /**
     * 프로필 수정
     */
    int updateProfile(UserProfile profile);
    
    /**
     * 계산된 목표 값들 업데이트
     */
    int updateCalculatedGoals(@Param("userId") Long userId,
                             @Param("bmr") Double bmr,
                             @Param("tdee") Double tdee,
                             @Param("dailyCalorieGoal") Integer dailyCalorieGoal,
                             @Param("dailyProteinGoal") Double dailyProteinGoal,
                             @Param("dailyCarbsGoal") Double dailyCarbsGoal,
                             @Param("dailyFatGoal") Double dailyFatGoal);
}
