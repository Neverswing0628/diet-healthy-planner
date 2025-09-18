package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 음식 관련 API 컨트롤러
 */
@RestController
@RequestMapping("/api/foods")
@CrossOrigin(origins = "*") // 개발 단계용, 프로덕션에서는 제한 필요
public class FoodController {
    /**
     * 테스트용 음식 검색 API (하드코딩된 데이터)
     * 프론트엔드가 기대하는 형식으로 수정
     */
    @GetMapping("/test-search")
    public ResponseEntity<List<Map<String, Object>>> testSearch(
            @RequestParam(required = false) String keyword) {
        
        List<Map<String, Object>> testFoods = new ArrayList<>();
        
        // 테스트 데이터 - 더 많은 일반적인 음식 추가
        Map<String, Object> food1 = new HashMap<>();
        food1.put("id", 1L);
        food1.put("name", "닭가슴살");
        food1.put("calories", 165.0);
        food1.put("protein", 31.0);
        food1.put("carbs", 0.0);
        food1.put("fat", 3.6);
        food1.put("category", "육류");
        testFoods.add(food1);
        
        Map<String, Object> food2 = new HashMap<>();
        food2.put("id", 2L);
        food2.put("name", "계란");
        food2.put("calories", 155.0);
        food2.put("protein", 13.0);
        food2.put("carbs", 1.1);
        food2.put("fat", 11.0);
        food2.put("category", "난류");
        testFoods.add(food2);
        
        Map<String, Object> food3 = new HashMap<>();
        food3.put("id", 3L);
        food3.put("name", "현미밥");
        food3.put("calories", 111.0);
        food3.put("protein", 2.8);
        food3.put("carbs", 23.0);
        food3.put("fat", 0.9);
        food3.put("category", "곡류");
        testFoods.add(food3);
        
        Map<String, Object> food4 = new HashMap<>();
        food4.put("id", 4L);
        food4.put("name", "백미밥");
        food4.put("calories", 130.0);
        food4.put("protein", 2.7);
        food4.put("carbs", 28.1);
        food4.put("fat", 0.3);
        food4.put("category", "곡류");
        testFoods.add(food4);
        
        Map<String, Object> food5 = new HashMap<>();
        food5.put("id", 5L);
        food5.put("name", "브로콜리");
        food5.put("calories", 34.0);
        food5.put("protein", 2.8);
        food5.put("carbs", 7.0);
        food5.put("fat", 0.4);
        food5.put("category", "채소류");
        testFoods.add(food5);
        
        Map<String, Object> food6 = new HashMap<>();
        food6.put("id", 6L);
        food6.put("name", "시금치");
        food6.put("calories", 23.0);
        food6.put("protein", 2.9);
        food6.put("carbs", 3.6);
        food6.put("fat", 0.4);
        food6.put("category", "채소류");
        testFoods.add(food6);
        
        Map<String, Object> food7 = new HashMap<>();
        food7.put("id", 7L);
        food7.put("name", "바나나");
        food7.put("calories", 89.0);
        food7.put("protein", 1.1);
        food7.put("carbs", 22.8);
        food7.put("fat", 0.3);
        food7.put("category", "과일류");
        testFoods.add(food7);
        
        Map<String, Object> food8 = new HashMap<>();
        food8.put("id", 8L);
        food8.put("name", "사과");
        food8.put("calories", 52.0);
        food8.put("protein", 0.3);
        food8.put("carbs", 13.8);
        food8.put("fat", 0.2);
        food8.put("category", "과일류");
        testFoods.add(food8);
        
        Map<String, Object> food9 = new HashMap<>();
        food9.put("id", 9L);
        food9.put("name", "연어");
        food9.put("calories", 208.0);
        food9.put("protein", 25.4);
        food9.put("carbs", 0.0);
        food9.put("fat", 12.4);
        food9.put("category", "수산물");
        testFoods.add(food9);
        
        Map<String, Object> food10 = new HashMap<>();
        food10.put("id", 10L);
        food10.put("name", "참치캔");
        food10.put("calories", 132.0);
        food10.put("protein", 28.0);
        food10.put("carbs", 0.0);
        food10.put("fat", 1.3);
        food10.put("category", "수산물");
        testFoods.add(food10);
        
        Map<String, Object> food11 = new HashMap<>();
        food11.put("id", 11L);
        food11.put("name", "고구마");
        food11.put("calories", 86.0);
        food11.put("protein", 1.6);
        food11.put("carbs", 20.1);
        food11.put("fat", 0.1);
        food11.put("category", "채소류");
        testFoods.add(food11);
        
        Map<String, Object> food12 = new HashMap<>();
        food12.put("id", 12L);
        food12.put("name", "닭다리살");
        food12.put("calories", 209.0);
        food12.put("protein", 18.4);
        food12.put("carbs", 0.0);
        food12.put("fat", 15.5);
        food12.put("category", "육류");
        testFoods.add(food12);
        
        Map<String, Object> food13 = new HashMap<>();
        food13.put("id", 13L);
        food13.put("name", "두부");
        food13.put("calories", 76.0);
        food13.put("protein", 8.1);
        food13.put("carbs", 1.9);
        food13.put("fat", 4.8);
        food13.put("category", "콩류");
        testFoods.add(food13);
        
        Map<String, Object> food14 = new HashMap<>();
        food14.put("id", 14L);
        food14.put("name", "우유");
        food14.put("calories", 61.0);
        food14.put("protein", 3.2);
        food14.put("carbs", 4.8);
        food14.put("fat", 3.4);
        food14.put("category", "유제품");
        testFoods.add(food14);
        
        Map<String, Object> food15 = new HashMap<>();
        food15.put("id", 15L);
        food15.put("name", "그릭요거트");
        food15.put("calories", 59.0);
        food15.put("protein", 10.0);
        food15.put("carbs", 3.6);
        food15.put("fat", 0.4);
        food15.put("category", "유제품");
        testFoods.add(food15);
        
        // 키워드가 있으면 필터링 (더 정확한 검색)
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKeyword = keyword.trim().toLowerCase();
            testFoods = testFoods.stream()
                .filter(food -> {
                    String foodName = ((String) food.get("name")).toLowerCase();
                    String category = ((String) food.get("category")).toLowerCase();
                    return foodName.contains(searchKeyword) || category.contains(searchKeyword);
                })
                .collect(Collectors.toList());
        }
        
        return ResponseEntity.ok(testFoods);
    }
    
    /**
     * 데이터베이스 연결 테스트
     */
    @GetMapping("/db-test")
    public ResponseEntity<Map<String, Object>> dbTest() {
        try {
            List<String> categories = foodService.getAllCategories();
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("message", "데이터베이스 연결 성공");
            result.put("categoriesCount", categories.size());
            result.put("categories", categories);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", "데이터베이스 연결 실패: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }


    @Autowired
    private FoodService foodService;
    
    /**
     * 🔧 완전히 새로 작성된 음식 검색 API
     * GET /api/foods/search?keyword=닭가슴살&maxCalories=200&minProtein=15&page=0&size=20
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchFoods(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double maxCalories,
            @RequestParam(required = false) Double minProtein,
            @RequestParam(required = false) Double maxCarbs,
            @RequestParam(required = false) Double maxFat,
            @RequestParam(required = false) Double maxSugar,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            // 키워드 정리 (빈 문자열은 null로 처리)
            String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
            
            Map<String, Object> result;
            
            // 필터 조건이 하나라도 있으면 필터 검색 사용
            if (maxCalories != null || minProtein != null || maxCarbs != null || 
                maxFat != null || maxSugar != null) {
                // 필터 검색
                result = foodService.searchFoodsByFilters(cleanKeyword, maxCalories, minProtein, 
                                                        maxCarbs, maxFat, maxSugar, page, size);
            } else if (cleanKeyword != null) {
                // 키워드만으로 검색
                result = foodService.searchFoods(cleanKeyword, page, size);
            } else {
                // 키워드도 필터도 없음
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "검색어 또는 영양소 조건을 입력해주세요."));
            }
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "검색 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Food> getFoodDetails(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        Food food = foodService.getFoodDetails(id);
        if (food == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(food);
    }
    
    /**
     * 인기 음식 조회
     * GET /api/foods/popular?limit=10
     */
    @GetMapping("/popular")
    public ResponseEntity<List<Food>> getPopularFoods(
            @RequestParam(defaultValue = "10") int limit) {
        
        if (limit > 50) {
            limit = 50; // 최대 50개로 제한
        }
        
        List<Food> popularFoods = foodService.getPopularFoods(limit);
        return ResponseEntity.ok(popularFoods);
    }
    
    /**
     * 카테고리별 음식 조회
     * GET /api/foods/category/{categoryId}?page=0&size=20
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getFoodsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        if (categoryId == null || categoryId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        Map<String, Object> result = foodService.getFoodsByCategory(categoryId, page, size);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 모든 카테고리 조회
     * GET /api/foods/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = foodService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    /**
     * 영양소 계산 API
     * POST /api/foods/{id}/calculate
     * Body: {"amount": 150.0}
     */
    @PostMapping("/{id}/calculate")
    public ResponseEntity<Map<String, Object>> calculateNutrition(
            @PathVariable Long id,
            @RequestBody Map<String, Double> request) {
        
        Food food = foodService.getFoodDetails(id);
        if (food == null) {
            return ResponseEntity.notFound().build();
        }
        
        Double amount = request.get("amount");
        if (amount == null || amount <= 0) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "섭취량을 올바르게 입력해주세요."));
        }
        
        // 건강한 섭취량 범위 체크
        if (amount > 1000) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "섭취량이 너무 많습니다. 건강한 범위 내에서 입력해주세요."));
        }
        
        try {
            Map<String, Double> nutrition = foodService.calculateNutrition(food, amount);
            
            Map<String, Object> result = Map.of(
                "food", food,
                "amount", amount,
                "nutrition", nutrition
            );
            
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "계산 중 오류가 발생했습니다."));
        }
    }
}
