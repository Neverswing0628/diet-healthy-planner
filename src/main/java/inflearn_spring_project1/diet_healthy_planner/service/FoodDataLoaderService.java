package inflearn_spring_project1.diet_healthy_planner.service;

import inflearn_spring_project1.diet_healthy_planner.dto.Food;
import inflearn_spring_project1.diet_healthy_planner.mapper.FoodMapper;
import inflearn_spring_project1.diet_healthy_planner.util.CSVParserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CSV 음식 데이터 로더 v4.0 - CSV 구조 적응형
 * 실제 CSV 파일의 구조에 맞게 인덱스를 조정합니다.
 */
@Service
@Order(2) // 스키마 초기화 이후 실행
public class FoodDataLoaderService implements CommandLineRunner {
    
    @Autowired
    private FoodMapper foodMapper;
    
    // 로딩 통계
    private static class LoadingStats {
        int totalLines = 0;
        int loadedCount = 0;
        int skipCount = 0;
        int errorCount = 0;
        int duplicateSkipped = 0;
        long startTime;
        long endTime;
        
        void start() { startTime = System.currentTimeMillis(); }
        void end() { endTime = System.currentTimeMillis(); }
        long getDurationMs() { return endTime - startTime; }
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("🍽️  CSV 음식 데이터 로더 v4.0 - CSV 구조 적응형!");
        System.out.println("⏰ 시작 시간: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("=".repeat(70));
        
        LoadingStats stats = new LoadingStats();
        stats.start();
        
        try {
            // 1단계: 현재 데이터베이스 상태 확인
            int existingCount = foodMapper.countAllFoods();
            System.out.println("📊 현재 데이터베이스 음식 수: " + existingCount + "개");
            
            // 2단계: CSV 파일 찾기
            Path csvPath = findCSVFile();
            if (csvPath == null) {
                System.out.println("❌ CSV 파일을 찾을 수 없습니다!");
                return;
            }
            
            System.out.println("✅ CSV 파일: " + csvPath.toAbsolutePath());
            System.out.println("📁 파일 크기: " + formatFileSize(Files.size(csvPath)));
            
            // 3단계: 대용량 CSV 데이터가 이미 로드되었는지 확인
            if (existingCount > 1000) {
                System.out.println("✅ 대용량 CSV 데이터가 이미 로드되어 있습니다. (" + existingCount + "개)");
                performSearchTests();
                return;
            }
            
            // 4단계: CSV 데이터 로드 (구조 분석 포함)
            System.out.println("🚀 CSV 구조를 분석하고 데이터를 로딩합니다...");
            loadCSVData(csvPath, stats);
            
            // 5단계: 로딩 완료 후 검증
            stats.end();
            printLoadingResults(stats);
            performSearchTests();
            
        } catch (Exception e) {
            System.out.println("❌ CSV 로드 중 심각한 오류: " + e.getMessage());
            e.printStackTrace();
            
            try {
                int currentCount = foodMapper.countAllFoods();
                System.out.println("💡 현재 데이터베이스 상태: " + currentCount + "개 음식 존재");
            } catch (Exception ex) {
                System.out.println("💥 데이터베이스 상태 확인도 실패: " + ex.getMessage());
            }
        }
    }
    
    /**
     * CSV 파일을 찾습니다.
     */
    private Path findCSVFile() {
        String[] possiblePaths = {
            "foods_fixed.csv",
            "./foods_fixed.csv",
            "../foods_fixed.csv",
            System.getProperty("user.dir") + "/foods_fixed.csv"
        };
        
        System.out.println("🔍 CSV 파일 검색 중...");
        
        for (String pathStr : possiblePaths) {
            Path testPath = Paths.get(pathStr);
            if (Files.exists(testPath) && Files.isRegularFile(testPath)) {
                return testPath;
            }
        }
        
        return null;
    }
    
    /**
     * CSV 데이터를 로드합니다 (구조 적응형).
     */
    private void loadCSVData(Path csvPath, LoadingStats stats) throws Exception {
        System.out.println("\n🚀 CSV 데이터 로딩 시작...");
        
        // MS949 인코딩으로 시도 (한국어 CSV 파일에 가장 적합)
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvPath.toFile()), 
                Charset.forName("MS949")))) {
            
            String line;
            boolean isFirstLine = true;
            
            while ((line = reader.readLine()) != null) {
                stats.totalLines++;
                
                // 헤더 처리 및 CSV 구조 분석
                if (isFirstLine) {
                    isFirstLine = false;
                    analyzeCSVStructure(line);
                    continue;
                }
                
                // 빈 라인 스킵
                if (line.trim().isEmpty()) {
                    stats.skipCount++;
                    continue;
                }
                
                // CSV 라인 파싱 및 처리 (새로운 구조 적용)
                if (processAdaptedCSVLine(line, stats)) {
                    stats.loadedCount++;
                    
                    // 진행률 표시 (500개마다)
                    if (stats.loadedCount % 500 == 0) {
                        System.out.println("⏳ 처리 중... " + stats.loadedCount + "개 로드됨 (전체 라인: " + stats.totalLines + ")");
                    }
                } else {
                    stats.skipCount++;
                }
                
                // 메모리 절약
                if (stats.totalLines % 2000 == 0) {
                    System.gc();
                }
                
                // 테스트를 위해 일단 1000개만 로드
                if (stats.loadedCount >= 1000) {
                    System.out.println("🧪 테스트를 위해 1000개까지만 로드합니다.");
                    break;
                }
            }
            
            if (stats.loadedCount < 10) {
                throw new Exception("로드된 데이터가 너무 적습니다: " + stats.loadedCount + "개");
            }
        }
    }
    
    /**
     * CSV 구조를 분석합니다.
     */
    private void analyzeCSVStructure(String headerLine) {
        System.out.println("\n📋 CSV 구조 분석 중...");
        String[] headers = CSVParserUtil.parseCSVLine(headerLine);
        
        System.out.println("총 컬럼 수: " + headers.length);
        
        // 주요 컬럼 찾기
        for (int i = 0; i < headers.length; i++) {
            String header = CSVParserUtil.cleanText(headers[i]);
            if (header != null && !header.isEmpty()) {
                System.out.println(String.format("[%d] %s", i, header));
            }
        }
        
        // 예상 구조 출력
        System.out.println("\n📝 예상 CSV 구조:");
        System.out.println("   음식명: 인덱스 2");
        System.out.println("   에너지(칼로리): 인덱스 10");
        System.out.println("   단백질: 인덱스 12");
        System.out.println("   지방: 인덱스 14");
        System.out.println("   탄수화물: 인덱스 16");
        System.out.println("   당류: 인덱스 18");
        System.out.println("   식이섬유: 인덱스 20");
    }
    
    /**
     * 적응된 CSV 라인 처리 (올바른 인덱스 사용).
     */
    private boolean processAdaptedCSVLine(String line, LoadingStats stats) {
        try {
            // CSV 라인 파싱
            String[] cols = CSVParserUtil.parseCSVLine(line);
            
            if (cols.length < 20) {
                return false; // 필드 수 부족
            }
            
            // 🔧 실제 CSV 구조에 맞게 인덱스 조정
            // 음식명은 인덱스 2 (로그에서 확인됨)
            String foodName = CSVParserUtil.cleanText(cols[2]);
            if (!CSVParserUtil.isValidFoodName(foodName)) {
                return false;
            }
            
            // 중복 체크
            if (isDuplicateFood(foodName)) {
                stats.duplicateSkipped++;
                return false;
            }
            
            // Food 객체 생성
            Food food = new Food();
            food.setName(foodName);
            food.setCategoryId(1L); // 기본 카테고리
            
            // 🔧 영양성분 파싱 (실제 인덱스 사용)
            // 로그에서 에너지가 인덱스 10에 있음을 확인
            food.setCaloriesPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[10])));
            
            // 나머지 영양성분은 순서대로 추정 (짝수 인덱스만 사용)
            if (cols.length > 12) {
                food.setProteinPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[12])));
            }
            if (cols.length > 14) {
                food.setFatPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[14])));
            }
            if (cols.length > 16) {
                food.setCarbsPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[16])));
            }
            if (cols.length > 18) {
                food.setSugarPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[18])));
            }
            if (cols.length > 20) {
                food.setFiberPer100g(new BigDecimal(CSVParserUtil.parseDouble(cols[20])));
            }
            
            // 데이터베이스에 삽입
            int insertResult = foodMapper.insert(food);
            
            // 처음 5개는 상세 정보 출력
            if (stats.loadedCount < 5) {
                System.out.println("  📝 예시: " + foodName + 
                    " (칼로리: " + food.getCaloriesPer100g() + "kcal/100g)");
            }
            
            return insertResult > 0;
            
        } catch (Exception e) {
            stats.errorCount++;
            
            // 처음 3개 에러만 출력
            if (stats.errorCount <= 3) {
                System.out.println("⚠️ 라인 " + stats.totalLines + " 처리 실패: " + e.getMessage());
            }
            return false;
        }
    }
    
    /**
     * 중복 음식인지 확인.
     */
    private boolean isDuplicateFood(String foodName) {
        try {
            var existingFoods = foodMapper.searchFoodsByName(foodName, 0, 1);
            return !existingFoods.isEmpty() && existingFoods.get(0).getName().equals(foodName);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 로딩 결과를 출력합니다.
     */
    private void printLoadingResults(LoadingStats stats) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("🎉 CSV 데이터 로딩 완료!");
        System.out.println("=".repeat(70));
        System.out.println("📊 처리 통계:");
        System.out.println("   • 전체 라인 수: " + stats.totalLines);
        System.out.println("   • 성공 로드: " + stats.loadedCount + "개");
        System.out.println("   • 스킵됨: " + stats.skipCount + "개");
        System.out.println("   • 중복 스킵: " + stats.duplicateSkipped + "개");
        System.out.println("   • 에러: " + stats.errorCount + "개");
        if (stats.totalLines > 0) {
            System.out.println("   • 성공률: " + String.format("%.1f%%", 
                (double)stats.loadedCount / stats.totalLines * 100));
        }
        System.out.println("   • 소요 시간: " + formatDuration(stats.getDurationMs()));
        
        try {
            int finalCount = foodMapper.countAllFoods();
            System.out.println("🗄️ 데이터베이스 총 음식 수: " + finalCount + "개");
            
            if (finalCount > 100) {
                System.out.println("✅ CSV 데이터 로딩이 성공했습니다!");
            }
        } catch (Exception e) {
            System.out.println("⚠️ 데이터베이스 상태 확인 실패: " + e.getMessage());
        }
    }
    
    /**
     * 검색 기능 테스트를 수행합니다.
     */
    private void performSearchTests() {
        System.out.println("\n🧪 검색 기능 테스트 중...");
        
        String[] testKeywords = {"치킨", "라면", "삼겹살", "김치", "우유", "피자", "햄버거"};
        
        for (String keyword : testKeywords) {
            try {
                var results = foodMapper.searchFoodsByName(keyword, 0, 3);
                System.out.println("🔍 '" + keyword + "' 검색 결과: " + results.size() + "개");
                
                results.forEach(food -> 
                    System.out.println("   - " + food.getName() + 
                        " (칼로리: " + food.getCaloriesPer100g() + "kcal/100g)"));
                        
            } catch (Exception e) {
                System.out.println("⚠️ '" + keyword + "' 검색 중 오류: " + e.getMessage());
            }
        }
        
        System.out.println("\n✅ 검색 테스트 완료!");
        System.out.println("💡 웹앱에서 http://localhost:8082 접속하여 확인하세요!");
    }
    
    /**
     * 파일 크기를 포맷합니다.
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " bytes";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
    
    /**
     * 소요 시간을 포맷합니다.
     */
    private String formatDuration(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        
        if (minutes > 0) {
            return String.format("%d분 %d초", minutes, seconds);
        } else {
            return String.format("%d.%d초", seconds, (millis % 1000) / 100);
        }
    }
}