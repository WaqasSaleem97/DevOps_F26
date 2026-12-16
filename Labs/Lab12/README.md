# Lab 12: Install and Configure Jenkins with Docker

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab12`  
**Screenshot directory:** `Labs/Lab12/screenshots`

Run Jenkins LTS in Docker, locate the initial administrator password from the container and its named volume, and finish the Jenkins setup wizard. Then configure Maven and Node.js, and use Freestyle jobs to check tool versions and trigger a second job automatically.

```text
DevOps/
└── Labs/
    └── Lab12/
        ├── README.md
        ├── Lab12_Solution.pdf
        ├── assets/                  # Jenkins setup examples
        └── screenshots/
            ├── task1_jenkins_running.png
            ├── task1_jenkins_volume.png
            ├── task1_jenkins_dashboard.png
            ├── task2_jenkins_maven.png
            ├── task2_jenkins_nodejs_plugin.png
            ├── task2_jenkins_nodejs_tool.png
            ├── task2_nodejs_versions.png
            ├── task3_maven_console.png
            ├── task3_npm_console.png
            ├── task3_downstream_trigger.png
            └── task3_nodejs_console.png
```

The images in `assets/` illustrate the steps. The labels and layout may vary by Jenkins version. Use your own Ubuntu server's IP address and capture your own work.

## Lab Objective

- Start Jenkins in a container and access it through host port `8000`.
- Trace `/var/jenkins_home` inside the container to the `jenkins_home` volume on Ubuntu.
- Unlock Jenkins, install the suggested plugins, and create an administrator account.
- Locate system, security, and plugin settings and identify the available job types.
- Configure Maven and a Node.js installation in Jenkins, and verify Node.js and npm installed inside the container.
- Run Maven and shell steps in Freestyle jobs, then verify that one successful job triggers another.

## Prerequisites

- Your assigned Ubuntu server with [Docker installed](../Lab07/README.md#task-1-install-docker-and-docker-compose), and a browser that can reach the server.
- Free host ports `8000` and `50000`, and a fresh Jenkins setup for the first-run wizard. If the server already has an initialized Jenkins installation or volume, use a fresh lab environment.
- Network access to pull `jenkins/jenkins:lts`, download plugins, and reach the NodeSource package repository. Use the assigned lab network for the setup wizard.

## Task List

- [Task 1: Install Jenkins and Complete Initial Setup](#task-1-install-jenkins-and-complete-initial-setup)
- [Task 2: Configure Maven and Node.js in Jenkins](#task-2-configure-maven-and-nodejs-in-jenkins)
- [Task 3: Create and Chain Freestyle Jobs](#task-3-create-and-chain-freestyle-jobs)
- [Task 4: Continue](#task-4-continue)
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
4. Save readable, unedited PNGs inside `Labs/Lab12/screenshots/` with the exact filenames below.
5. Keep the initial Jenkins password, the administrator password, and other credentials out of the submission. View the startup logs and password file contents privately.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab12` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Lab 12 requires these 11 guided-task screenshots. Save them inside `Labs/Lab12/screenshots/` using the exact filenames below:

```text
task1_jenkins_running.png
task1_jenkins_volume.png
task1_jenkins_dashboard.png
task2_jenkins_maven.png
task2_jenkins_nodejs_plugin.png
task2_jenkins_nodejs_tool.png
task2_nodejs_versions.png
task3_maven_console.png
task3_npm_console.png
task3_downstream_trigger.png
task3_nodejs_console.png
```

## Getting Started

Copy this lab's `README.md` and `assets/` into `Labs/Lab12/` in your existing `DevOps` repository. On your assigned Ubuntu server, create the directory for your evidence:

```bash
mkdir -p ~/DevOps/Labs/Lab12/screenshots
```

If your checkout is stored somewhere else, use its actual path. Run the Docker commands on Ubuntu.

---

## Task 1: Install Jenkins and Complete Initial Setup

1. Start the Jenkins LTS container:

   ```bash
   docker run -d --name jenkins \
     -p 8000:8080 -p 50000:50000 \
     -v jenkins_home:/var/jenkins_home \
     --restart unless-stopped \
     jenkins/jenkins:lts
   ```

   Docker maps host port `8000` to Jenkins' web port `8080`. Port `50000` is mapped for inbound agents, and the named volume stores Jenkins home.

   ```bash
   docker ps | grep jenkins
   ```

   - Screenshot as `task1_jenkins_running.png` — show both `docker run` and `docker ps | grep jenkins` in one screenshot, including the output that shows the running container and both port mappings.

   Check startup in your terminal:

   ```bash
   docker logs jenkins
   ```

   Wait for Jenkins to finish starting. Read these logs privately because the initial setup password can appear in them. Clear the password from view before taking any further screenshot.

2. Open `http://<server-ip>:8000` in your browser, replacing `<server-ip>` with your assigned Ubuntu server's IP address. The first visit opens **Unlock Jenkins**.

   ![Unlock Jenkins page with the administrator password field empty](assets/01-jenkins-unlock.webp)

3. Open an interactive shell inside the container:

   ```bash
   docker exec -it jenkins bash
   ```

   Read the initial administrator password privately:

   ```bash
   cat /var/jenkins_home/secrets/initialAdminPassword
   ```

   Keep the value for the unlock form. Do not paste it into the terminal or capture it in a screenshot. Return to the Ubuntu host:

   ```bash
   exit
   ```

   Clear the password from the visible terminal before taking the volume screenshot.

4. On Ubuntu, inspect the named volume and find its `Mountpoint`:

   ```bash
   docker volume inspect jenkins_home
   ```

   On a standard Ubuntu Docker installation, the mount point is `/var/lib/docker/volumes/jenkins_home/_data`. If your output shows a different path, substitute that path below. Use the following commands to find the `secrets` directory and the `initialAdminPassword` filename:

   ```bash
   sudo ls /var/lib/docker/volumes/jenkins_home/_data
   ```

   ```bash
   sudo ls /var/lib/docker/volumes/jenkins_home/_data/secrets
   ```

   - Screenshot as `task1_jenkins_volume.png` — show the volume mount point and directory listings with the `initialAdminPassword` filename. Make sure any earlier password output is out of view.

   Read the file on the host and confirm it contains the same value as the file inside the container:

   ```bash
   sudo cat /var/lib/docker/volumes/jenkins_home/_data/secrets/initialAdminPassword
   ```

   Keep the output private. Finish both password checks before unlocking Jenkins.

5. Paste the initial password into the browser's **Administrator password** field and select **Continue**. On **Customize Jenkins**, locate **Install suggested plugins**.

   ![Customize Jenkins screen with the Install suggested plugins option](assets/02-jenkins-suggested-plugins.webp)

   Select **Install suggested plugins** and wait while Jenkins downloads and installs them automatically.

   ![Jenkins showing suggested plugins being installed](assets/03-jenkins-plugin-installation.webp)

6. On **Create First Admin User**, create your Jenkins administrator account.

   ![Create First Admin User form before entering account details](assets/04-jenkins-first-admin.webp)

   Enter your username, password, full name, and email, and select **Save and Continue**. If **Instance Configuration** appears, confirm the Jenkins URL is `http://<server-ip>:8000/` for your lab server. Select **Save and Finish**, then **Start using Jenkins**.

7. Open the Jenkins dashboard. Sign in with the new administrator account if Jenkins prompts you.

   ![Jenkins dashboard after successful sign-in](assets/05-jenkins-dashboard.webp)

   - Screenshot as `task1_jenkins_dashboard.png` — show the Jenkins dashboard after signing in to your instance.

8. Open **Manage Jenkins**. Locate the system configuration, security, and plugin options. Your version may show **System**, **Security**, and **Plugins** where the example shows older labels.

   ![Manage Jenkins overview showing system configuration, security, and plugin options](assets/06-jenkins-management.webp)

9. Return to the dashboard and select **New Item**. Locate **Freestyle project**, **Pipeline**, **Multibranch Pipeline**, and **Folder**. Leave the page without creating an item for now.

   ![New Item page with Freestyle project, Pipeline, Folder, and Multibranch Pipeline](assets/07-jenkins-new-item-types.webp)

**Screenshot Required:**

- `task1_jenkins_running.png`
- `task1_jenkins_volume.png`
- `task1_jenkins_dashboard.png`

---

## Task 2: Configure Maven and Node.js in Jenkins

### Jenkins Plugin and UI

1. Open **Manage Jenkins → Tools** (called **Global Tool Configuration** in the example).

   ![Jenkins Global Tool Configuration page](assets/08-jenkins-global-tool-configuration.webp)

   In the **Maven** section, select **Add Maven**. Enter `maven-3` as the name, keep **Install automatically** selected, and choose an available Maven `3.9.x` version under **Install from Apache**. Select **Save**.

   ![Adding a named Maven installation and selecting a version](assets/09-jenkins-add-maven.webp)

   - Screenshot as `task2_jenkins_maven.png` — reopen **Tools** and show the saved Maven installation name and version.

2. Open **Manage Jenkins → Plugins** (called **Manage Plugins** in the example).

   ![Manage Jenkins page with the Manage Plugins option](assets/10-jenkins-manage-plugins.webp)

   Open **Available plugins**, search for **NodeJS**, select the **NodeJS** plugin, and choose **Install**. Wait for installation to finish. If the plugin is already installed, find it under **Installed plugins**.

   ![Plugin Manager showing the NodeJS plugin in the search results](assets/11-jenkins-find-nodejs-plugin.webp)

   - Screenshot as `task2_jenkins_nodejs_plugin.png` — show the **NodeJS** plugin under **Installed plugins**.

3. Return to **Manage Jenkins → Tools**. Under **NodeJS installations**, select **Add NodeJS**. Enter `my-nodejs` as the name, keep **Install automatically** selected, choose an available Node.js `26.x` release under **Install from nodejs.org**, and select **Save**.

   ![Adding a named NodeJS installation and selecting a version](assets/12-jenkins-add-nodejs.webp)

   - Screenshot as `task2_jenkins_nodejs_tool.png` — reopen **Tools** and show the saved NodeJS installation name and version.

Jenkins installs a configured tool when a job first uses it.

### Install Directly on the Server

1. From your assigned Ubuntu server, open a root shell inside the running Jenkins container:

   ```bash
   docker exec -u 0 -it jenkins bash
   ```

2. Run the remaining commands inside that container. Update the package index and install `curl`:

   ```bash
   apt update && apt install -y curl
   ```

   Download the NodeSource setup script for Node.js 26:

   ```bash
   curl -fsSL https://deb.nodesource.com/setup_26.x \
     -o nodesource_setup.sh
   ```

   Run the script to add the NodeSource package repository:

   ```bash
   bash nodesource_setup.sh
   ```

   Install Node.js:

   ```bash
   apt install -y nodejs
   ```

3. Check both versions inside the container:

   ```bash
   node --version
   npm --version
   ```

   - Screenshot as `task2_nodejs_versions.png` — show both commands and their version output in one terminal screenshot. `node --version` should report `v26.x.x`.

   Type `exit` to return to your Ubuntu shell. This installation is available inside the running Jenkins container. If you recreate that container from the original Jenkins image, repeat the command-line installation.

**Screenshot Required:**

- `task2_jenkins_maven.png`
- `task2_jenkins_nodejs_plugin.png`
- `task2_jenkins_nodejs_tool.png`
- `task2_nodejs_versions.png`

---

## Task 3: Create and Chain Freestyle Jobs

Use the Jenkins instance from Tasks 1 and 2. The shell steps below use the Node.js and npm installation inside the Jenkins container. The build numbers, versions, and installation paths in your console may differ from the examples.

### Create and Run `1st-Job`

1. From the Jenkins dashboard, select **New Item**, enter `1st-Job`, choose **Freestyle project**, and select **OK**.

   ![Creating the 1st-Job Freestyle project](assets/13-jenkins-new-first-job.webp)

2. In **Build Steps**, select **Add build step → Invoke top-level Maven targets**.

   ![Add build step menu with Invoke top-level Maven targets](assets/14-jenkins-add-maven-build-step.webp)

   In **Maven Version**, select `maven-3`, the installation you named in Task 2. The example uses `maven-3.9.9`. In **Goals**, enter `--version`, then select **Save**.

   ![Maven installation selected and --version entered in Goals](assets/15-jenkins-maven-version-goal.webp)

3. On the `1st-Job` page, select **Build Now**.

   ![1st-Job page with the Build Now action](assets/16-jenkins-build-first-job-maven.webp)

   Under **Builds**, open the menu beside the latest build and select **Console Output**.

   ![Console Output in the Maven build menu](assets/17-jenkins-open-maven-console.webp)

   Find the `Apache Maven` version, the `Maven home` path, and `Finished: SUCCESS`.

   ![Maven version, Maven home, and a successful build in the console](assets/18-jenkins-maven-console-output.webp)

   - Screenshot as `task3_maven_console.png` — show the Maven version, `Maven home` path, and successful build in the console.

4. Return to `1st-Job` and select **Configure**.

   ![Configure action on the 1st-Job page](assets/19-jenkins-configure-first-job.webp)

   Keep the Maven step. Under **Build Steps**, select **Add build step → Execute shell**.

   ![Execute shell selected below the Maven build step](assets/20-jenkins-add-execute-shell-step.webp)

   Enter the following in **Command**, then select **Save**:

   ```bash
   npm --version
   ```

   ![npm --version in the Execute shell command field](assets/21-jenkins-npm-version-command.webp)

5. Select **Build Now** again.

   ![Build Now action for rerunning 1st-Job](assets/22-jenkins-build-first-job-npm.webp)

   Open **Console Output** for the new build.

   ![Console Output in the latest build menu](assets/23-jenkins-open-npm-console.webp)

   Check that the build prints the Maven information first, then the npm version, and finishes successfully.

   ![Successful console output showing the Maven and npm versions](assets/24-jenkins-npm-console-output.webp)

   - Screenshot as `task3_npm_console.png` — show the `npm --version` command, its output, and `Finished: SUCCESS` in the latest build log.

### Create and Trigger `2nd-Job`

1. From the dashboard, select **New Item**, enter `2nd-Job`, choose **Freestyle project**, and select **OK**.

   ![Creating the 2nd-Job Freestyle project](assets/25-jenkins-new-second-job.webp)

2. Under **Build Steps**, select **Add build step → Execute shell**. Enter this command in **Command**:

   ```bash
   nodejs --version
   ```

   ![nodejs --version in the Execute shell command field](assets/26-jenkins-nodejs-version-command.webp)

   Select **Save**. Leave `2nd-Job` unbuilt so that its first run is triggered by `1st-Job`.

3. Open `1st-Job` and select **Configure**. In **Post-build Actions**, select **Add post-build action → Build other projects**.

   ![Build other projects in the post-build action menu](assets/27-jenkins-add-build-other-projects.webp)

   In **Projects to build**, select `2nd-Job`. Choose **Trigger only if build is stable** and select **Save**.

   ![2nd-Job selected with Trigger only if build is stable](assets/28-jenkins-set-downstream-trigger.webp)

   - Screenshot as `task3_downstream_trigger.png` — show the `2nd-Job` selection and the **Trigger only if build is stable** setting.

4. Return to the dashboard, open the menu beside `1st-Job`, and choose **Build Now**.

   ![Build Now in the 1st-Job dashboard menu](assets/29-jenkins-build-first-job-dashboard.webp)

   Wait for `1st-Job` to succeed. Jenkins then queues and runs `2nd-Job` automatically. Check the dashboard for the results of both jobs.

   ![Successful builds for 1st-Job and 2nd-Job in the dashboard](assets/30-jenkins-both-jobs-successful.webp)

5. Open the latest build of `2nd-Job` and select **Console Output**. Find `Started by upstream project "1st-Job"`, the Node.js version, and `Finished: SUCCESS`.

   ![2nd-Job console showing the upstream project, Node.js version, and success](assets/31-jenkins-nodejs-downstream-console.webp)

   If the console says `nodejs: not found`, change the shell command in `2nd-Job` to `node --version`, the command you verified in Task 2. Save it, then run **Build Now** on `1st-Job` again.

   - Screenshot as `task3_nodejs_console.png` — show the upstream `1st-Job` message, the Node.js version, and the successful result in the same console.

**Screenshot Required:**

- `task3_maven_console.png`
- `task3_npm_console.png`
- `task3_downstream_trigger.png`
- `task3_nodejs_console.png`

---

## Task 4: Continue

Task 4 will be added later.

---

## Summary

You started Jenkins in Docker, verified that its home directory uses a named volume, and completed setup with the suggested plugins and a new administrator. You explored the management pages and available job types, configured Maven and Node.js in Jenkins, and verified Node.js and npm in the container. Then you created Freestyle jobs, checked their console output, and confirmed that `1st-Job` automatically triggered `2nd-Job` after a successful build.

## Final Submission Checklist

- [ ] Jenkins runs on my assigned Ubuntu server and opens on port `8000`.
- [ ] I found the same initial password through the container and the `jenkins_home` volume.
- [ ] The suggested plugins are installed, and I can open the dashboard with my administrator account.
- [ ] I found the management settings and all four required item types.
- [ ] I saved the Maven and Node.js tool configurations, installed the NodeJS plugin, and checked Node.js and npm inside the container.
- [ ] I verified the Maven and npm versions in `1st-Job` and confirmed that the automatically triggered `2nd-Job` printed its Node.js version.
- [ ] All 11 screenshots use the exact filenames in `Labs/Lab12/screenshots/`, with no password values in view.
- [ ] `Lab12_Solution.pdf` contains my identity, captions, and the required evidence in step order.
- [ ] My `Labs/Lab12` directory is visible in my `DevOps` repository on GitHub.

## Submission

Save the PDF as `Labs/Lab12/Lab12_Solution.pdf`. Include your full name, registration number, and GitHub username. Add a short caption below each screenshot and keep the original screenshots in `Labs/Lab12/screenshots/`.

If your student repository ignores PDFs, stage the solution file with `git add -f Labs/Lab12/Lab12_Solution.pdf`.

Submit the URL of your own `DevOps/Labs/Lab12` directory.

## Official References

- [Jenkins: Install Jenkins with Docker and complete the setup wizard](https://www.jenkins.io/doc/book/installing/docker/)
- [Jenkins: Manage Jenkins](https://www.jenkins.io/doc/book/managing/)
- [Jenkins: Manage tools](https://www.jenkins.io/doc/book/managing/tools/)
- [Jenkins: Trigger downstream jobs with BuildTrigger](https://javadoc.jenkins.io/hudson/tasks/BuildTrigger.html)
- [Node.js: Command-line options](https://nodejs.org/api/cli.html)
- [Jenkins: Manage plugins](https://www.jenkins.io/doc/book/managing/plugins/)
- [Jenkins: NodeJS plugin](https://plugins.jenkins.io/nodejs/)
- [NodeSource: Node.js distributions](https://deb.nodesource.com/)
- [Docker CLI: Inspect a volume](https://docs.docker.com/reference/cli/docker/volume/inspect/)
- [Docker: Publish a container port](https://docs.docker.com/engine/network/port-publishing/)
