# 05 - Linux Essentials for Developers

## Overview
Most servers and containers run Linux. A Java developer needs fluency with the
shell, file system, permissions, processes, networking, and package management.

## File system hierarchy
```mermaid
flowchart TD
    Root["/"] --> etc["/etc - config"]
    Root --> var["/var - logs/data"]
    Root --> usr["/usr - programs"]
    Root --> home["/home - users"]
    Root --> tmp["/tmp - temp"]
    Root --> opt["/opt - optional software"]
    Root --> proc["/proc - kernel/process info"]
```

## Navigation & files
```bash
pwd                       # current directory
ls -la                    # list all, long format
cd /var/log
mkdir -p a/b/c
cp -r src dst
mv old new
rm -rf dir                # careful!
find . -name "*.log"
```

## Viewing & searching
```bash
cat file
less file                 # paginated
head -n 20 file
tail -f app.log           # follow
grep -rn "ERROR" logs/
grep -i "error" file
```

## Permissions
```bash
ls -l
# -rwxr-xr--  1 user group  size date file
```
```mermaid
flowchart LR
    P["Permission string"] --> T["type (d/-)"]
    P --> O["owner (rwx)"]
    P --> G["group (r-x)"]
    P --> X["others (r--)"]
```
| Symbol | Value |
|--------|-------|
| `r` | 4 |
| `w` | 2 |
| `x` | 1 |

```bash
chmod 755 script.sh       # rwxr-xr-x
chmod +x script.sh
chown user:group file
```

## Processes
```bash
ps aux
top / htop
kill -9 <pid>
pgrep -f java
nohup java -jar app.jar &
jobs
fg / bg
```

## Environment & shell
```bash
export JAVA_HOME=/usr/lib/jvm/21
echo $PATH
env
source ~/.zshrc
alias ll='ls -la'
```

## Pipes & redirection
```bash
ps aux | grep java
cat app.log | grep ERROR | wc -l
java -jar app.jar > app.out 2>&1
command < input.txt
```

## Networking
```bash
ip addr
ss -tulnp                # listening ports
curl -v http://localhost:8080/actuator/health
ping example.com
dig example.com
```

## Archives
```bash
tar -czvf backup.tar.gz dir/
tar -xzvf backup.tar.gz
zip -r out.zip dir/
unzip out.zip
```

## Package management
```bash
# Debian/Ubuntu
sudo apt update && sudo apt install openjdk-21-jdk

# RHEL/Fedora
sudo dnf install java-21-openjdk
```

## systemd services
```bash
sudo systemctl start shop
sudo systemctl enable shop
sudo systemctl status shop
journalctl -u shop -f
```
```ini
# /etc/systemd/system/shop.service
[Unit]
Description=Shop App
After=network.target

[Service]
ExecStart=/usr/bin/java -jar /opt/shop/app.jar
Restart=on-failure
User=shop

[Install]
WantedBy=multi-user.target
```

## SSH & keys
```bash
ssh-keygen -t ed25519 -C "arjun@example.com"
ssh-copy-id user@host
ssh user@host
scp file user@host:/path
```

## Useful one-liners
```bash
du -sh *                  # disk usage per item
df -h                     # filesystem usage
free -h                   # memory
uptime
lsof -i :8080             # what uses a port
rsync -av src/ dst/
```

## Common Pitfalls
- `rm -rf` without checking the path.
- `chmod 777` as a shortcut (security risk).
- Running services as root.
- Editing files without backups.
- Ignoring logs (`journalctl`, `/var/log`).

## Revision Points
1. Know the FHS: `/etc`, `/var`, `/usr`, `/home`.
2. `rwx` = 4/2/1; `chmod`/`chown`.
3. Processes: `ps`, `top`, `kill`, `ss`.
4. `systemd` manages services; `journalctl` reads logs.
5. Pipes + redirection are the shell's superpower.

## Practice Exercises

1. **Basic — Navigate and inspect permissions.** Run:
   ```bash
   mkdir -p /tmp/demo && touch /tmp/demo/app.sh
   ls -l /tmp/demo/app.sh
   chmod 754 /tmp/demo/app.sh
   ls -l /tmp/demo/app.sh
   ```
   Expected output: permissions change from `-rw-r--r--` (or similar) to `-rwxr-xr--`.

2. **Intermediate — Find errors and count them.** Create a log and filter it:
   ```bash
   printf "INFO ok\nERROR db down\nINFO retry\nERROR timeout\n" > /tmp/app.log
   grep -n "ERROR" /tmp/app.log | wc -l
   ```
   Expected: output `2` and `grep -n` would show matching lines `2:ERROR db down` and `4:ERROR timeout`.

3. **Challenge — Debug a port and manage a service.** 
   ```bash
   python3 -m http.server 8080 &
   ss -tulnp | grep 8080
   kill %1
   ```
   Expected: `ss` shows a LISTEN socket on port 8080 owned by python3; after `kill %1` the port is no longer listed.
