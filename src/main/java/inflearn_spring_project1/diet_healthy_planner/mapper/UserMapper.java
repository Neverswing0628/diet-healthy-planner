package inflearn_spring_project1.diet_healthy_planner.mapper;

import inflearn_spring_project1.diet_healthy_planner.dto.User;
import inflearn_spring_project1.diet_healthy_planner.dto.UserProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 사용자 데이터 접근을 위한 MyBatis 매퍼
 */
@Mapper
public interface UserMapper {
    
    /**
     * 이메일로 사용자 조회
     */
    User findByEmail(@Param("email") String email);
    
    /**
     * 사용자 생성
     */
    int insertUser(User user);
    
    /**
     * 사용자 정보 수정
     */
    int updateUser(User user);
    
    /**
     * ID로 사용자 조회
     */
    User findById(@Param("id") Long id);
    
    /**
     * 이메일 중복 확인
     */
    int countByEmail(@Param("email") String email);
}
