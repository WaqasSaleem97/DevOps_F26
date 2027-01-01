#!/usr/bin/env groovy
import com.example.Docker
def call(String imageName) {
    echo "building the docker image..."
    sh 'docker build -t <dockerhub-username>/java-maven-app:3.0 .'
    sh 'docker tag <dockerhub-username>/java-maven-app:3.0 <NEXUS_HOST>:8007/java-maven-app:3.0'
}
