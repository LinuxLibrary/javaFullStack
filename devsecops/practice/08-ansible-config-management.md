# 08 - Configuration Management with Ansible — Practice

Source: [08 - Configuration Management with Ansible](../notes/08-ansible-config-management.md)

## Practice Exercises

1. **Basic — Install nginx.** Create `inventory.ini` with a `web` group and a playbook that updates apt and installs nginx. Run it twice with `--check`. Expected: first run reports `changed`, the second reports `ok`.
2. **Intermediate — Template + handler.** Deploy `nginx.conf.j2` using `app_port` and `notify: restart nginx`; run with `--diff`. Expected: one `changed` file and the handler restarts nginx exactly once.
3. **Challenge — Reusable role.** Package the setup as a `webserver` role with `defaults`/`group_vars` and an `ansible-vault`-encrypted `db_password`; run with `--ask-vault-pass`. Expected: second run is idempotent and no plaintext secret is committed.
