# Spring Boot 다이어트 플래너 실행 가이드

## 현재 완성된 기능들

### ✅ 백엔드 구조 완성
- Spring Boot 3.5.5 + MyBatis 설정
- MySQL 데이터베이스 연동
- REST API 엔드포인트 구현
- 건강한 다이어트 로직 적용

### ✅ 구현된 API 목록

#### 🍎 음식 관련 API
- `GET /api/foods/search?keyword=닭가슴살` - 음식 검색
- `GET /api/foods/{id}` - 음식 상세 정보
- `GET /api/foods/popular` - 인기 음식 목록
- `POST /api/foods/{id}/calculate` - 영양소 계산

#### 👤 사용자 관리 API
- `POST /api/users/register` - 회원가입
- `POST /api/users/login` - 로그인
- `POST /api/users/logout` - 로그아웃
- `GET /api/users/profile` - 프로필 조회
- `POST /api/users/profile` - 프로필 생성
- `PUT /api/users/profile` - 프로필 수정

#### 🍽️ 식단 기록 API
- `POST /api/meals/add` - 식단 기록 추가
- `GET /api/meals/daily?date=2025-01-26` - 일일 식단 조회
- `GET /api/meals/weekly-analysis` - 주간 분석
- `PUT /api/meals/{id}` - 식단 기록 수정
- `DELETE /api/meals/{id}` - 식단 기록 삭제

#### 📊 대시보드 API
- `GET /api/dashboard/summary` - 종합 대시보드 정보

## 다음 실행 단계

### 1. 데이터베이스 확인
```bash
# MySQL이 실행 중인지 확인
# 기존 healthy_planner 데이터베이스와 foods 테이블이 있는지 확인
```

### 2. 프로젝트 빌드 및 실행
```bash
# 프로젝트 디렉토리로 이동
cd E:\inflearn_spring_project1\diet_healthy_planner

# Gradle 빌드
gradlew build

# 애플리케이션 실행
gradlew bootRun
```

### 3. API 테스트 방법

#### 음식 검색 테스트
```bash
curl "http://localhost:8080/api/foods/search?keyword=닭가슴살"
```

#### 인기 음식 조회 테스트
```bash
curl "http://localhost:8080/api/foods/popular?limit=5"
```

### 4. 프론트엔드 접속
- 브라우저에서 `http://localhost:8080` 접속
- 음식 검색 기능 테스트

## 건강한 다이어트 원칙 적용 사항

### ✅ 안전장치 구현된 기능들
1. **BMR 이하 칼로리 제한 방지** - 기초대사율보다 낮은 목표 설정 불가
2. **과도한 체중 감량 방지** - 현재 체중의 20% 이상 감량 목표 제한
3. **건강한 체중 범위 가이드** - BMI 기반 적정 체중 범위 제시
4. **현실적인 섭취량 검증** - 과도한 음식 섭취량 입력 방지
5. **긍정적인 피드백** - 비판적이지 않은 격려 메시지 제공

### ⚠️ 주의사항
- 극단적인 다이어트 목표 설정 시 자동으로 건강한 범위로 조정
- 저체중 사용자의 체중 감량 목표 자동 차단
- 일일 권장량을 크게 벗어나는 섭취 시 안내 메시지 제공

## 다음 개발 단계 (우선순위 순)

### 1단계: 기본 기능 테스트 및 안정화
- API 응답 확인
- 데이터베이스 연동 테스트
- 오류 처리 개선

### 2단계: 프론트엔드 완전 통합
- 회원가입/로그인 페이지 구현
- 식단 기록 기능 연동
- 대시보드 차트 데이터 연동

### 3단계: 고급 기능 추가
- 식단 추천 알고리즘
- 목표 달성 분석
- 건강 리포트 생성

## 문제 해결 가이드

### 빌드 오류 시
1. Java 17 버전 확인
2. MySQL 서버 실행 상태 확인
3. application.properties의 데이터베이스 연결 정보 확인

### 실행 오류 시
1. 포트 8080이 사용 중인지 확인
2. MySQL 연결 권한 확인
3. 로그 파일에서 상세 오류 확인

지금 실행해보시고 오류가 있으면 함께 해결해보겠습니다!
