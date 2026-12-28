# Lab 14: Jenkins CI/CD Pipeline — Maven, Docker Hub, and Nexus

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab14`  
**Screenshot directory:** `Labs/Lab14/screenshots`

Create a `complete-pipeline` job that loads a Groovy script from Git, runs the Java application's tests, and packages a JAR. Jenkins then builds one Docker image tagged `2.0` and publishes it to Docker Hub and Nexus using separate credentials.

```text
DevOps/
└── Labs/
    └── Lab14/
        ├── README.md
        ├── Lab14_Solution.pdf
        ├── assets/
        └── screenshots/
            ├── task1_complete_pipeline_job.png
            ├── task1_registry_credentials.png
            ├── task2_pipeline_scm_config.png
            ├── task2_maven_test_console.png
            ├── task2_pipeline_result.png
            ├── task2_dockerhub_tag.png
            └── task2_nexus_tag.png
```

## Lab Objective

- Create a Jenkins Pipeline job and store separate credentials for Docker Hub and Nexus.
- Load a Declarative `Jenkinsfile` and its Groovy functions from the `complete-pipeline` branch.
- Run Maven tests, package the application, and build and tag its Docker image.
- Publish and verify `java-maven-app:2.0` in both registries.

## Prerequisites

- Jenkins is running on your assigned Ubuntu server at `http://YOUR_UBUNTU_IP:8000`. Reuse the Docker setup from [Lab 12, Task 6](../Lab12/README.md#task-6-build-and-push-a-docker-image-from-jenkins), so Jenkins can run Docker commands.
- The Jenkins Pipeline, Git, and Credentials Binding plugins are installed. The Maven installation is named `Maven` as configured in [Lab 13, Task 5](../Lab13/README.md#task-5-package-the-application-with-maven).
- You can edit the `java-maven-app` fork you used in [Lab 13, Task 1](../Lab13/README.md#task-1-create-a-jenkins-pipeline-from-git). It has the `jenkins-jobs` branch and the application's `Dockerfile`.
- You have a `java-maven-app` repository in your Docker Hub namespace and permission to push to the `docker-hosted` repository from [Lab 12, Task 7](../Lab12/README.md#task-7-push-the-docker-image-to-nexus-repository). Nexus uses port `8006` for the web interface and `8007` for the Docker registry.

## Task List

- [Task 1: Create the Pipeline and Registry Credentials](#task-1-create-the-pipeline-and-registry-credentials)
- [Task 2: Build and Publish the Application from Git](#task-2-build-and-publish-the-application-from-git)
- [Final Submission Checklist](#final-submission-checklist)
- [Submission](#submission)

Task 3 will be added later.

---

## Screenshot Rules

Read these rules before starting.

**Exam evaluation screenshots are not graded.** They are for practice only and do not count toward the lab marks.

1. Use an Ubuntu account whose terminal prompt shows your registered GitHub username before `@` and `ubuntu` as the hostname:

   ```text
   YourGitHubUsername@ubuntu:~$
   ```

   The spelling must match the `user_name` registered in the Student Marks Portal. The comparison is case-insensitive.

2. For terminal evidence, show your prompt, the requested commands, and the relevant output. For browser evidence, show the page and its address bar with your Ubuntu terminal visible beside it.
3. Follow the screenshot instruction directly below each step. Group only the commands requested for that screenshot.
4. Save readable, unedited PNGs inside `Labs/Lab14/screenshots/` with the exact filenames below.
5. Keep passwords and access tokens out of your screenshots and submission.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab14` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Tasks 1 and 2 require these seven guided-task screenshots. Save them in `Labs/Lab14/screenshots/`:

```text
task1_complete_pipeline_job.png
task1_registry_credentials.png
task2_pipeline_scm_config.png
task2_maven_test_console.png
task2_pipeline_result.png
task2_dockerhub_tag.png
task2_nexus_tag.png
```

## Getting Started

Copy this lab's `README.md` and `assets/` into `Labs/Lab14/` in your `DevOps` submission repository. On your assigned Ubuntu server, create the evidence directory:

```bash
mkdir -p ~/DevOps/Labs/Lab14/screenshots
```

If your `DevOps` checkout is stored elsewhere, use its actual path.

---

## Task 1: Create the Pipeline and Registry Credentials

1. In Jenkins, select **New Item**. Enter `complete-pipeline`, select **Pipeline**, and click **OK**. Save the job. You will connect it to Git in Task 2.

   - Screenshot as `task1_complete_pipeline_job.png` — show the new `complete-pipeline` job.

2. In your Docker account, open [Personal access tokens](https://docs.docker.com/security/access-tokens/personal-access-tokens/) and generate a token with permission to push images to your repositories.

3. In Jenkins, open **Manage Jenkins → Credentials → System → Global credentials (unrestricted) → Add Credentials**. Add both entries below. Enter the token in the **Password** field for the Docker Hub entry.

   | Jenkins field | Docker Hub credential | Nexus credential |
   | --- | --- | --- |
   | Kind | **Username with password** | **Username with password** |
   | Scope | **Global** | **Global** |
   | Username | Your Docker Hub username | Your Nexus username |
   | Password | The Docker Hub personal access token | Your Nexus password |
   | ID | `docker-hub-repo` | `nexus-docker-repo` |

   Use a Nexus account with permission to push to the `docker-hosted` repository. The credential IDs must match `script.groovy` exactly.

   - Screenshot as `task1_registry_credentials.png` — show both IDs on the saved credentials list.

**Screenshot Required:**

- `task1_complete_pipeline_job.png`
- `task1_registry_credentials.png`

---

## Task 2: Build and Publish the Application from Git

### Prepare the `complete-pipeline` Branch

1. Open your `java-maven-app` fork from Lab 13 on GitHub. Switch to `jenkins-jobs`, then create a new branch named `complete-pipeline` from it.

2. On the new branch, replace the root [`Jenkinsfile`](assets/task2/Jenkinsfile) with the following code. The `init` stage loads the Groovy functions that the remaining stages call.

   ```groovy
   def gv

   pipeline {
       agent any

       tools {
           maven 'Maven'
       }

       stages {
           stage("init") {
               steps {
                   script {
                       gv = load "script.groovy"
                   }
               }
           }

           stage("run test") {
               steps {
                   script {
                       gv.runTest()
                   }
               }
           }

           stage("build jar") {
               steps {
                   script {
                       gv.buildJar()
                   }
               }
           }

           stage("build image") {
               steps {
                   script {
                       gv.buildImage()
                   }
               }
           }

           stage("deploy") {
               steps {
                   script {
                       gv.deployApp()
                   }
               }
           }
       }
   }
   ```

3. In the same branch and at the same repository root, replace [`script.groovy`](assets/task2/script.groovy) with the code below. Before committing both files, replace each `<dockerhub-username>` with your Docker Hub username and each `<NEXUS_HOST>` with your Nexus hostname or IP address. Leave `:8007` in place and remove the angle brackets.

   ```groovy
   def runTest() {
       echo "testing the application..."
       sh 'mvn test'
   }

   def buildJar() {
       echo "building the application..."
       sh 'mvn package'
   }

   def buildImage() {
       echo "building the docker image..."
       sh 'docker build -t <dockerhub-username>/java-maven-app:2.0 .'
       sh 'docker tag <dockerhub-username>/java-maven-app:2.0 <NEXUS_HOST>:8007/java-maven-app:2.0'
   }

   def deployApp() {
       echo 'deploying the application...'
       withCredentials([usernamePassword(credentialsId: 'docker-hub-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
           sh '''
               set +x
               echo "$PASS" | docker login -u "$USER" --password-stdin
           '''
           sh 'docker push <dockerhub-username>/java-maven-app:2.0'
       }

       withCredentials([usernamePassword(credentialsId: 'nexus-docker-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
           sh '''
               set +x
               echo "$PASS" | docker login -u "$USER" --password-stdin <NEXUS_HOST>:8007
           '''
           sh 'docker push <NEXUS_HOST>:8007/java-maven-app:2.0'
       }
   }

   return this
   ```

   The **deploy** stage logs in to each registry separately. Docker Hub uses the default server. The Nexus login explicitly targets the same host and port used to tag and push the image.

### Configure and Run the Job

4. Open **complete-pipeline → Configure → Pipeline** in Jenkins. Use these settings, then select **Save**:

   | Setting | Value |
   | --- | --- |
   | Definition | **Pipeline script from SCM** |
   | SCM | **Git** |
   | Repository URL | The HTTPS URL of your `java-maven-app` fork |
   | Credentials | Your GitHub credential if your fork is private; **- none -** if it is public |
   | Branch Specifier | `*/complete-pipeline` |
   | Script Path | `Jenkinsfile` |

   - Screenshot as `task2_pipeline_scm_config.png` — show the fork URL and branch specifier.

5. Select **Build Now**. Open **Console Output** and check that `mvn test` reports the test result, `mvn package` creates a JAR in `target/`, and Jenkins builds and pushes `java-maven-app:2.0` to both registries. The **deploy** stage publishes the image.

   - Screenshot as `task2_maven_test_console.png` — show the Maven test result and `BUILD SUCCESS` for the test stage.

6. Open the run's **Pipeline Overview** or **Stage View** to check the stage results. If neither view is available, use **Console Output** and look for `Finished: SUCCESS`.

   ![Jenkins Stage View for the complete-pipeline job](assets/01-complete-pipeline-stage-view.webp)

   This reference shows where Jenkins displays stage results. In your run, look for `init`, `run test`, `build jar`, `build image`, and `deploy`.

   - Screenshot as `task2_pipeline_result.png` — show the completed stages or the final success result.

7. Verify the image in both registries:

   - In Docker Hub, open your `java-maven-app` repository and its **Tags** tab. Screenshot as `task2_dockerhub_tag.png` — show tag `2.0`.
   - In the Nexus web interface on port `8006`, open **Browse → docker-hosted → v2 → java-maven-app → tags**. Screenshot as `task2_nexus_tag.png` — show tag `2.0`.

**Screenshot Required:**

- `task2_pipeline_scm_config.png`
- `task2_maven_test_console.png`
- `task2_pipeline_result.png`
- `task2_dockerhub_tag.png`
- `task2_nexus_tag.png`

---

## Summary

You configured a Jenkins Pipeline to read from Git, test and package a Java application, and publish the same image as `java-maven-app:2.0` to Docker Hub and Nexus.

## Final Submission Checklist

- [ ] I created the `complete-pipeline` job and saved credentials with IDs `docker-hub-repo` and `nexus-docker-repo`.
- [ ] My fork contains the updated `Jenkinsfile` and `script.groovy` on `complete-pipeline`, and Jenkins loads that branch.
- [ ] Jenkins ran the Maven tests, produced a JAR, and successfully pushed tag `2.0` to both registries.
- [ ] The seven required screenshots are in `Labs/Lab14/screenshots/` and contain no credentials.
- [ ] I saved `Lab14_Solution.pdf` and pushed my `Labs/Lab14` directory to GitHub.

## Submission

Save the report as `Labs/Lab14/Lab14_Solution.pdf`. Include your full name, registration number, GitHub username, and the required screenshots with short captions in task order. Keep the original screenshots in `Labs/Lab14/screenshots/`.

If Git ignores PDFs in your repository, stage the report with `git add -f Labs/Lab14/Lab14_Solution.pdf`. Submit the URL of your own `DevOps/Labs/Lab14` directory.

## Official References

- [Jenkins: Using a Jenkinsfile](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/)
- [Jenkins: Load a Groovy script](https://www.jenkins.io/doc/pipeline/steps/workflow-cps/#load-evaluate-a-groovy-source-file-into-the-pipeline-script)
- [Jenkins: Credentials Binding](https://www.jenkins.io/doc/pipeline/steps/credentials-binding/)
- [Docker: Create a personal access token](https://docs.docker.com/security/access-tokens/personal-access-tokens/)
- [Docker: Log in to a registry](https://docs.docker.com/reference/cli/docker/login/)
- [Docker: Tag an image](https://docs.docker.com/reference/cli/docker/image/tag/)
- [Docker: Push an image](https://docs.docker.com/reference/cli/docker/image/push/)
