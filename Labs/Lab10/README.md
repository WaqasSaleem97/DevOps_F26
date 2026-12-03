# Lab 10: Run and Connect Containers with Docker Compose

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab10`  
**Screenshot directory:** `Labs/Lab10/screenshots`

Use one Compose file to start Ubuntu and NGINX. Reach NGINX by its container name from Ubuntu and by port `9000` from your browser.

```text
DevOps/
└── Labs/
    └── Lab10/
        ├── README.md
        ├── Lab10_Solution.pdf
        ├── compose.yaml
        └── screenshots/
            ├── task1_compose_yaml.png
            ├── task1_compose_ps.png
            ├── task1_nginx_curl.png
            ├── task1_nginx_ping.png
            └── task1_nginx_webpage.png
```

The instructor supplies this README. Create your own Compose file, screenshots, and solution PDF.

## Lab Objective

- Start and inspect two services with Docker Compose.
- Keep an Ubuntu container running and open an interactive Bash shell in it.
- Reach NGINX on the Compose network and through a published host port.

## Prerequisites

- Docker and Docker Compose installed on your assigned Ubuntu server. If they are missing, follow [Lab 7, Task 1](../Lab07/README.md#task-1-install-docker-and-docker-compose).
- Port `9000` available on the Ubuntu server and reachable from your browser.

## Task List

- [Task 1: Start Ubuntu and NGINX with Compose](#task-1-start-ubuntu-and-nginx-with-compose)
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

   The comparison is case-insensitive, but the spelling must match the `user_name` registered in the Student Marks Portal.

2. For terminal evidence, show your `YourGitHubUsername@ubuntu` prompt, the required commands and their output. For browser evidence, show the page and its address bar with your Ubuntu terminal prompt visible beside it.
3. Follow the screenshot instruction directly below each step. When a step asks for multiple commands in one screenshot, keep those commands and their relevant outputs together.
4. Save your screenshots inside `Labs/Lab10/screenshots/`.
5. Use the exact filenames and capitalization given below.
6. Keep the terminal text clear and readable.
7. Keep your screenshots unedited, with the required commands and their relevant output visible.
8. Do not expose real passwords, access tokens, private keys or other secrets.
9. Capture your own work. Do not copy or reuse another student's screenshots.
10. Commit and push your complete `Labs/Lab10` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Task 1 requires these 5 guided-task screenshots. Save them inside `Labs/Lab10/screenshots/` using the exact filenames below:

```text
task1_compose_yaml.png
task1_compose_ps.png
task1_nginx_curl.png
task1_nginx_ping.png
task1_nginx_webpage.png
```

---

## Getting Started

In your existing `DevOps` repository, create the Lab 10 screenshot directory and enter the lab directory:

```bash
cd ~/DevOps
```

```bash
mkdir -p Labs/Lab10/screenshots
```

```bash
cd Labs/Lab10
```

---

## Task 1: Start Ubuntu and NGINX with Compose

1. Create `compose.yaml` in `Labs/Lab10/` with the following contents:

   ```yaml
   services:
     ubuntu:
       image: ubuntu:latest
       container_name: ubuntu_container
       tty: true
       command: ["sleep", "infinity"]

     nginx:
       image: nginx:latest
       container_name: nginx_container
       ports:
         - "9000:80"
   ```

   `sleep infinity` keeps the Ubuntu container running between shell sessions. `9000:80` maps port `9000` on the server to port `80` in NGINX.

   - Screenshot as `task1_compose_yaml.png`, showing the full `compose.yaml` file and your Ubuntu terminal prompt.

2. Start the services:

   ```bash
   docker compose up
   ```

   Leave this terminal open. Open a second terminal on the same Ubuntu server and go to `~/DevOps/Labs/Lab10` for the remaining commands.

3. Check that both containers are running:

   ```bash
   docker compose ps
   ```

   - Screenshot as `task1_compose_ps.png`, showing `ubuntu_container` and `nginx_container` running and the `9000` port mapping.

4. Open a Bash shell inside `ubuntu_container`:

   ```bash
   docker exec -it ubuntu_container /bin/bash
   ```

   Inside the container, install `ping` and `curl`:

   ```bash
   apt update && apt install -y iputils-ping curl
   ```

   For the next two screenshots, keep the host prompt from the `docker exec` command visible, or place an Ubuntu host terminal beside the container shell.

5. From inside Ubuntu, request the NGINX page by container name:

   ```bash
   curl http://nginx_container
   ```

   - Screenshot as `task1_nginx_curl.png`, showing the command and the HTML for the NGINX welcome page.

6. Still inside Ubuntu, ping the NGINX container:

   ```bash
   ping nginx_container
   ```

   After a few replies, press **Ctrl+C** to stop the ping.

   - Screenshot as `task1_nginx_ping.png`, showing the command and successful replies.

7. At the container shell prompt, press **Ctrl+P**, then **Ctrl+Q**, to detach. The Ubuntu container stays running. Keep the first terminal running `docker compose up`.

8. In your browser, open `http://<server-ip>:9000`. Replace `<server-ip>` with the IP address of your Ubuntu server. You should see the NGINX welcome page.

   - Screenshot as `task1_nginx_webpage.png`, showing the welcome page, the address bar with port `9000`, and your Ubuntu terminal prompt beside the browser.

**Screenshot Required:**

- `task1_compose_yaml.png`
- `task1_compose_ps.png`
- `task1_nginx_curl.png`
- `task1_nginx_ping.png`
- `task1_nginx_webpage.png`

---

## Task 2: Continue

Task 2 will be added later.

---

## Summary

Compose starts both services on a shared network. Ubuntu reaches NGINX by its container name on that network. The browser reaches the same page on the Ubuntu server's published port `9000`.

---

## Final Submission Checklist

- [ ] `compose.yaml` defines both services, keeps Ubuntu running, and publishes NGINX on port `9000`.
- [ ] `docker compose ps` shows both containers running.
- [ ] I captured successful `curl` and `ping` results and the browser welcome page.
- [ ] All 5 screenshots use the exact filenames in `Labs/Lab10/screenshots/`.
- [ ] `Lab10_Solution.pdf` contains my identity, captions, and the required evidence in task order.
- [ ] My `Labs/Lab10` directory is visible on GitHub.

## Submission

Save your Compose file as `Labs/Lab10/compose.yaml` and the solution PDF as `Labs/Lab10/Lab10_Solution.pdf`. Include your full name, registration number, and GitHub username in the PDF, then add the required screenshots in task order with a short caption for each. Keep the original screenshots in `Labs/Lab10/screenshots/`.

If your student repository ignores PDFs, stage the solution file with `git add -f Labs/Lab10/Lab10_Solution.pdf`.

Submit the URL of your own `DevOps/Labs/Lab10` directory.

## Official References

- [Compose service definitions](https://docs.docker.com/reference/compose-file/services/)
- [Start services with Docker Compose](https://docs.docker.com/reference/cli/docker/compose/up/)
- [Networking in Compose](https://docs.docker.com/compose/how-tos/networking/)
- [Open a shell in a running container](https://docs.docker.com/reference/cli/docker/container/exec/)
