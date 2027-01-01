def runTest() {
    echo "testing the application..."
    sh 'mvn test'
}

def deployApp(String imageName) {
    echo 'deploying the application...'
    withCredentials([usernamePassword(credentialsId: 'docker-hub-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
        sh 'echo "$PASS" | docker login -u "$USER" --password-stdin'
        sh "docker push <dockerhub-username>/$imageName"
    }

    withCredentials([usernamePassword(credentialsId: 'nexus-docker-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
        sh 'echo "$PASS" | docker login -u "$USER" --password-stdin <NEXUS_HOST>:8007'
        sh "docker push <NEXUS_HOST>:8007/$imageName"
    }
}

return this
