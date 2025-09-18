package inflearn_spring_project1.diet_healthy_planner.controller;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.mapper.FoodMapper;
import inflearn_spring_project1.diet_healthy_planner.service.FoodDataLoaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 시스템 디버깅 및 상태 확인용 컨트롤러 (개선된 버전)
 */
@RestController
@RequestMapping("/debug")
@CrossOrigin(origins = "*")
public class SystemDebugController {
    
    @Autowired
    private FoodMapper foodMapper;
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private FoodDataLoaderService foodDataLoaderService;

    /**
     * 🔍 전체 시스템 상태 확인
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // 데이터베이스 연결 확인
            try (Connection conn = dataSource.getConnection()) {
                status.put("database_connected", true);
                status.put("database_url", conn.getMetaData().getURL());
            }
            
            // 음식 데이터 통계
            int totalFoods = foodMapper.countAllFoods();
            status.put("total_foods", totalFoods);
            status.put("csv_loaded", totalFoods > 100);
            
            // 카테고리 정보
            try {
                List<String> categories = foodMapper.findAllCategories();
                status.put("categories", categories);
                status.put("category_count", categories.size());
            } catch (Exception e) {
                status.put("categories_error", e.getMessage());
            }
            
            // 검색 테스트
            List<Food> chickenTest = foodMapper.searchFoodsByName("치킨", 0, 5);
            List<Food> ramenTest = foodMapper.searchFoodsByName("라면", 0, 5);
            
            status.put("chicken_search_results", chickenTest.size());
            status.put("ramen_search_results", ramenTest.size());
            
            // 테이블 정보 확인
            Map<String, Integer> tableCounts = new HashMap<>();
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                
                String[] tables = {"foods", "food_categories", "meal_records"};
                for (String table : tables) {
                    try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM " + table)) {
                        if (rs.next()) {
                            tableCounts.put(table, rs.getInt("cnt"));
                        }
                    } catch (Exception e) {
                        tableCounts.put(table + "_error", -1);
                    }
                }
            }
            status.put("table_counts", tableCounts);
            
            status.put("status", "OK");
            status.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            status.put("status", "ERROR");
            status.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(status);
    }
    
    /**
     * 🍗 치킨 관련 음식 검색 테스트
     */
    @GetMapping("/search/chicken")
    public ResponseEntity<Map<String, Object>> searchChicken() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Food> foods = foodMapper.searchFoodsByName("치킨", 0, 20);
            result.put("search_term", "치킨");
            result.put("result_count", foods.size());
            result.put("foods", foods);
            
            // 상세 정보 추가
            result.put("sample_foods", foods.stream()
                .limit(5)
                .map(food -> Map.of(
                    "name", food.getName(),
                    "calories", food.getCaloriesPer100g() != null ? food.getCaloriesPer100g().toString() : "N/A",
                    "protein", food.getProteinPer100g() != null ? food.getProteinPer100g().toString() : "N/A"
                ))
                .toList());
                
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 🍜 라면 관련 음식 검색 테스트
     */
    @GetMapping("/search/ramen")
    public ResponseEntity<Map<String, Object>> searchRamen() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Food> foods = foodMapper.searchFoodsByName("라면", 0, 20);
            result.put("search_term", "라면");
            result.put("result_count", foods.size());
            result.put("foods", foods);
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 🔄 CSV 데이터 강제 리로드
     */
    @PostMapping("/reload-csv")
    public ResponseEntity<Map<String, Object>> reloadCSV() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            int beforeCount = foodMapper.countAllFoods();
            result.put("before_count", beforeCount);
            
            // CSV 로더 강제 실행
            foodDataLoaderService.run();
            
            int afterCount = foodMapper.countAllFoods();
            result.put("after_count", afterCount);
            result.put("loaded_count", afterCount - beforeCount);
            result.put("status", "SUCCESS");
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 🗄️ 데이터베이스 테이블 정보
     */
    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> getTableInfo() {
        Map<String, Object> result = new HashMap<>();
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 테이블 스키마 정보
            String[] tables = {"foods", "food_categories", "meal_records"};
            for (String tableName : tables) {
                Map<String, Object> tableInfo = new HashMap<>();
                
                // 테이블 존재 확인 및 카운트
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM " + tableName)) {
                    if (rs.next()) {
                        tableInfo.put("row_count", rs.getInt("cnt"));
                        tableInfo.put("exists", true);
                    }
                } catch (Exception e) {
                    tableInfo.put("exists", false);
                    tableInfo.put("error", e.getMessage());
                }
                
                // 컬럼 정보
                try (ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM " + tableName)) {
                    java.util.List<Map<String, String>> columns = new java.util.ArrayList<>();
                    while (rs.next()) {
                        Map<String, String> column = new HashMap<>();
                        column.put("name", rs.getString("FIELD"));
                        column.put("type", rs.getString("TYPE"));
                        columns.add(column);
                    }
                    tableInfo.put("columns", columns);
                } catch (Exception e) {
                    tableInfo.put("columns_error", e.getMessage());
                }
                
                result.put(tableName, tableInfo);
            }
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 🔍 음식명으로 검색 테스트
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchFood(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Food> foods = foodMapper.searchFoodsByName(keyword, 0, 10);
            result.put("search_term", keyword);
            result.put("result_count", foods.size());
            result.put("results", foods);
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 📊 인기 음식 Top 10
     */
    @GetMapping("/popular")
    public ResponseEntity<Map<String, Object>> getPopularFoods() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Food> popularFoods = foodMapper.findPopularFoods(10);
            result.put("popular_foods", popularFoods);
            result.put("count", popularFoods.size());
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 🧪 SQL 직접 실행 (개발용)
     */
    @PostMapping("/sql")
    public ResponseEntity<Map<String, Object>> executeSQL(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        String sql = request.get("sql");
        
        if (sql == null || sql.trim().isEmpty()) {
            result.put("error", "SQL query is required");
            return ResponseEntity.badRequest().body(result);
        }
        
        // 안전성을 위해 SELECT만 허용
        if (!sql.trim().toUpperCase().startsWith("SELECT")) {
            result.put("error", "Only SELECT queries are allowed");
            return ResponseEntity.badRequest().body(result);
        }
        
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            java.util.List<Map<String, Object>> rows = new java.util.ArrayList<>();
            int columnCount = rs.getMetaData().getColumnCount();
            
            while (rs.next() && rows.size() < 100) { // 최대 100행까지만
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = rs.getMetaData().getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                rows.add(row);
            }
            
            result.put("sql", sql);
            result.put("row_count", rows.size());
            result.put("results", rows);
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
}
