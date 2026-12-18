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

	stage('9. Automated Docker Deployment') {
            steps {
                withCredentials([string(
                    credentialsId: 'cloudforge-db-password',
                    variable: 'DB_PASSWORD'
                )]) {
                    sh '''
                        set +x

                        echo "Validating Docker Compose configuration..."

                        docker compose -p cloudforge \
                            -f docker-compose.yml config -q

                        echo "Deploying CloudForge..."

                        docker compose -p cloudforge \
                            -f docker-compose.yml up -d api

                        echo "Waiting for CloudForge API health..."

                        for attempt in $(seq 1 24); do

                            status=$(docker inspect \
                                --format='{{.State.Health.Status}}' \
                                cloudforge-app 2>/dev/null || true)

                            if [ "$status" = "healthy" ]; then
                                echo "CloudForge API is healthy."
                                exit 0
                            fi

                            if [ "$status" = "unhealthy" ]; then
                                echo "CloudForge API is unhealthy."
                                docker logs --tail 50 cloudforge-app
                                exit 1
                            fi

                            sleep 5
                        done

                        echo "CloudForge API did not become healthy in time."
                        docker logs --tail 50 cloudforge-app
                        exit 1
                    '''
                }
            }
        }

    }

}
