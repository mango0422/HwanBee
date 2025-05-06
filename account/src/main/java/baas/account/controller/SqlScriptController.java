package baas.account.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import baas.account.global.sql.SqlScriptExecutor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * SQL 스크립트를 수동으로 실행하기 위한 컨트롤러
 * 개발 환경에서만 활성화됩니다.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/sql")
@RequiredArgsConstructor
@Tag(name = "SQL 관리", description = "SQL 스크립트 실행 및 관리 API")
public class SqlScriptController {

	private final SqlScriptExecutor sqlScriptExecutor;

	/**
	 * 지정된 SQL 스크립트를 실행합니다.
	 * @param scriptName 실행할 SQL 스크립트 파일 이름
	 * @return 실행 결과 메시지
	 */
	@PostMapping("/execute/{scriptName}")
	@Operation(summary = "SQL 스크립트 실행", description = "지정된 SQL 스크립트를 수동으로 실행합니다.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "SQL 스크립트 실행 성공"),
		@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	public ResponseEntity<String> executeSqlScript(@PathVariable String scriptName) {
		log.info("SQL 스크립트 '{}' 실행 요청", scriptName);

		// 보안을 위해 실행 가능한 스크립트 제한
		if (!scriptName.equals("data")) {
			return ResponseEntity.badRequest().body("허용되지 않은 스크립트입니다.");
		}

		scriptName += ".sql"; // 확장자 추가

		try {
			sqlScriptExecutor.executeSqlScript(scriptName);
			return ResponseEntity.ok("SQL 스크립트 '" + scriptName + "' 실행이 완료되었습니다.");
		} catch (Exception e) {
			log.error("SQL 스크립트 실행 중 오류 발생", e);
			return ResponseEntity.internalServerError().body("SQL 스크립트 실행 중 오류 발생: " + e.getMessage());
		}
	}

	/**
	 * SQL 스크립트 내용을 확인합니다.
	 * @param scriptName 확인할 SQL 스크립트 파일 이름
	 * @return SQL 스크립트 내용
	 */
	@GetMapping("/view/{scriptName}")
	@Operation(summary = "SQL 스크립트 내용 확인", description = "지정된 SQL 스크립트 내용을 확인합니다.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "SQL 스크립트 내용 조회 성공"),
		@ApiResponse(responseCode = "500", description = "서버 오류")
	})
	public ResponseEntity<String> viewSqlScript(@PathVariable String scriptName) {
		log.info("SQL 스크립트 '{}' 내용 확인 요청", scriptName);

		// 보안을 위해 조회 가능한 스크립트 제한
		if (!scriptName.equals("data")) {
			return ResponseEntity.badRequest().body("허용되지 않은 스크립트입니다.");
		}
		scriptName += ".sql"; // 확장자 추가
		try {
			String content = sqlScriptExecutor.getSqlScriptContent(scriptName);
			return ResponseEntity.ok(content);
		} catch (Exception e) {
			log.error("SQL 스크립트 내용 확인 중 오류 발생", e);
			return ResponseEntity.internalServerError().body("SQL 스크립트 내용 확인 중 오류 발생: " + e.getMessage());
		}
	}
}
