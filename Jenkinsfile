
pipeline {

    agent any

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out CloudForge source code'
                checkout scm
            }
        }

        stage('Environment Validation') {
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

        stage('Code Compilation') {
            steps {
                dir('application') {
                    echo 'Compiling CloudForge source code...'
                    sh './mvnw -B -ntp compile'
                }
            }
        }

        stage('Unit Testing') {
            steps {
                dir('application') {
                    echo 'Running CloudForge unit tests...'
                    sh './mvnw -B -ntp test'
                }
            }
        }

        stage('Integration Testing') {
            steps {
                dir('application') {
                    echo 'Running CloudForge integration tests...'
                    sh './mvnw -B -ntp failsafe:integration-test failsafe:verify'
                }
            }
        }

        stage('Code Quality Analysis') {
            steps {
                dir('application') {
                    withSonarQubeEnv('SonarQubeCloud') {
                        sh '''
                            ./mvnw -B -ntp sonar:sonar \
                                -Dsonar.organization=your-organization \
                                -Dsonar.projectKey=your-organization_cloudforge \
                                -Dsonar.host.url=https://sonarcloud.io
                        '''
                    }
                }
            }
        }

    }

}
