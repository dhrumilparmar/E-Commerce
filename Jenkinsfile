pipeline {
    agent any

    environment {
        JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    // Automatically integrates with Jenkins SCM / Multibranch / GitHub Webhook triggers
                    try {
                        checkout scm
                    } catch (Exception e) {
                        echo 'Falling back to explicit Git checkout...'
                        git branch: env.BRANCH_NAME ?: 'dev', url: 'https://github.com/dhrumilparmar/E-Commerce.git'
                    }
                }
            }
        }

        stage('Backend Build & Test') {
            steps {
                echo 'Building and testing Spring Boot backend...'
                sh './mvnw clean test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Frontend Build & Lint') {
            steps {
                echo 'Installing frontend dependencies, linting, and building via Docker...'
                dir('frontend') {
                    sh 'docker run --rm -v $(pwd):/app -w /app node:20-alpine sh -c "npm install && npm run lint && npm run build"'
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker images for backend and frontend...'
                sh 'docker build -t ecommerce-backend:latest .'
                dir('frontend') {
                    sh 'docker build -t ecommerce-frontend:latest .'
                }
            }
        }
    }

    post {
        success {
            echo 'Jenkins CI Pipeline completed successfully!'
        }
        failure {
            echo 'Jenkins CI Pipeline failed.'
        }
        always {
            cleanWs()
        }
    }
}
