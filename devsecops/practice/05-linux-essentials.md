# 05 - Linux Essentials for Developers — Practice

Source: [05 - Linux Essentials for Developers](../notes/05-linux-essentials.md)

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
