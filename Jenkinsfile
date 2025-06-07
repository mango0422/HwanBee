// ====================================================
// Jenkinsfile (Orchestrator) – 변수 최상단 선언 버전
// ====================================================
pipeline {
    agent any

    environment {
        // 1) 서버 모듈 목록 (쉼표로 구분된 문자열)
        SERVER_MODULES            = 'customer,exchange,account,gateway,remittance,deposit,withdrawal,oauth,authorizationserver,member'
        // 2) 라이브러리 모듈 목록 (쉼표로 구분된 문자열)
        LIB_MODULES               = 'infra,common,account-domain,proto-interface'
        // 3) 최초 빌드 시 모든 서버 모듈을 한꺼번에 빌드하기 위한 전체 서버 목록
        ALL_SERVERS               = 'customer,exchange,account,gateway,remittance,deposit,withdrawal,oauth,authorizationserver,member'
        DISCORD_WEBHOOK_URL       = credentials('DISCORD_WEBHOOK_URL_CREDENTIAL')
                GITHUB_CREDENTIALS_ID     = 'GITHUB_TOKEN_CREDENTIAL'
        GITHUB_REPOSITORY_URL     = 'https://github.com/HBBHBank/HwanBee'

        // 4) (Optional) 이후 단계에서 BUILD 대상 모듈을 쉼표로 연결해 저장
        MODULES_TO_BUILD          = '',
    }

    stages {
        stage('Checkout') {
            steps{
                git branch: 'main', credentialsId: "${env.GITHUB_CREDENTIALS_ID}", url: "${env.GITHUB_REPOSITORY_URL}"
            }
        }

        stage('Determine Changed Modules') {
            steps {
                post {
                    discordSend description: "알림",
                    footer: "빌드가 시작했습니다",
                    link: env.BUILD_URL, result: currentBuild.currentResult,
                    title: "[Orchestrator] 빌드 시작",
                    webhookUrl: "${env.DISCORD_WEBHOOK_URL}",
                }
                script {
                    // -- 1) Jenkins가 자동으로 제공하는 Git 변수 가져오기 --
                    def prevCommit = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT?.trim()
                    def currCommit = env.GIT_COMMIT?.trim()

                    echo "[Orchestrator] GIT_COMMIT                 = ${currCommit}"
                    echo "[Orchestrator] GIT_PREVIOUS_SUCCESSFUL_COMMIT = ${prevCommit}"

                    // 환경변수 상으로 문자열→리스트 변환
                    def serverModules = env.SERVER_MODULES.split(',')
                    def libModules    = env.LIB_MODULES.split(',')
                    def allServers    = env.ALL_SERVERS.split(',')

                    // -- 2) 이전 성공 커밋이 없으면(최초 빌드) → ALL_SERVERS 전체를 빌드 대상으로 지정 --
                    if (!prevCommit) {
                        echo "[Orchestrator] 이전 성공 커밋 없음(최초 빌드). 모든 서버 모듈을 빌드 대상으로 설정합니다."
                        env.MODULES_TO_BUILD = allServers.join(',')
                        return
                    }

                    // -- 3) prevCommit ~ currCommit 사이 변경된 파일 목록 조회 --
                    def diffOutput = sh(
                        script: "git diff --name-only ${prevCommit} ${currCommit}",
                        returnStdout: true
                    ).trim()

                    if (!diffOutput) {
                        echo "[Orchestrator] 변경된 파일이 없습니다. 빌드 대상 없음."
                        currentBuild.result = 'SUCCESS'
                        error("No changes detected between ${prevCommit} and ${currCommit}")
                    }

                    echo "[Orchestrator] Changed files:\n${diffOutput}"

                    // 변경된 파일 경로별로 최상위 모듈(폴더)만 추출
                    def changedFiles = diffOutput.split("\n")
                    def modulesToBuild = []

                    changedFiles.each { filePath ->
                        def tokens = filePath.tokenize('/')
                        if (tokens.size() == 0) { return }
                        def topModule = tokens[0]

                        // 4-A) 최상위 디렉토리가 서버 모듈 목록에 있으면 → 직접 빌드 대상
                        if (serverModules.contains(topModule)) {
                            modulesToBuild << topModule
                            echo "[Orchestrator] Server 모듈 변경 감지: ${topModule}"
                        }
                        // 4-B) 최상위 디렉토리가 라이브러리 모듈이라면 → 의존하는 서버 모듈 찾아서 추가
                        else if (libModules.contains(topModule)) {
                            def libName = topModule
                            echo "[Orchestrator] Library 모듈 변경 감지: ${libName} → 의존 서버 모듈 탐색"

                            serverModules.each { srv ->
                                def buildFilePath = "${srv}/build.gradle"
                                if (fileExists(buildFilePath)) {
                                    def buildContent = readFile(buildFilePath)
                                    // Gradle 구문: implementation project(':<libName>')
                                    def pattern = "implementation project\\s*\\(\\s*':${libName}'\\s*\\)"
                                    if (buildContent =~ pattern) {
                                        modulesToBuild << srv
                                        echo "[Orchestrator]   → ${srv} 가 ${libName} 참조"
                                    }
                                }
                            }
                        }
                        // 4-C) 최상위 디렉토리가 서버/라이브러리 외 다른 경로(루트 설정 등)라면 무시
                    }

                    // 중복 제거
                    modulesToBuild = modulesToBuild.unique()
                    if (modulesToBuild.isEmpty()) {
                        echo "[Orchestrator] 최종 빌드 대상 서버 모듈이 없습니다."
                        currentBuild.result = 'SUCCESS'
                        error("No server-modules to build.")
                    }

                    echo "[Orchestrator] 최종 빌드 대상 목록: ${modulesToBuild}"
                    env.MODULES_TO_BUILD = modulesToBuild.join(',')
                }
            }
        }

        stage('Trigger Server-Module Pipelines') {
            steps {
                script {
                    // MODULES_TO_BUILD(쉼표로 구분된 문자열) → 배열로 변환
                    def modules = env.MODULES_TO_BUILD.split(',')
                    echo "[Orchestrator] 다음 서버 모듈 파이프라인을 순차 트리거합니다: ${modules}"

                    modules.each { modName ->
                        def jobName = "${modName}-pipeline"
                        echo "[Orchestrator] ==> Job 호출: ${jobName} (branch=${env.BRANCH_NAME})"
                        build job: jobName,
                              parameters: [ string(name: 'BRANCH_NAME', value: env.BRANCH_NAME) ],
                              wait: true
                    }
                }
            }
        }
    }

    post {
        success {
            echo "[Orchestrator] 모든 모듈 파이프라인 호출이 정상적으로 완료되었습니다."
            discordSend description: "알림",
            footer: "전체 빌드 파이프라인이 성공적으로 완료되었습니다.",
            link: env.BUILD_URL, result: currentBuild.currentResult,
            title: "전체 파이프라인 빌드 성공",
            webhookUrl: "${env.DISCORD_WEBHOOK_URL}",
        }
        failure {
            echo "[Orchestrator] 빌드 중 오류가 발생했습니다."
            discordSend description: "알림",
            footer: "전체 빌드 파이프라인 중 오류가 발생했습니다.",
            link: env.BUILD_URL, result: currentBuild.currentResult,
            title: "전체 파이프라인 빌드 실패",
            webhookUrl: "${env.DISCORD_WEBHOOK_URL}",
        }
    }
}
