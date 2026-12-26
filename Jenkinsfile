
pipeline {
    agent any

    tools {
            jdk 'java25'
    }

    triggers {
        githubPush()
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Athlyx backend...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building Spring Boot application...'

                bat 'mvn -B clean package'

                echo 'Build completed successfully.'
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts:
                    'target/athlyx-0.0.1-SNAPSHOT.jar',
                    fingerprint: true
            }
        }

        stage('Deploy to Production') {
            steps {
                withCredentials([
                    sshUserPrivateKey(
                        credentialsId: 'athlyx-prod-ssh',
                        keyFileVariable: 'SSH_KEY',
                        usernameVariable: 'SSH_USER'
                    )
                ]) {
                    bat '''
                        @echo off

                        echo Transferring JAR to production...

                        scp -i "%SSH_KEY%" -o StrictHostKeyChecking=accept-new target/athlyx-0.0.1-SNAPSHOT.jar %SSH_USER%@100.73.65.99:/opt/athlyx-api/athlyx-0.0.1-SNAPSHOT.jar

                        if errorlevel 1 exit /b 1

                        echo Restarting production service...

                        ssh -i "%SSH_KEY%" -o StrictHostKeyChecking=accept-new %SSH_USER%@100.73.65.99 "sudo -n systemctl restart athlyx-api && sudo -n systemctl is-active --quiet athlyx-api"

                        if errorlevel 1 exit /b 1

                        echo Production deployment successful!
                    '''
                }
            }
        }
    }
}
