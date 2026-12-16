# Lab 12: Install and Configure Jenkins with Docker

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab12`  
**Screenshot directory:** `Labs/Lab12/screenshots`

Run Jenkins LTS in Docker, locate the initial administrator password from the container and its named volume, and finish the Jenkins setup wizard. Then explore the dashboard, management settings, and available item types.

```text
DevOps/
└── Labs/
    └── Lab12/
        ├── README.md
        ├── Lab12_Solution.pdf
        ├── assets/                  # Jenkins setup examples
        └── screenshots/
            ├── task1_jenkins_running.png
            ├── task1_jenkins_unlock.png
            ├── task1_jenkins_volume.png
            ├── task1_jenkins_suggested_plugins.png
            ├── task1_jenkins_plugin_installation.png
            ├── task1_jenkins_first_admin.png
            ├── task1_jenkins_dashboard.png
            ├── task1_jenkins_management.png
            └── task1_jenkins_item_types.png
```

The images in `assets/` illustrate the steps. The labels and layout may vary by Jenkins version. Use your own Ubuntu server's IP address and capture your own work.

## Lab Objective

- Start Jenkins in a container and access it through host port `8000`.
- Trace `/var/jenkins_home` inside the container to the `jenkins_home` volume on Ubuntu.
- Unlock Jenkins, install the suggested plugins, and create an administrator account.
- Locate system, security, and plugin settings and identify the available job types.

## Prerequisites

- Your assigned Ubuntu server with [Docker installed](../Lab07/README.md#task-1-install-docker-and-docker-compose), and a browser that can reach the server.
- Free host ports `8000` and `50000`, and a fresh Jenkins setup for the first-run wizard. If the server already has an initialized Jenkins installation or volume, use a fresh lab environment.
- Network access to pull `jenkins/jenkins:lts` and download plugins. Use the assigned lab network for the setup wizard.

## Task List

- [Task 1: Install Jenkins and Complete Initial Setup](#task-1-install-jenkins-and-complete-initial-setup)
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
4. Save readable, unedited PNGs inside `Labs/Lab12/screenshots/` with the exact filenames below.
5. Keep the initial Jenkins password, the administrator password, and other credentials out of the submission. Capture password forms before entering credentials. View the startup logs and password file contents privately.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab12` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Lab 12 requires these 9 guided-task screenshots. Save them inside `Labs/Lab12/screenshots/` using the exact filenames below:

```text
task1_jenkins_running.png
task1_jenkins_unlock.png
task1_jenkins_volume.png
task1_jenkins_suggested_plugins.png
task1_jenkins_plugin_installation.png
task1_jenkins_first_admin.png
task1_jenkins_dashboard.png
task1_jenkins_management.png
task1_jenkins_item_types.png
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
   docker ps --filter name=jenkins
   ```

   - Screenshot as `task1_jenkins_running.png` — show the launch command, the running `jenkins` container, and both port mappings.

   Check startup in your terminal:

   ```bash
   docker logs jenkins
   ```

   Wait for Jenkins to finish starting. Read these logs privately because the initial setup password can appear in them. Clear the password from view before taking any further screenshot.

2. Open `http://<server-ip>:8000` in your browser, replacing `<server-ip>` with your assigned Ubuntu server's IP address. The first visit opens **Unlock Jenkins**.

   ![Unlock Jenkins page with the administrator password field empty](assets/01-jenkins-unlock.webp)

   - Screenshot as `task1_jenkins_unlock.png` — show the unlock page and address bar before entering the password.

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

   - Screenshot as `task1_jenkins_suggested_plugins.png` — show the Customize Jenkins page before selecting the suggested plugins.

   Select **Install suggested plugins** and wait while Jenkins downloads and installs them automatically.

   ![Jenkins showing suggested plugins being installed](assets/03-jenkins-plugin-installation.webp)

   - Screenshot as `task1_jenkins_plugin_installation.png` — show the suggested plugin installation progress or completion.

6. On **Create First Admin User**, capture the form while it is blank.

   ![Create First Admin User form before entering account details](assets/04-jenkins-first-admin.webp)

   - Screenshot as `task1_jenkins_first_admin.png` — show the empty first administrator form before entering account details.

   Enter your username, password, full name, and email, and select **Save and Continue**. If **Instance Configuration** appears, confirm the Jenkins URL is `http://<server-ip>:8000/` for your lab server. Select **Save and Finish**, then **Start using Jenkins**.

7. Open the Jenkins dashboard. Sign in with the new administrator account if Jenkins prompts you.

   ![Jenkins dashboard after successful sign-in](assets/05-jenkins-dashboard.webp)

   - Screenshot as `task1_jenkins_dashboard.png` — show the Jenkins dashboard after signing in to your instance.

8. Open **Manage Jenkins**. Locate the system configuration, security, and plugin options. Your version may show **System**, **Security**, and **Plugins** where the example shows older labels.

   ![Manage Jenkins overview showing system configuration, security, and plugin options](assets/06-jenkins-management.webp)

   - Screenshot as `task1_jenkins_management.png` — show the Manage Jenkins page and the relevant options.

9. Return to the dashboard and select **New Item**. Locate **Freestyle project**, **Pipeline**, **Multibranch Pipeline**, and **Folder**. Leave the page without creating an item for now.

   ![New Item page with Freestyle project, Pipeline, Folder, and Multibranch Pipeline](assets/07-jenkins-new-item-types.webp)

   - Screenshot as `task1_jenkins_item_types.png` — show the New Item page with the four item types visible.

**Screenshot Required:**

- `task1_jenkins_running.png`
- `task1_jenkins_unlock.png`
- `task1_jenkins_volume.png`
- `task1_jenkins_suggested_plugins.png`
- `task1_jenkins_plugin_installation.png`
- `task1_jenkins_first_admin.png`
- `task1_jenkins_dashboard.png`
- `task1_jenkins_management.png`
- `task1_jenkins_item_types.png`

---

## Task 2: Continue

Task 2 will be added later.

---

## Summary

You started Jenkins in Docker, verified that its home directory uses a named volume, and completed setup with the suggested plugins and a new administrator. You explored the management pages and available job types.

## Final Submission Checklist

- [ ] Jenkins runs on my assigned Ubuntu server and opens on port `8000`.
- [ ] I found the same initial password through the container and the `jenkins_home` volume.
- [ ] The suggested plugins are installed, and I can open the dashboard with my administrator account.
- [ ] I found the management settings and all four required item types.
- [ ] All 9 screenshots use the exact filenames in `Labs/Lab12/screenshots/`, with no password values in view.
- [ ] `Lab12_Solution.pdf` contains my identity, captions, and the required evidence in step order.
- [ ] My `Labs/Lab12` directory is visible in my `DevOps` repository on GitHub.

## Submission

Save the PDF as `Labs/Lab12/Lab12_Solution.pdf`. Include your full name, registration number, and GitHub username. Add a short caption below each screenshot and keep the original screenshots in `Labs/Lab12/screenshots/`.

If your student repository ignores PDFs, stage the solution file with `git add -f Labs/Lab12/Lab12_Solution.pdf`.

Submit the URL of your own `DevOps/Labs/Lab12` directory.

## Official References

- [Jenkins: Install Jenkins with Docker and complete the setup wizard](https://www.jenkins.io/doc/book/installing/docker/)
- [Jenkins: Manage Jenkins](https://www.jenkins.io/doc/book/managing/)
- [Docker CLI: Inspect a volume](https://docs.docker.com/reference/cli/docker/volume/inspect/)
- [Docker: Publish a container port](https://docs.docker.com/engine/network/port-publishing/)
