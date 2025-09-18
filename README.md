# 🍽️ Diet Healthy Planner - 스마트 다이어트 도우미

## 📋 프로젝트 소개

**Diet Healthy Planner**는 개인의 건강 정보를 바탕으로 맞춤형 다이어트 관리를 제공하는 Spring Boot 웹 애플리케이션입니다. 
사용자의 기본 정보(성별, 나이, 키, 체중, 활동 수준)를 입력받아 개인별 목표 칼로리를 계산하고, 
음식 검색과 식단 관리를 통해 체계적인 다이어트를 도와줍니다.

## ✨ 주요 기능

### 🏃‍♂️ 건강정보 관리
- **개인 정보 입력**: 성별, 나이, 키, 체중, 목표 체중, 활동 수준
- **자동 계산**: BMR, TDEE, 목표 칼로리, BMI 자동 계산
- **개인화된 건강 팁**: 사용자 맞춤형 건강 조언 제공

### 🔍 스마트 음식검색
- **키워드 검색**: 음식명으로 빠른 검색
- **영양소 필터**: 칼로리, 단백질, 탄수화물, 지방, 당분 조건별 검색
- **상세 영양정보**: 100g당 영양성분 정보 제공

### 🍽️ 식단관리 시스템
- **4끼 식사 관리**: 아침, 점심, 저녁, 간식별 칼로리 추적
- **실시간 진행률**: 목표 대비 섭취량 시각화
- **영양소 균형**: 단백질, 탄수화물, 지방 섭취량 모니터링
- **원형 차트**: 직관적인 영양소 진행률 표시

## 🛠️ 기술 스택

- **Backend**: Spring Boot 3.5.5, MyBatis
- **Database**: H2 Database (개발용), MySQL (운영용)
- **Frontend**: HTML5, CSS3, JavaScript ES6
- **UI/UX**: 반응형 웹디자인, Glass morphism 효과
- **Build Tool**: Gradle
- **Charts**: Chart.js

## 🚀 실행 방법

### 📋 요구사항
- Java 17 이상
- Gradle 7.0 이상

### 🔧 설치 및 실행

1. **프로젝트 클론**
```bash
git clone [REPOSITORY_URL]
cd diet_healthy_planner
```

2. **H2 데이터베이스로 실행 (개발/테스트용)**
```bash
./gradlew bootRun --args="--spring.profiles.active=h2"
```

3. **배치 파일 실행 (Windows)**
```bash
run_with_h2.bat
```

4. **웹 브라우저 접속**
```
http://localhost:8082
```

### 🗄️ MySQL 데이터베이스 설정 (선택사항)

MySQL을 사용하려면 `application.properties`에서 설정:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/diet_healthy_planner
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## 📱 사용법

### 1️⃣ 건강정보 입력
- 첫 화면에서 개인 정보를 입력합니다
- 성별, 나이, 키, 현재 체중, 목표 체중, 활동 수준 선택
- "목표 설정하기" 버튼 클릭

### 2️⃣ 음식 검색
- 🔍 음식검색 탭으로 이동
- 검색창에 음식명 입력 (예: 닭가슴살, 현미밥)
- 또는 영양소 조건으로 필터링 검색

### 3️⃣ 식단 관리
- 🍽️ 식단관리 탭으로 이동
- 각 끼니별로 음식 추가
- 실시간 칼로리 및 영양소 추적

## 🎨 화면 구성

- **Dark Theme**: 세련된 다크 테마 UI
- **Glass Morphism**: 현대적인 유리 효과 디자인
- **Responsive Design**: 모바일/태블릿/데스크톱 최적화
- **Smooth Animation**: 부드러운 화면 전환 효과

## 📊 데이터베이스 구조

### 주요 테이블
- `users`: 사용자 기본 정보
- `user_profiles`: 사용자 건강 프로필
- `foods`: 음식 및 영양정보
- `meal_records`: 식사 기록

## 🔧 개발환경 설정

### 프로파일 설정
- `application-h2.properties`: H2 인메모리 데이터베이스
- `application-test.properties`: 테스트 환경
- `application.properties`: 기본 MySQL 환경

### 로그 설정
로그 파일은 `logs/` 디렉토리에 저장됩니다.

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 라이선스

이 프로젝트는 MIT 라이선스 하에 배포됩니다.

## 👨‍💻 개발자

- **개발기간**: 2024년 하반기
- **프레임워크**: Spring Boot 기반 풀스택 개발
- **특징**: 개인화된 건강관리 솔루션

## 📞 문의사항

프로젝트에 대한 문의사항이나 버그 리포트는 GitHub Issues를 통해 알려주세요.

---

⭐ 이 프로젝트가 도움이 되셨다면 Star를 눌러주세요!