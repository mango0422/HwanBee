pipeline {
    agent any

    parameters {
        booleanParam(name: 'FORCE_FULL_BUILD', defaultValue: false, description: '체크하면 변경 사항과 관계없이 모든 모듈을 빌드합니다.')
    }

    environment {
        // 모듈 목록 정의
        SERVER_MODULES        = 'customer,exchange,account,gateway,remittance,deposit,withdrawal,oauth,authorizationserver,member'
        LIB_MODULES           = 'infra,common,account-domain,proto-interface'
        ALL_SERVERS           = "${SERVER_MODULES}"
        
        // Jenkins Credentials & GitHub 설정
        DISCORD_WEBHOOK_URL   = 'DISCORD_WEBHOOK_URL_CREDENTIAL'
        GITHUB_CREDENTIALS_ID = 'GITHUB_TOKEN_CREDENTIAL'
        GITHUB_REPOSITORY_URL = 'https://github.com/HBBHBank/HwanBee'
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
                    // 1. 빌드 대상 모듈을 담을 지역 변수 선언
                    def modulesToBuild = []

                    if (params.FORCE_FULL_BUILD) {
                        echo "[Orchestrator] 강제 전체 빌드 옵션이 활성화되었습니다."
                        // 2. 강제 빌드 시, 지역 변수에 모든 서버 모듈을 추가
                        modulesToBuild.addAll(env.ALL_SERVERS.split(','))
                    } else {
                        // 3. 변경 감지 로직에서는 기존처럼 modulesToBuild 리스트를 채움
                        def prevCommit = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT?.trim()
                        def currCommit = env.GIT_COMMIT?.trim()
                        def serverModules = env.SERVER_MODULES?.split(',')?.toList() ?: []
                        def libModules    = env.LIB_MODULES?.split(',')?.toList() ?: []
                        def allServers    = env.ALL_SERVERS?.split(',')?.toList() ?: []

                        echo "[Orchestrator] 현재 커밋: ${currCommit}"
                        echo "[Orchestrator] 이전 커밋: ${prevCommit ?: '(없음)'}"

                        if (!prevCommit || prevCommit == currCommit) {
                            echo "[Orchestrator] 최초 빌드 또는 동일 커밋 → 전체 모듈 빌드 대상"
                            modulesToBuild.addAll(allServers)
                        } else {
                            def diffOutput = sh(
                                script: "git diff --name-only ${prevCommit} ${currCommit}",
                                returnStdout: true
                            ).trim()

                            if (!diffOutput) {
                                echo "[Orchestrator] 변경된 파일 없음 → 빌드 중단"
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
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. 모든 로직이 끝난 후, 최종적으로 리스트의 중복을 제거하고 변수에 할당
                    def finalModules = modulesToBuild.unique()
                    def joinedModules = finalModules.join(',')
                    env.MODULES_TO_BUILD = joinedModules

                    echo "[DEBUG] 최종 빌드 대상 리스트: ${finalModules}"

                    // 5. 빌드 대상이 있는지 마지막에 한 번만 확인
                    if (finalModules.isEmpty()) {
                        echo "[Orchestrator] 최종 빌드 대상이 없습니다. 파이프라인 종료"
                        currentBuild.result = 'SUCCESS'
                        error("No server modules to build.")
                    }

                    // 6. 최종 로그 출력 (수정된 부분)
                    echo "[Orchestrator] 최종 빌드 대상: ${joinedModules}"
                }
            }
        }

        stage('Trigger Server-Module Pipelines') {
                steps {
                    script {
                        def modules = (env.MODULES_TO_BUILD ?: '').split(',').findAll { it?.trim() }
                        echo "[Orchestrator] 하위 Job 병렬 호출 시작 → 대상 모듈: ${modules}"

                        if (modules.isEmpty()) {
                            echo "[Orchestrator] 실행할 모듈이 없습니다. 스킵합니다."
                            return
                        }

                        def parallelJobs = modules.collectEntries { modName ->
                            def jobName = "${modName}-pipeline"
                            echo "[Orchestrator] 병렬 호출 준비: ${jobName}"

                            ["${modName}" : {
                                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE') {
                                    build job: jobName,
                                        parameters: [string(name: 'BRANCH_NAME', value: env.BRANCH_NAME)],
                                        wait: true
                                }
                            }]
                        }

                        // 병렬 청크 분할 및 실행
                        def maxParallel = 3
                        def chunkList = parallelJobs.entrySet().toList().collate(maxParallel)

                        chunkList.eachWithIndex { entryList, idx ->
                            echo "[Orchestrator] 병렬 빌드 그룹 ${idx + 1} 실행 중 (최대 ${maxParallel}개)"
                            def chunkMap = entryList.collectEntries { [it.key, it.value] }
                            parallel chunkMap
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
