-- H2 데이터베이스용 테이블 생성 스크립트 (H2 호환 버전)
-- CSV 로더와 호환되도록 설계

-- 기존 테이블이 있다면 삭제 (깨끗한 시작)
DROP TABLE IF EXISTS meal_records CASCADE;
DROP TABLE IF EXISTS foods CASCADE;  
DROP TABLE IF EXISTS food_categories CASCADE;

-- 음식 카테고리 테이블
CREATE TABLE food_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 음식 정보 테이블 (H2 호환 구조)
CREATE TABLE foods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT NOT NULL DEFAULT 1,
    
    -- 100g 기준 영양성분
    calories_per_100g DECIMAL(8,2) DEFAULT 0,
    protein_per_100g DECIMAL(8,2) DEFAULT 0,
    carbs_per_100g DECIMAL(8,2) DEFAULT 0,
    fat_per_100g DECIMAL(8,2) DEFAULT 0,
    sugar_per_100g DECIMAL(8,2) DEFAULT 0,
    fiber_per_100g DECIMAL(8,2) DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- H2에서는 FOREIGN KEY만 테이블 내부에서 정의
    FOREIGN KEY (category_id) REFERENCES food_categories(id)
);

-- 🔧 H2용 인덱스는 별도 CREATE INDEX 문으로 생성
CREATE INDEX idx_foods_name ON foods(name);
CREATE INDEX idx_foods_category ON foods(category_id);

-- 식단 기록 테이블
CREATE TABLE meal_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_session VARCHAR(200) NOT NULL,
    food_id BIGINT NOT NULL,
    meal_type VARCHAR(20) NOT NULL CHECK (meal_type IN ('아침', '점심', '저녁', '간식')),
    amount DECIMAL(8,2) NOT NULL CHECK (amount > 0),
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (food_id) REFERENCES foods(id) ON DELETE CASCADE
);

-- 🔧 H2용 인덱스들
CREATE INDEX idx_meal_records_user_session ON meal_records(user_session);
CREATE INDEX idx_meal_records_date ON meal_records(recorded_at);
CREATE INDEX idx_meal_records_food_id ON meal_records(food_id);

-- 음식 카테고리 데이터 (한국어 카테고리)
INSERT INTO food_categories (id, name, description) VALUES 
(1, '일반', '기본 카테고리'),
(2, '곡물류', '밥, 빵, 면류, 시리얼 등'),
(3, '육류', '소고기, 돼지고기, 닭고기, 양고기 등'),
(4, '채소류', '각종 채소, 나물, 샐러드 등'),
(5, '과일류', '신선한 과일, 말린 과일 등'),
(6, '유제품', '우유, 치즈, 요구르트, 아이스크림 등'),
(7, '해산물', '생선, 조개류, 해조류 등'),
(8, '음료', '음료수, 차, 커피, 주류 등'),
(9, '간식류', '과자, 디저트, 견과류 등'),
(10, '조리식품', '찌개, 국, 볶음 등 완성된 요리');

-- 기본 샘플 데이터 (CSV 로드 전까지 사용)
INSERT INTO foods (name, category_id, calories_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, sugar_per_100g, fiber_per_100g) VALUES
-- 곡물류
('백미밥', 2, 130, 2.7, 28.0, 0.3, 0.1, 0.3),
('현미밥', 2, 112, 2.5, 23.0, 0.9, 0.2, 1.4),
('식빵', 2, 265, 8.5, 49.0, 4.2, 4.8, 2.3),

-- 육류
('닭가슴살', 3, 165, 31.0, 0, 3.6, 0, 0),
('소등심', 3, 250, 26.0, 0, 15.0, 0, 0),
('돼지삼겹살', 3, 518, 17.1, 0, 48.0, 0, 0),

-- 채소류
('브로콜리', 4, 34, 2.8, 7.0, 0.4, 1.5, 2.6),
('시금치', 4, 23, 2.9, 3.6, 0.4, 0.4, 2.2),
('배추김치', 4, 18, 2.0, 2.4, 0.6, 1.3, 1.8),

-- 과일류
('사과', 5, 52, 0.3, 14.0, 0.2, 10.4, 2.4),
('바나나', 5, 89, 1.1, 23.0, 0.3, 12.0, 2.6),
('딸기', 5, 32, 0.7, 7.7, 0.3, 4.9, 2.0),

-- 유제품
('우유', 6, 42, 3.4, 5.0, 1.0, 5.0, 0),
('플레인 요구르트', 6, 59, 10.0, 3.6, 0.4, 3.2, 0),

-- 해산물
('연어', 7, 208, 25.4, 0, 12.4, 0, 0),
('고등어', 7, 305, 18.8, 0, 25.1, 0, 0),

-- 기타
('계란', 1, 155, 13.0, 1.1, 11.0, 0.6, 0),
('두부', 1, 76, 8.1, 1.9, 4.2, 0.6, 0.4),
('아보카도', 5, 160, 2.0, 9.0, 15.0, 0.7, 6.7),
('견과류 믹스', 9, 607, 20.0, 20.0, 50.0, 4.0, 8.0);

-- 디버깅용: 데이터 확인
-- SELECT '테이블 생성 완료' as status;
-- SELECT COUNT(*) as food_categories_count FROM food_categories;
-- SELECT COUNT(*) as foods_count FROM foods;