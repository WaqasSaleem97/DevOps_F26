# Lab 13: Jenkins Pipeline as Code

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab13`  
**Screenshot directory:** `Labs/Lab13/screenshots`

Create a Jenkins Pipeline job and load the Hello World sample in the job editor. Then configure the same job to read a `Jenkinsfile` from GitHub. Observe the first build fail because the file is missing, commit the file, and run the pipeline again to verify the Build, Test, and Deploy stages.

```text
DevOps/
└── Labs/
    └── Lab13/
        ├── README.md
        ├── Lab13_Solution.pdf
        ├── assets/                  # Jenkins Pipeline examples
        └── screenshots/
            ├── task1_pipeline_script_sandbox.png
            ├── task1_pipeline_scm_config.png
            ├── task1_missing_jenkinsfile.png
            ├── task1_jenkinsfile_on_github.png
            └── task1_pipeline_success.png
```

The images in `assets/` illustrate the steps. The labels and layout may vary by Jenkins version. Use your own Ubuntu server's IP address and capture your own work.

## Lab Objective

- Create a Jenkins Pipeline job and load the Hello World sample with the Groovy Sandbox enabled.
- Configure Jenkins to read a pipeline definition from a specific Git branch.
- Identify the error Jenkins reports when the configured `Jenkinsfile` is missing.
- Commit a Declarative `Jenkinsfile` to GitHub and verify that its three stages succeed.

## Prerequisites

- Your assigned Ubuntu server with Jenkins running from [Lab 12, Task 1](../Lab12/README.md#task-1-install-jenkins-and-complete-initial-setup). Open Jenkins at `http://YOUR_UBUNTU_IP:8000`.
- The Jenkins Pipeline and Git plugins, and an account that can create and configure jobs.
- A GitHub account and access to the [Java Maven starter repository](https://github.com/WaqasSaleem47/java-maven-app/tree/jenkins-jobs).

## Task List

- [Task 1: Create a Jenkins Pipeline from Git](#task-1-create-a-jenkins-pipeline-from-git)
- [Task 2: Continue](#task-2-continue)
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
4. Save readable, unedited PNGs inside `Labs/Lab13/screenshots/` with the exact filenames below.
5. Keep passwords and access tokens out of your screenshots and submission.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab13` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Task 1 requires these five screenshots. Save them in `Labs/Lab13/screenshots/`:

```text
task1_pipeline_script_sandbox.png
task1_pipeline_scm_config.png
task1_missing_jenkinsfile.png
task1_jenkinsfile_on_github.png
task1_pipeline_success.png
```

## Getting Started

Copy this lab's `README.md` and `assets/` into `Labs/Lab13/` in your existing `DevOps` repository. On your assigned Ubuntu server, create the directory for your evidence:

```bash
mkdir -p ~/DevOps/Labs/Lab13/screenshots
```

If your checkout is stored somewhere else, use its actual path.

---

## Task 1: Create a Jenkins Pipeline from Git

### Create the Pipeline Job and Load Hello World

1. Open the Jenkins dashboard and select **New Item**. Enter `my-pipeline`, select **Pipeline**, and click **OK**.

2. In **Pipeline**, set **Definition** to **Pipeline script**. Open **try sample Pipeline…** and select **Hello World**.

   ![Jenkins Pipeline script definition and the sample Pipeline menu](assets/01-pipeline-script-definition.webp)

3. Make sure **Use Groovy Sandbox** is checked.

   ![Jenkins Pipeline script editor with Use Groovy Sandbox checked](assets/02-hello-world-sandbox.webp)

   - Screenshot as `task1_pipeline_script_sandbox.png` — show the Hello World script and the checked **Use Groovy Sandbox** option.

   Select **Save**.

### Configure Git and Observe the First Build

4. On GitHub, fork the [starter repository](https://github.com/WaqasSaleem47/java-maven-app) to your own account. Clear **Copy the main branch only** when creating the fork so it includes `jenkins-jobs`. If you already have your own copy with that branch, use it. Open `jenkins-jobs` in your copy and check that there is no `Jenkinsfile` at the repository root before the first build.

5. Open **my-pipeline → Configure → Pipeline**. Use the settings below. The reference screenshot shows the instructor's URL, `https://github.com/WaqasSaleem47/java-maven-app.git`. Use your own copy's HTTPS URL so you can commit the `Jenkinsfile` to the same branch Jenkins builds.

   | Setting | Value |
   | --- | --- |
   | Definition | **Pipeline script from SCM** |
   | SCM | **Git** |
   | Repository URL | `https://github.com/YOUR_GITHUB_USERNAME/java-maven-app.git` |
   | Credentials | **- none -** for a public repository; select your saved GitHub credentials if your repository is private |
   | Branch Specifier | `*/jenkins-jobs` |
   | Script Path | `Jenkinsfile` |

   ![Git settings from the demo showing the starter repository and the jenkins-jobs branch](assets/03-scm-git-settings.webp)

   - Screenshot as `task1_pipeline_scm_config.png` — show the Git repository URL and branch specifier.

6. Select **Save → Build Now**. Open the build's **Console Output**. Jenkins expects a file named `Jenkinsfile` at the root of `jenkins-jobs`. Since the file is missing, look for `ERROR: Unable to find Jenkinsfile` and `Finished: FAILURE`.

   ![Jenkins console showing that the Jenkinsfile is missing and the build failed](assets/04-missing-jenkinsfile.webp)

   - Screenshot as `task1_missing_jenkinsfile.png` — show the missing-file error and the failed result.

### Add the Jenkinsfile and Run the Pipeline Again

7. On GitHub, open the `jenkins-jobs` branch of the repository you configured. From the repository root, select **Add file → Create new file** and name the file `Jenkinsfile` with no extension. Paste the following code:

   ```groovy
   pipeline {
     agent any
     stages {
       stage('Build') {
         steps { echo 'building the application...' }
       }
       stage('Test') {
         steps { echo 'testing the application...' }
       }
       stage('Deploy') {
         steps { echo 'deploying the application...' }
       }
     }
   }
   ```

   ![Example Jenkinsfile being created at the root of the jenkins-jobs branch on GitHub](assets/05-jenkinsfile-on-github.webp)

   Select **Commit changes** and commit directly to `jenkins-jobs`. Open the committed file on GitHub.

   - Screenshot as `task1_jenkinsfile_on_github.png` — show the committed `Jenkinsfile` on the `jenkins-jobs` branch with all three stages visible.

8. Return to **my-pipeline** and select **Build Now** again. Open the new build. In **Pipeline Overview**, check that **Checkout SCM**, **Build**, **Test**, and **Deploy** completed successfully. If that view is unavailable, open **Console Output** and look for all three stage messages and `Finished: SUCCESS`. The three stages print messages for this exercise.

   ![Successful Jenkins Pipeline Overview showing repository checkout and all three stages](assets/06-pipeline-success.webp)

   - Screenshot as `task1_pipeline_success.png` — show the successful checkout and stages in **Pipeline Overview** or the stage messages and successful result in **Console Output**.

**Screenshot Required:**

- `task1_pipeline_script_sandbox.png`
- `task1_pipeline_scm_config.png`
- `task1_missing_jenkinsfile.png`
- `task1_jenkinsfile_on_github.png`
- `task1_pipeline_success.png`

---

## Task 2: Continue

Task 2 will be added later.

---

## Summary

You created `my-pipeline`, loaded the Hello World sample, and switched the job to Git. You used the build log to identify a missing `Jenkinsfile`, committed it to `jenkins-jobs`, and confirmed that Jenkins checked out the branch and ran each stage.

## Final Submission Checklist

- [ ] I created `my-pipeline` as a Pipeline job and captured the Hello World sample with **Use Groovy Sandbox** checked.
- [ ] I configured **Pipeline script from SCM** with Git, `*/jenkins-jobs`, and the script path `Jenkinsfile`.
- [ ] I captured the first build's missing-file error and committed a root `Jenkinsfile` to `jenkins-jobs`.
- [ ] The next build completed the **Build**, **Test**, and **Deploy** stages successfully.
- [ ] All five Task 1 screenshots use the exact filenames in `Labs/Lab13/screenshots/` and show no secret values.
- [ ] `Lab13_Solution.pdf` contains my identity, captions, and the required evidence in step order.
- [ ] My `Labs/Lab13` directory is visible in my `DevOps` repository on GitHub.

## Submission

Save the PDF as `Labs/Lab13/Lab13_Solution.pdf`. Include your full name, registration number, and GitHub username. Add a short caption below each screenshot and keep the original screenshots in `Labs/Lab13/screenshots/`.

If your student repository ignores PDFs, stage the solution file with `git add -f Labs/Lab13/Lab13_Solution.pdf`.

Submit the URL of your own `DevOps/Labs/Lab13` directory.

## Official References

- [Jenkins: Getting started with Pipeline](https://www.jenkins.io/doc/book/pipeline/getting-started/)
- [Jenkins: Using a Jenkinsfile](https://www.jenkins.io/doc/book/pipeline/jenkinsfile/)
- [Jenkins: Groovy Sandbox and script approval](https://www.jenkins.io/doc/book/managing/script-approval/)
- [Jenkins: Pipeline Graph View](https://plugins.jenkins.io/pipeline-graph-view/)
- [GitHub: Fork a repository](https://docs.github.com/en/pull-requests/how-tos/work-with-forks/fork-a-repo)
- [GitHub: Create a file in a repository](https://docs.github.com/en/repositories/working-with-files/managing-files/creating-new-files)
