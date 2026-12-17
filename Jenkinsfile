pipeline {

    agent any

    stages {

        stage('1.Checkout') {
            steps {
                echo 'Checking out CloudForge source code'
                checkout scm
            }
        }

        stage('2.Environment Validation') {
            steps {
                echo 'Checking Java version'
                sh 'java -version'

                echo 'Checking Git version'
                sh 'git --version'

                echo 'Checking Maven version'
                dir('application') {
                    sh 'chmod +x mvnw'
                    sh './mvnw -version'
                }
            }
        }

        stage('3.Code Compilation') {
            steps {
                dir('application') {
                    echo 'Compiling CloudForge source code...'
                    sh './mvnw -B -ntp compile'
                }
            }
        }

        stage('4.Unit Testing') {
            steps {
                dir('application') {
                    echo 'Running CloudForge unit tests...'
                    sh './mvnw -B -ntp test'
                }
            }
        }

        stage('5.Integration Testing') {
            steps {
                dir('application') {
                    echo 'Running CloudForge integration tests...'
                    sh './mvnw -B -ntp failsafe:integration-test failsafe:verify'
                }
            }
        }

        stage('6.Maven Packaging') {
            steps {
                dir('application') {
                    echo 'Packaging CloudForge application...'
                    sh './mvnw -B -ntp -DskipTests package'
                }
            }
        }

        stage('7.Code Quality Analysis') {
            steps {
                dir('application') {
                    withSonarQubeEnv('SonarQubeCloud') {
                        sh '''
                            ./mvnw -B -ntp \
                                org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                                -Dsonar.organization=sai2004red \
                                -Dsonar.projectKey=sai2004red_cloudforge \
                                -Dsonar.host.url=https://sonarcloud.io
                        '''
                    }
                }
            }
        }

        stage('8. Docker Image Build') {
            steps {
                echo 'Building CloudForge Docker image...'
                sh '''
                docker build \
                -t cloudforge-api:latest \
                ./application
                '''
            }
        }

    }

}
