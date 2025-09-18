package inflearn_spring_project1.diet_healthy_planner;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")  // test 프로파일 활성화로 H2 데이터베이스 사용
class DietHealthyPlannerApplicationTests {

	@Test
	void contextLoads() {
		// Spring Boot 컨텍스트가 정상적으로 로드되는지 테스트
		System.out.println("✅ Spring Boot Context Load Test Passed!");
	}

}
