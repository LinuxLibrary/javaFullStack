# 08 - Configuration Management with Ansible

## Overview
**Ansible** is an agentless **configuration management** and automation tool.
You describe the desired state of servers in YAML **playbooks** (using modules),
and Ansible connects over **SSH** to make them match — no agent to install on
targets. It handles provisioning, configuration, deployment, and orchestration.

## Why it matters
- Reproducible server configuration instead of manual SSH sessions.
- Agentless (SSH) is simpler than agent-based tools (Chef/Puppet).
- Idempotent modules make repeated runs safe.

---

## Ansible vs Terraform
| Aspect | Ansible | Terraform |
|--------|---------|-----------|
| Focus | configuration of existing servers | provisioning infrastructure |
| Model | procedural-ish tasks (declarative modules) | declarative desired state |
| Transport | SSH (agentless) | provider APIs |
| State | no state file | tracks state |
| Typical use | install/configure software, deploy | create networks/VMs/DBs |

They complement each other: **Terraform provisions**, **Ansible configures**.

```mermaid
flowchart LR
    TF["Terraform: create VM/network"] --> VM["Servers"]
    VM --> Ansible["Ansible: install/config/deploy"]
    Ansible --> Ready["Running app"]
```

---

## Core concepts
| Term | Meaning |
|------|---------|
| **Inventory** | list of hosts/groups (static file or dynamic) |
| **Playbook** | YAML file of plays |
| **Play** | maps hosts → tasks |
| **Task** | one action using a module |
| **Module** | unit of work (`apt`, `copy`, `service`, ...) |
| **Role** | reusable bundle of tasks/templates/handlers/vars |
| **Handler** | task triggered by `notify` (e.g. restart service) |
| **Variable** | parameter (inventory, group_vars, play vars) |
| **Fact** | auto-collected system info (`ansible_facts`) |

---

## Inventory
```ini
# inventory.ini
[web]
web1.example.com
web2.example.com

[db]
db1.example.com ansible_user=ubuntu ansible_ssh_private_key_file=~/.ssh/id_rsa

[all:vars]
ansible_python_interpreter=/usr/bin/python3
```
- Static `.ini`/`.yml` for small setups; **dynamic inventory** plugins (AWS EC2,
  GCP) for cloud.

---

## A playbook
```yaml
---
- name: Configure web servers
  hosts: web
  become: true
  vars:
    app_port: 8080
  tasks:
    - name: Update apt cache
      apt:
        update_cache: true
        cache_valid_time: 3600

    - name: Install nginx
      apt:
        name: nginx
        state: present

    - name: Deploy config
      template:
        src: nginx.conf.j2
        dest: /etc/nginx/sites-available/default
      notify: restart nginx

    - name: Ensure nginx is running
      service:
        name: nginx
        state: started
        enabled: true

  handlers:
    - name: restart nginx
      service:
        name: nginx
        state: restarted
```
Run it:
```bash
ansible-playbook -i inventory.ini site.yml
ansible-playbook -i inventory.ini site.yml --check   # dry run
ansible-playbook -i inventory.ini site.yml --diff    # show file diffs
```

---

## Idempotency
A task reports `changed` only if it actually modified state; re-running a
playbook should report **`ok`** (no changes). Modules are written to be
idempotent.
```mermaid
stateDiagram-v2
    [*] --> Run1: first run
    Run1 --> Changed: installs/configures
    Changed --> Run2: re-run
    Run2 --> Ok: already in desired state
```

---

## Variables & precedence
Variables can be defined at many levels; later/more-specific wins (roughly):
inventory → group_vars → host_vars → play vars → task vars → extra vars (`-e`).

```yaml
# group_vars/web.yml
app_port: 8080
# host_vars/web1.example.com.yml
app_port: 9090   # overrides
```

---

## Templates (Jinja2)
```jinja
# nginx.conf.j2
server {
    listen {{ app_port }};
    server_name {{ inventory_hostname }};
    location / {
        proxy_pass http://127.0.0.1:{{ backend_port | default(8080) }};
    }
}
```
- `{{ var }}` interpolation, `{% for %}`, `{% if %}`, filters (`| upper`,
  `| default`, `| join`).

---

## Roles (reuse & organize)
```text
roles/
  webserver/
    tasks/main.yml
    handlers/main.yml
    templates/nginx.conf.j2
    vars/main.yml
    defaults/main.yml
    files/
```
```yaml
- hosts: web
  roles:
    - webserver
    - { role: app, app_version: "1.2.0" }
```
Roles are the standard unit of reuse; `ansible-galaxy` shares them.

---

## Useful modules
| Module | Purpose |
|--------|---------|
| `apt`/`yum`/`dnf` | package management |
| `copy`/`template`/`file` | files & permissions |
| `service`/`systemd` | manage services |
| `user`/`group` | accounts |
| `git` | clone repositories |
| `docker_container` | containers |
| `command`/`shell` | run commands (avoid when a module exists) |
| `lineinfile`/`blockinfile` | edit files in place |

```mermaid
flowchart TD
    Playbook --> Play1["Play: hosts=web"]
    Play1 --> Task1["apt: nginx"]
    Play1 --> Task2["template: config"]
    Task2 -->|notify| Handler["handler: restart nginx"]
    Playbook --> Play2["Play: hosts=db"]
```

---

## Secrets & Vault
```bash
ansible-vault encrypt secrets.yml
ansible-vault edit secrets.yml
ansible-playbook site.yml --ask-vault-pass
```
```yaml
db_password: !vault |
  $ANSIBLE_VAULT;1.1;AES256
  ...
```
Never commit plaintext secrets; encrypt with Vault or pull from a secret manager.

---

## Best practices
- Prefer modules over `shell`/`command` (idempotent, safer).
- Use roles for reusable logic; keep playbooks thin.
- Run `--check`/`--diff` before applying.
- Keep secrets in Vault or a secret manager.
- Pin module collections via `requirements.yml`.
- Use `become` only where needed (least privilege).
- Test roles (e.g. Molecule) in CI.

## Common Pitfalls
- Using `shell`/`command` everywhere (breaks idempotency/reporting).
- Missing handlers so config changes don't trigger restarts.
- Storing plaintext secrets in the repo.
- Running as root for everything (`become` overuse).
- Not testing within `--check` before production runs.
- Variable precedence confusion (extra vars win — use intentionally).
- Assuming Ansible tracks state (it doesn't; that's Terraform).

## Revision Points
1. Ansible is agentless, SSH-based, YAML-heavy configuration management.
2. Inventory → playbooks → plays → tasks → modules; handlers react to `notify`.
3. Modules are **idempotent**; re-runs report `ok`.
4. Roles package reusable automation; `ansible-galaxy` shares them.
5. Use Vault/secret manager for secrets; never commit plaintext.
6. Terraform provisions infra; Ansible configures it.

## Practice Exercises

1. **Basic — Install nginx.** Create `inventory.ini` with a `web` group and a playbook that updates apt and installs nginx. Run it twice with `--check`. Expected: first run reports `changed`, the second reports `ok`.
2. **Intermediate — Template + handler.** Deploy `nginx.conf.j2` using `app_port` and `notify: restart nginx`; run with `--diff`. Expected: one `changed` file and the handler restarts nginx exactly once.
3. **Challenge — Reusable role.** Package the setup as a `webserver` role with `defaults`/`group_vars` and an `ansible-vault`-encrypted `db_password`; run with `--ask-vault-pass`. Expected: second run is idempotent and no plaintext secret is committed.
