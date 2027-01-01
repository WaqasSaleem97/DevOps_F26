# Lab 15: Reuse Pipeline Code with Jenkins Shared Libraries

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab15`  
**Screenshot directory:** `Labs/Lab15/screenshots`

Create a separate GitHub repository for reusable Jenkins Pipeline steps. Store the Maven packaging and Docker build steps under `vars/`, then register the library in Jenkins so jobs can load it explicitly.

```text
DevOps/
└── Labs/
    └── Lab15/
        ├── README.md
        ├── Lab15_Solution.pdf
        ├── assets/
        └── screenshots/
            ├── task1_shared_library_repository.png
            └── task1_jenkins_shared_library_config.png
```

## Lab Objective

- Create a Jenkins Shared Library repository with separate directories for Pipeline steps and Groovy classes.
- Define reusable steps to package the Java application with Maven and build and tag its Docker image as `3.0`.
- Configure Jenkins to retrieve the library from the `main` branch using Modern SCM.

## Prerequisites

- Jenkins is running on your assigned Ubuntu server at `http://YOUR_UBUNTU_IP:8000`. Reuse your setup from [Lab 14](../Lab14/README.md).
- The **Pipeline: Groovy Libraries** and **Git** plugins are installed. Use your Jenkins administrator account to add the global library.
- You can create a GitHub repository and push to it from Ubuntu. Keep your Docker Hub username and the Nexus host from Lab 14 handy for the example.

## Task List

- [Task 1: Create and Register a Jenkins Shared Library](#task-1-create-and-register-a-jenkins-shared-library)
- [Final Submission Checklist](#final-submission-checklist)
- [Submission](#submission)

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
4. Save readable, unedited PNGs inside `Labs/Lab15/screenshots/` with the exact filenames below.
5. Keep passwords and access tokens out of your screenshots and submission.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab15` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Task 1 requires these two screenshots. Save them in `Labs/Lab15/screenshots/`:

```text
task1_shared_library_repository.png
task1_jenkins_shared_library_config.png
```

## Getting Started

Copy this lab's `README.md` and `assets/` into `Labs/Lab15/` in your `DevOps` submission repository. On your assigned Ubuntu server, create the evidence directory:

```bash
mkdir -p ~/DevOps/Labs/Lab15/screenshots
```

If your `DevOps` checkout is stored elsewhere, use its actual path.

---

## Task 1: Create and Register a Jenkins Shared Library

### Create the GitHub Repository

1. On GitHub, select **New repository**. Name it `jenkins-shared-library`, initialize it with a README, and create it. Confirm that its default branch is `main`.
2. On Ubuntu, clone your new repository. Replace `<github-username>` with your GitHub username before running the command. If you use SSH for GitHub, use the SSH clone URL shown by GitHub.

   ```bash
   git clone https://github.com/<github-username>/jenkins-shared-library.git
   cd jenkins-shared-library
   mkdir -p src/com/example vars
   touch .gitignore src/com/example/.gitkeep
   ```

   `vars/` holds the steps that a Pipeline can call. `src/com/example/` will hold classes in the `com.example` package. The empty `.gitkeep` file makes sure Git includes that directory in this first commit.

### Add the Shared Library Steps

1. Create [`vars/buildJar.groovy`](assets/task1/jenkins-shared-library/vars/buildJar.groovy):

   ```groovy
   #!/usr/bin/env groovy
   def call() {
       echo "building the application for ${env.BRANCH_NAME}"
       sh 'mvn package'
   }
   ```

2. Create [`vars/buildImage.groovy`](assets/task1/jenkins-shared-library/vars/buildImage.groovy):

   ```groovy
   #!/usr/bin/env groovy
   import com.example.Docker
   def call(String imageName) {
       echo "building the docker image..."
       sh 'docker build -t <dockerhub-username>/java-maven-app:3.0 .'
       sh 'docker tag <dockerhub-username>/java-maven-app:3.0 <NEXUS_HOST>:8007/java-maven-app:3.0'
   }
   ```

   Replace `<dockerhub-username>` with your Docker Hub username and `<NEXUS_HOST>` with your Nexus server's hostname or IP address. The `docker tag` line uses the `3.0` image built by the previous line and tags it as `3.0` for Nexus. The starter imports `com.example.Docker`, which still needs to be added under `src/com/example/` before you run `buildImage`. For this task, only commit and register the library.

3. Commit and push the files to `main` from the `jenkins-shared-library` repository:

   ```bash
   git add .gitignore src/com/example/.gitkeep vars/buildJar.groovy vars/buildImage.groovy
   git commit -m "Add Jenkins shared library steps"
   git push -u origin main
   ```

   - Screenshot as `task1_shared_library_repository.png` — show your `jenkins-shared-library` GitHub repository on `main` with `buildJar.groovy` and `buildImage.groovy` visible in `vars/`.

### Register the Library in Jenkins

1. In Jenkins, open **Manage Jenkins → System → Global Trusted Pipeline Libraries**. The older screen in the example calls this section **Global Pipeline Libraries**. Select **Add**.
2. Enter the following settings:

   | Jenkins field | Value |
   | --- | --- |
   | Name | `jenkins-shared-library` |
   | Default version | `main` |
   | Load implicitly | Off |
   | Allow default version to be overridden | On |
   | Include `@Library` changes in job recent changes | On |
   | Retrieval method | **Modern SCM** |
   | Source Code Management | **Git** |
   | Project Repository | `https://github.com/<github-username>/jenkins-shared-library.git` |

   ![Jenkins Global Pipeline Libraries form with jenkins-shared-library and default version main](assets/task1/jenkins-shared-library-main.png)

   Select **Modern SCM** to reveal the Git fields below the options shown here.

3. Select your Jenkins GitHub credential if the repository is private. For a public repository, you can leave **Credentials** unset. Click **Save**, then reopen the configuration and confirm that the settings were saved.

   Use a repository you control for the trusted library. Limit write access because Jenkins runs trusted library code outside the Groovy sandbox.

   - Screenshot as `task1_jenkins_shared_library_config.png` — show the saved library name, default version `main`, options, and Git source.

## Summary

You created a GitHub repository for reusable Pipeline steps, committed the Maven and Docker helpers to `main`, and configured Jenkins to retrieve the library using Modern SCM.

## Final Submission Checklist

- [ ] My `jenkins-shared-library` repository contains `.gitignore`, `src/com/example/`, and both `vars/` scripts on `main`.
- [ ] Both Docker commands consistently use image tag `3.0`.
- [ ] Jenkins lists `jenkins-shared-library` with `main` as its default version and Modern SCM pointing to my GitHub repository.
- [ ] The two Task 1 screenshots are in `Labs/Lab15/screenshots/` and contain no credentials.
- [ ] I saved `Lab15_Solution.pdf` and pushed my `Labs/Lab15` directory to GitHub.

## Submission

Save the report as `Labs/Lab15/Lab15_Solution.pdf`. Include your full name, registration number, GitHub username, and the required screenshots with short captions in task order. Keep the original screenshots in `Labs/Lab15/screenshots/`.

If Git ignores PDFs in your repository, stage the report with `git add -f Labs/Lab15/Lab15_Solution.pdf`. Submit the URL of your own `DevOps/Labs/Lab15` directory.

## Official References

- [Jenkins: Extending with Shared Libraries](https://www.jenkins.io/doc/book/pipeline/shared-libraries/)
- [Jenkins: Pipeline Groovy Libraries plugin](https://plugins.jenkins.io/pipeline-groovy-lib/)
- [Docker: Tag an image](https://docs.docker.com/reference/cli/docker/image/tag/)
