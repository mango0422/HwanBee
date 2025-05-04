package baas.account.global.sql;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import lombok.extern.slf4j.Slf4j;

/**
 * SQL 스크립트를 수동으로 실행할 수 있는 설정 클래스
 * 특정 상황에서 원하는 시점에 SQL 스크립트를 실행할 수 있습니다.
 */
@Configuration
@Slf4j
public class SqlScriptExecutor {

	private final DataSource dataSource;

	@Autowired
	public SqlScriptExecutor(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	/**
	 * 개발 환경에서 애플리케이션 시작 시 SQL 스크립트를 실행하는 CommandLineRunner 빈
	 * @return CommandLineRunner 구현체
	 */
	@Bean
	@Profile("dev")
	public CommandLineRunner runSqlOnStartup() {
		return args -> {
			log.info("애플리케이션 시작 시 SQL 스크립트를 실행합니다...");
			executeSqlScript("data.sql");
		};
	}

	/**
	 * 수동으로 호출하여 SQL 스크립트를 실행하는 메서드
	 * @param scriptName 실행할 SQL 스크립트 파일 이름
	 */
	public void executeSqlScript(String scriptName) {
		try {
			ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
			populator.addScript(new ClassPathResource(scriptName));
			populator.execute(dataSource);
			log.info("SQL 스크립트 '{}' 실행 완료", scriptName);
		} catch (Exception e) {
			log.error("SQL 스크립트 '{}' 실행 중 오류 발생: {}", scriptName, e.getMessage(), e);
		}
	}

	/**
	 * SQL 스크립트 내용을 확인하는 메서드
	 * @param scriptName 확인할 SQL 스크립트 파일 이름
	 * @return SQL 스크립트 내용
	 */
	public String getSqlScriptContent(String scriptName) {
		try {
			Path path = Paths.get(new ClassPathResource(scriptName).getURI());
			return Files.readString(path, StandardCharsets.UTF_8);
		} catch (IOException e) {
			log.error("SQL 스크립트 '{}' 내용 확인 중 오류 발생: {}", scriptName, e.getMessage(), e);
			return "스크립트 내용을 읽을 수 없습니다.";
		}
	}
}
