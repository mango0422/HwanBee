pipeline {
    agent any

    environment {
        // 모듈 목록 정의
        SERVER_MODULES        = 'customer,exchange,account,gateway,remittance,deposit,withdrawal,oauth,authorizationserver,member'
        LIB_MODULES           = 'infra,common,account-domain,proto-interface'
        ALL_SERVERS           = "${SERVER_MODULES}"
        
        // Jenkins Credentials & GitHub 설정
        DISCORD_WEBHOOK_URL   = 'DISCORD_WEBHOOK_URL_CREDENTIAL'
        GITHUB_CREDENTIALS_ID = 'GITHUB_TOKEN_CREDENTIAL'
        GITHUB_REPOSITORY_URL = 'https://github.com/HBBHBank/HwanBee'

        // 변경 감지 후 빌드 대상 모듈
        MODULES_TO_BUILD      = ''
    }

    stages {

        stage('Checkout') {
            steps {
                echo "[Orchestrator] GitHub 저장소에서 코드 체크아웃 중..."
                checkout([
                    $class: 'GitSCM',
                    branches: [[name: '*/main']],
                    userRemoteConfigs: [[
                        url: "${GITHUB_REPOSITORY_URL}",
                        credentialsId: "${GITHUB_CREDENTIALS_ID}"
                    ]]
                ])
            }
        }

        stage('Determine Changed Modules') {
            steps {
                script {
                    def prevCommit = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT?.trim()
                    def currCommit = env.GIT_COMMIT?.trim()
                    def serverModules = env.SERVER_MODULES?.split(',') ?: []
                    def libModules    = env.LIB_MODULES?.split(',') ?: []
                    def allServers    = env.ALL_SERVERS?.split(',') ?: []
                    def modulesToBuild = []

                    echo "[Orchestrator] 현재 커밋: ${currCommit}"
                    echo "[Orchestrator] 이전 커밋: ${prevCommit ?: '(없음, 최초 빌드)'}"

                    if (!prevCommit) {
                        echo "[Orchestrator] 최초 빌드로 판단. 모든 서버 모듈을 대상으로 설정합니다."
                        modulesToBuild = allServers
                    } else {
                        def diffOutput = sh(
                            script: "git diff --name-only ${prevCommit} ${currCommit}",
                            returnStdout: true
                        ).trim()

                        if (!diffOutput) {
                            echo "[Orchestrator] 변경된 파일 없음 → 빌드 스킵"
                            currentBuild.result = 'SUCCESS'
                            error("No changes detected between ${prevCommit} and ${currCommit}")
                        }

                        echo "[Orchestrator] 변경된 파일 목록:\n${diffOutput}"

                        def changedFiles = diffOutput.split('\n')
                        changedFiles.each { filePath ->
                            def parts = filePath?.tokenize('/') ?: []
                            if (parts.isEmpty()) return
                            def topModule = parts[0]
                            if (!topModule) return

                            if (serverModules.contains(topModule)) {
                                modulesToBuild << topModule
                                echo "[Orchestrator] 서버 모듈 변경 감지: ${topModule}"
                            } else if (libModules.contains(topModule)) {
                                echo "[Orchestrator] 라이브러리 모듈 변경 감지: ${topModule}"
                                serverModules.each { srv ->
                                    def gradlePath = "${srv}/build.gradle"
                                    if (fileExists(gradlePath)) {
                                        try {
                                            def content = readFile(gradlePath)
                                            if (content =~ /implementation project\s*\(\s*':${topModule}'\s*\)/) {
                                                modulesToBuild << srv
                                                echo "  → ${srv} 모듈이 ${topModule}를 참조함"
                                            }
                                        } catch (err) {
                                            echo "  → ${srv} 모듈에서 build.gradle 읽기 실패: ${err.getMessage()}"
                                        }
                                    } else {
                                        echo "  → ${srv} 모듈에 build.gradle 파일 없음"
                                    }
                                }
                            }
                        }
                    }

                    modulesToBuild = modulesToBuild.unique()
                    if (!diffOutput?.trim()) {
                        echo "[Orchestrator] 변경된 파일 없음 → 빌드 스킵"
                        currentBuild.result = 'SUCCESS'
                        error("No changes detected between ${prevCommit} and ${currCommit}")
                    }

                    env.MODULES_TO_BUILD = modulesToBuild.join(',')
                    echo "[Orchestrator] 최종 빌드 대상: ${env.MODULES_TO_BUILD}"
                }
            }
        }

        stage('Trigger Server-Module Pipelines') {
            steps {
                script {
                    def modules = (env.MODULES_TO_BUILD ?: '').split(',').findAll { it?.trim() }
                    echo "[Orchestrator] 순차적으로 하위 Job 호출 시작: ${modules}"

                    modules.each { modName ->
                        def jobName = "${modName}-pipeline"
                        echo "[Orchestrator] 호출: ${jobName} (branch=${env.BRANCH_NAME})"
                        build job: jobName,
                            parameters: [string(name: 'BRANCH_NAME', value: env.BRANCH_NAME)],
                            wait: true
                    }
                }
            }
        }
    }

    post {
        success {
            echo "[Orchestrator] 전체 빌드 성공"
            withCredentials([string(credentialsId: "${DISCORD_WEBHOOK_URL}", variable: 'DISCORD_URL')]) {
                discordSend (
                    description: "성공 알림",
                    footer: "전체 빌드 파이프라인이 성공적으로 완료되었습니다.",
                    link: env.BUILD_URL,
                    result: currentBuild.currentResult,
                    title: "✅ 전체 파이프라인 빌드 성공",
                    webhookURL: DISCORD_URL
                )
            }
        }
        failure {
            echo "[Orchestrator] 전체 빌드 실패"
            withCredentials([string(credentialsId: "${DISCORD_WEBHOOK_URL}", variable: 'DISCORD_URL')]) {
                discordSend (
                    description: "실패 알림",
                    footer: "전체 빌드 파이프라인 중 오류 발생.",
                    link: env.BUILD_URL,
                    result: currentBuild.currentResult,
                    title: "❌ 전체 파이프라인 빌드 실패",
                    webhookURL: DISCORD_URL
                )
            }
        }
    }
}
