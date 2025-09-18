package inflearn_spring_project1.diet_healthy_planner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 임시로 MyBatis 비활성화된 메인 클래스
 */
@SpringBootApplication
// @MapperScan 주석 처리로 MyBatis 비활성화
//@MapperScan("inflearn_spring_project1.diet_healthy_planner.mapper")
public class DietHealthyPlannerApplication {

	public static void main(String[] args) {
		SpringApplication.run(DietHealthyPlannerApplication.class, args);
	}

}
