pipeline {
    agent any
    triggers { pollSCM('* * * * *') }
    environment { REG_NO = 'FA23-BSE-027' }
    stages {
        stage('Build') { steps { sh 'mvn -B clean compile' } }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml' } }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker image') { steps { sh 'docker build -t shopcalc:$BUILD_NUMBER .' } }
        stage('Approve') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?"
                }
            }
        }
        stage('Deploy') {
            steps {
                sh 'docker rm -f shopcalc-27 || true'
                sh 'docker run -d --name shopcalc-27 --restart unless-stopped -e REG_NO -p 8027:8080 shopcalc:$BUILD_NUMBER'
            }
        }
        stage('Smoke test') {
            steps {
                sh '''
                    sleep 5
                    test "$(curl -fsS 'http://localhost:8027/score?x=5')" = "11"
                    test "$(curl -fsS 'http://localhost:8027/score?x=10')" = "21"
                '''
            }
        }
    }
    post {
        success { echo "Build ${env.BUILD_NUMBER} deployed" }
        failure { echo "Build ${env.BUILD_NUMBER} failed" }
        always { sh 'docker image prune -f' }
    }
}
