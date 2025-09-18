package inflearn_spring_project1.diet_healthy_planner.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * CSV 파싱 유틸리티 클래스
 * EUC-KR 인코딩 파일의 복잡한 CSV 구조를 안전하게 파싱합니다.
 */
public class CSVParserUtil {
    
    // CSV 라인 파싱을 위한 정규식 (따옴표 내 콤마 처리)
    private static final Pattern CSV_PATTERN = Pattern.compile(
        "\"([^\"]*(?:\"\"[^\"]*)*)\"|([^,]*)",
        Pattern.MULTILINE
    );
    
    /**
     * CSV 라인을 안전하게 파싱합니다.
     * 
     * @param line CSV 라인
     * @return 파싱된 필드 배열
     */
    public static String[] parseCSVLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return new String[0];
        }
        
        List<String> fields = new ArrayList<>();
        Matcher matcher = CSV_PATTERN.matcher(line);
        
        while (matcher.find()) {
            String quotedField = matcher.group(1);
            String unquotedField = matcher.group(2);
            
            if (quotedField != null) {
                // 따옴표로 둘러싸인 필드 (내부의 "" 을 "로 변환)
                fields.add(quotedField.replace("\"\"", "\""));
            } else {
                // 따옴표가 없는 필드
                fields.add(unquotedField != null ? unquotedField : "");
            }
        }
        
        // 빈 필드들도 포함하여 배열로 변환
        return fields.toArray(new String[0]);
    }
    
    /**
     * 간단한 콤마 분할 (백업용)
     */
    public static String[] parseCSVLineSimple(String line) {
        if (line == null || line.trim().isEmpty()) {
            return new String[0];
        }
        
        // 간단한 콤마 분할
        return line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }
    
    /**
     * 텍스트 정리 (따옴표, 공백 제거)
     */
    public static String cleanText(String text) {
        if (text == null) return null;
        
        text = text.trim();
        
        // 앞뒤 따옴표 제거
        if (text.startsWith("\"") && text.endsWith("\"") && text.length() > 1) {
            text = text.substring(1, text.length() - 1);
        }
        
        // 연속된 따옴표를 하나로
        text = text.replace("\"\"", "\"");
        
        return text.trim().isEmpty() ? null : text;
    }
    
    /**
     * 유효한 음식명인지 검증
     */
    public static boolean isValidFoodName(String name) {
        if (name == null || name.trim().length() <= 1) {
            return false;
        }
        
        // 너무 긴 이름 제외
        if (name.length() > 100) {
            return false;
        }
        
        // 숫자만으로 이루어진 이름 제외
        if (name.matches("^\\d+$")) {
            return false;
        }
        
        // 의미없는 긴 숫자 포함 제외
        if (name.matches(".*\\d{6,}.*")) {
            return false;
        }
        
        // 특수문자만으로 이루어진 이름 제외
        if (name.matches("^[^\\w가-힣]+$")) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 안전한 숫자 파싱
     */
    public static Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        
        try {
            String cleaned = cleanText(value);
            if (cleaned == null || cleaned.equals("null") || cleaned.equals("N/A")) {
                return 0.0;
            }
            
            // 콤마와 공백 제거
            cleaned = cleaned.replace(",", "").replace(" ", "");
            
            // 숫자 패턴 확인
            if (!cleaned.matches("^-?\\d*\\.?\\d+$")) {
                return 0.0;
            }
            
            double result = Double.parseDouble(cleaned);
            
            // 비정상적으로 큰 값이나 음수 제외
            if (result < 0 || result > 10000) {
                return 0.0;
            }
            
            return result;
            
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    /**
     * CSV 헤더 분석 
     */
    public static void analyzeCSVHeader(String headerLine) {
        System.out.println("=== CSV 헤더 분석 ===");
        String[] headers = parseCSVLine(headerLine);
        
        for (int i = 0; i < headers.length; i++) {
            String header = cleanText(headers[i]);
            System.out.println(String.format("컬럼 %d: [%s]", i, header));
        }
        System.out.println("총 컬럼 수: " + headers.length);
    }
    
    /**
     * CSV 라인 분석 (디버깅용)
     */
    public static void analyzeCSVLine(String line, int lineNumber) {
        System.out.println("=== 라인 " + lineNumber + " 분석 ===");
        System.out.println("원본: " + line.substring(0, Math.min(100, line.length())) + "...");
        
        String[] fields = parseCSVLine(line);
        System.out.println("파싱된 필드 수: " + fields.length);
        
        for (int i = 0; i < Math.min(fields.length, 12); i++) {
            String cleaned = cleanText(fields[i]);
            System.out.println(String.format("  [%d] = [%s]", i, cleaned));
        }
    }
}
