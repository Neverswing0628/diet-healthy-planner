package inflearn_spring_project1.diet_healthy_planner.mapper;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 음식 데이터 접근을 위한 MyBatis 매퍼
 */
@Mapper
public interface FoodMapper {
    
    /**
     * 음식명으로 검색 (페이징 포함)
     * @param keyword 검색 키워드
     * @param offset 시작 위치
     * @param limit 조회 개수
     * @return 검색된 음식 목록
     */
    List<Food> searchFoodsByName(@Param("keyword") String keyword, 
                                @Param("offset") int offset, 
                                @Param("limit") int limit);
    
    /**
     * 검색 결과 총 개수
     * @param keyword 검색 키워드
     * @return 총 개수
     */
    int countSearchResults(@Param("keyword") String keyword);
    
    /**
     * 모든 음식 조회 (페이징 포함)
     * @param offset 시작 위치
     * @param limit 조회 개수
     * @return 음식 목록
     */
    List<Food> findAllFoods(@Param("offset") int offset, 
                           @Param("limit") int limit);
    
    /**
     * 모든 음식 조회 (페이징 없음) - CSV 로더용
     * @return 모든 음식 목록
     */
    List<Food> findAll();
    
    /**
     * 모든 음식 총 개수
     * @return 총 개수
     */
    int countAllFoods();
    
    /**
     * 필터 조건으로 음식 검색
     * @param keyword 검색 키워드 (선택적)
     * @param maxCalories 최대 칼로리
     * @param minProtein 최소 단백질
     * @param maxCarbs 최대 탄수화물
     * @param maxFat 최대 지방
     * @param maxSugar 최대 당분
     * @param offset 시작 위치
     * @param limit 조회 개수
     * @return 필터링된 음식 목록
     */
    List<Food> searchFoodsByFilters(@Param("keyword") String keyword,
                                   @Param("maxCalories") Double maxCalories,
                                   @Param("minProtein") Double minProtein,
                                   @Param("maxCarbs") Double maxCarbs,
                                   @Param("maxFat") Double maxFat,
                                   @Param("maxSugar") Double maxSugar,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);
    
    /**
     * 필터된 검색 결과 총 개수
     * @param keyword 검색 키워드 (선택적)
     * @param maxCalories 최대 칼로리
     * @param minProtein 최소 단백질
     * @param maxCarbs 최대 탄수화물
     * @param maxFat 최대 지방
     * @param maxSugar 최대 당분
     * @return 총 개수
     */
    int countFilteredResults(@Param("keyword") String keyword,
                           @Param("maxCalories") Double maxCalories,
                           @Param("minProtein") Double minProtein,
                           @Param("maxCarbs") Double maxCarbs,
                           @Param("maxFat") Double maxFat,
                           @Param("maxSugar") Double maxSugar);
    
    /**
     * ID로 음식 조회
     * @param id 음식 ID
     * @return 음식 정보
     */
    Food findById(@Param("id") Long id);
    
    /**
     * 음식 추가 - CSV 로더용
     * @param food 추가할 음식 정보
     * @return 영향받은 행 수
     */
    int insert(Food food);
    
    /**
     * 카테고리별 음식 조회
     * @param categoryId 카테고리 ID
     * @param offset 시작 위치
     * @param limit 조회 개수
     * @return 음식 목록
     */
    List<Food> findByCategory(@Param("categoryId") Long categoryId,
                             @Param("offset") int offset,
                             @Param("limit") int limit);
    
    /**
     * 인기 음식 조회 (사용자들이 많이 기록한 음식)
     * @param limit 조회 개수
     * @return 인기 음식 목록
     */
    List<Food> findPopularFoods(@Param("limit") int limit);
    
    /**
     * 모든 음식 카테고리 조회
     * @return 카테고리 목록
     */
    List<String> findAllCategories();
}
