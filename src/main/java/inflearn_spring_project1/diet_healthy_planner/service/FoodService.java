package inflearn_spring_project1.diet_healthy_planner.service;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.mapper.FoodMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 음식 관련 비즈니스 로직을 처리하는 서비스
 */
@Service
public class FoodService {
    
    @Autowired
    private FoodMapper foodMapper;
    
    /**
     * 음식 검색 (페이징 포함)
     * 키워드가 없어도 모든 음식을 검색할 수 있도록 수정
     */
    public Map<String, Object> searchFoods(String keyword, int page, int size) {
        // 검색어 정제 - 키워드가 null이거나 빈 문자열일 때도 처리
        String cleanKeyword = (keyword != null) ? keyword.trim() : "";
        int offset = page * size;
        
        // 검색 실행 - 키워드가 빈 문자열이어도 모든 음식 검색
        List<Food> foods;
        int totalCount;
        
        if (cleanKeyword.isEmpty()) {
            // 키워드가 없으면 모든 음식 조회
            foods = foodMapper.findAllFoods(offset, size);
            totalCount = foodMapper.countAllFoods();
        } else {
            // 키워드가 있으면 이름으로 검색
            foods = foodMapper.searchFoodsByName(cleanKeyword, offset, size);
            totalCount = foodMapper.countSearchResults(cleanKeyword);
        }
        
        // 결과 구성
        Map<String, Object> result = new HashMap<>();
        result.put("foods", foods);
        result.put("totalCount", totalCount);
        result.put("currentPage", page);
        result.put("totalPages", (int) Math.ceil((double) totalCount / size));
        result.put("hasNext", (page + 1) * size < totalCount);
        result.put("hasPrevious", page > 0);
        
        return result;
    }
    
    /**
     * 필터 조건으로 음식 검색
     */
    public Map<String, Object> searchFoodsByFilters(String keyword, Double maxCalories, Double minProtein, 
                                                   Double maxCarbs, Double maxFat, Double maxSugar, 
                                                   int page, int size) {
        int offset = page * size;
        
        // 검색어 정제
        String cleanKeyword = (keyword != null) ? keyword.trim() : "";
        
        // 필터 검색 실행
        List<Food> foods = foodMapper.searchFoodsByFilters(cleanKeyword, maxCalories, minProtein, 
                                                          maxCarbs, maxFat, maxSugar, offset, size);
        int totalCount = foodMapper.countFilteredResults(cleanKeyword, maxCalories, minProtein, 
                                                        maxCarbs, maxFat, maxSugar);
        
        // 결과 구성
        Map<String, Object> result = new HashMap<>();
        result.put("foods", foods);
        result.put("totalCount", totalCount);
        result.put("currentPage", page);
        result.put("totalPages", (int) Math.ceil((double) totalCount / size));
        result.put("hasNext", (page + 1) * size < totalCount);
        result.put("hasPrevious", page > 0);
        
        return result;
    }
    
    /**
     * 음식 상세 조회
     */
    public Food getFoodDetails(Long foodId) {
        if (foodId == null || foodId <= 0) {
            return null;
        }
        return foodMapper.findById(foodId);
    }
    
    /**
     * 카테고리별 음식 조회
     */
    public Map<String, Object> getFoodsByCategory(Long categoryId, int page, int size) {
        int offset = page * size;
        List<Food> foods = foodMapper.findByCategory(categoryId, offset, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("foods", foods);
        result.put("currentPage", page);
        
        return result;
    }
    
    /**
     * 인기 음식 조회
     */
    public List<Food> getPopularFoods(int limit) {
        return foodMapper.findPopularFoods(Math.min(limit, 50)); // 최대 50개로 제한
    }
    
    /**
     * 모든 카테고리 조회
     */
    public List<String> getAllCategories() {
        return foodMapper.findAllCategories();
    }
    
    /**
     * 특정 섭취량에 대한 영양소 계산 - 실제 존재하는 필드만 사용
     * 건강한 섭취량 범위 체크 포함
     */
    public Map<String, Double> calculateNutrition(Food food, double amount) {
        Map<String, Double> nutrition = new HashMap<>();
        
        if (food == null || amount <= 0) {
            return nutrition;
        }
        
        // 섭취량이 과도하지 않은지 체크 (일반적으로 1000g 이상은 비현실적)
        if (amount > 1000) {
            throw new IllegalArgumentException("섭취량이 너무 많습니다. 건강한 범위 내에서 입력해주세요.");
        }
        
        double ratio = amount / 100.0; // 100g 기준으로 비율 계산
        
        // 🔧 실제 존재하는 필드들만 계산
        nutrition.put("calories", food.getCaloriesPer100g() != null ? 
            food.getCaloriesPer100g().doubleValue() * ratio : 0.0);
        nutrition.put("protein", food.getProteinPer100g() != null ? 
            food.getProteinPer100g().doubleValue() * ratio : 0.0);
        nutrition.put("carbs", food.getCarbsPer100g() != null ? 
            food.getCarbsPer100g().doubleValue() * ratio : 0.0);
        nutrition.put("fat", food.getFatPer100g() != null ? 
            food.getFatPer100g().doubleValue() * ratio : 0.0);
        nutrition.put("sugar", food.getSugarPer100g() != null ? 
            food.getSugarPer100g().doubleValue() * ratio : 0.0);
        nutrition.put("fiber", food.getFiberPer100g() != null ? 
            food.getFiberPer100g().doubleValue() * ratio : 0.0);
        
        return nutrition;
    }
}
