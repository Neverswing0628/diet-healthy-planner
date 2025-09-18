package inflearn_spring_project1.diet_healthy_planner.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 음식 정보 DTO - 실제 DB 구조에 맞게 수정
 * foods 테이블과 매핑됩니다.
 */
public class Food {
    
    private Long id;
    private String foodCode;
    private String name;
    private Long categoryId;
    private String dataSource;
    
    // 🔧 실제 존재하는 영양성분만 (100g 기준)
    private BigDecimal caloriesPer100g;
    private BigDecimal proteinPer100g;
    private BigDecimal fatPer100g;
    private BigDecimal carbsPer100g;
    private BigDecimal sugarPer100g;
    private BigDecimal fiberPer100g;
    
    // 제공량 정보
    private BigDecimal servingSize;
    private String servingUnit;
    
    // 조인된 정보
    private String categoryName;
    
    // 타임스탬프
    private LocalDateTime createdAt;
    
    // 기본 생성자
    public Food() {}
    
    // 영양소 계산 메서드들
    public double getCaloriesPerServing() {
        if (caloriesPer100g != null && servingSize != null) {
            return caloriesPer100g.multiply(servingSize).divide(new BigDecimal("100")).doubleValue();
        }
        return 0.0;
    }
    
    public double getProteinPerServing() {
        if (proteinPer100g != null && servingSize != null) {
            return proteinPer100g.multiply(servingSize).divide(new BigDecimal("100")).doubleValue();
        }
        return 0.0;
    }
    
    public double getCarbsPerServing() {
        if (carbsPer100g != null && servingSize != null) {
            return carbsPer100g.multiply(servingSize).divide(new BigDecimal("100")).doubleValue();
        }
        return 0.0;
    }
    
    public double getFatPerServing() {
        if (fatPer100g != null && servingSize != null) {
            return fatPer100g.multiply(servingSize).divide(new BigDecimal("100")).doubleValue();
        }
        return 0.0;
    }
    
    // Getter & Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFoodCode() { return foodCode; }
    public void setFoodCode(String foodCode) { this.foodCode = foodCode; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    
    public BigDecimal getCaloriesPer100g() { return caloriesPer100g; }
    public void setCaloriesPer100g(BigDecimal caloriesPer100g) { this.caloriesPer100g = caloriesPer100g; }
    
    public BigDecimal getProteinPer100g() { return proteinPer100g; }
    public void setProteinPer100g(BigDecimal proteinPer100g) { this.proteinPer100g = proteinPer100g; }
    
    public BigDecimal getFatPer100g() { return fatPer100g; }
    public void setFatPer100g(BigDecimal fatPer100g) { this.fatPer100g = fatPer100g; }
    
    public BigDecimal getCarbsPer100g() { return carbsPer100g; }
    public void setCarbsPer100g(BigDecimal carbsPer100g) { this.carbsPer100g = carbsPer100g; }
    
    public BigDecimal getSugarPer100g() { return sugarPer100g; }
    public void setSugarPer100g(BigDecimal sugarPer100g) { this.sugarPer100g = sugarPer100g; }
    
    public BigDecimal getFiberPer100g() { return fiberPer100g; }
    public void setFiberPer100g(BigDecimal fiberPer100g) { this.fiberPer100g = fiberPer100g; }
    
    public BigDecimal getServingSize() { return servingSize; }
    public void setServingSize(BigDecimal servingSize) { this.servingSize = servingSize; }
    
    public String getServingUnit() { return servingUnit; }
    public void setServingUnit(String servingUnit) { this.servingUnit = servingUnit; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
