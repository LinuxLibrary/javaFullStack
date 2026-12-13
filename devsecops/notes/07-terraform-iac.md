# 07 - Infrastructure as Code with Terraform

## Overview
**Terraform** (HashiCorp) is the leading **Infrastructure as Code (IaC)** tool.
You declare the desired infrastructure (networks, servers, databases, DNS, cloud
resources) in **HCL** configuration files, and Terraform computes and applies
the changes. It is provider-agnostic (AWS, Azure, GCP, Kubernetes, etc.) and
tracks state to know what exists.

## Why it matters
- Reproducible, version-controlled infrastructure instead of manual clicks.
- A plan/diff before every change reduces outages.
- Multi-environment consistency (dev/staging/prod) from one codebase.

---

## The core workflow
```mermaid
flowchart LR
    Write["Write config (.tf)"] --> Init["terraform init<br/>(download providers)"]
    Init --> Plan["terraform plan<br/>(show diff)"]
    Plan --> Apply["terraform apply<br/>(make it so)"]
    Apply --> State["State file records reality"]
    State --> Plan
```
| Command | Purpose |
|---------|---------|
| `terraform init` | initialize dir, download providers, set up backend |
| `terraform validate` | syntax + basic checks |
| `terraform plan` | show what would change |
| `terraform apply` | apply changes (asks to confirm) |
| `terraform destroy` | tear down all managed resources |
| `terraform fmt` | format code |
| `terraform output` | show output values |
| `terraform state list` | list tracked resources |

---

## A minimal example
```hcl
terraform {
  required_providers {
    aws = { source = "hashicorp/aws", version = "~> 5.0" }
  }
}

provider "aws" {
  region = var.region
}

variable "region" {
  type    = string
  default = "us-east-1"
}

resource "aws_s3_bucket" "assets" {
  bucket = "my-app-assets-${var.region}"
  tags = { Environment = "dev", Owner = "team" }
}

output "bucket_name" {
  value = aws_s3_bucket.assets.bucket
}
```

---

## Core building blocks
| Concept | Meaning |
|---------|---------|
| **Provider** | plugin for a platform (aws, azurerm, google, kubernetes) |
| **Resource** | a managed object (bucket, VM, DB) |
| **Data source** | read existing info (e.g. latest AMI) |
| **Variable** | input parameter |
| **Output** | exposed result |
| **Module** | reusable group of resources |
| **State** | mapping of config → real resources |
| **Backend** | where state is stored (local, S3, etc.) |

---

## State management (critical)
Terraform state maps your config to real-world resource IDs. It's the source of
truth for what Terraform manages.

- **Never** commit state to Git (contains secrets/IDs).
- Use a **remote backend** (S3 + DynamoDB lock, GCS, Terraform Cloud) for teams.
- State locking prevents concurrent applies from corrupting state.

```hcl
terraform {
  backend "s3" {
    bucket         = "my-tf-state"
    key            = "prod/terraform.tfstate"
    region         = "us-east-1"
    dynamodb_table = "tf-lock"      # state locking
    encrypt        = true
  }
}
```
```mermaid
flowchart TD
    Local["Local state ❌ teams collide"] --> Remote["Remote backend (S3 + DynamoDB lock)"]
    Remote --> Lock["Lock prevents concurrent apply"]
    Remote --> Encrypt["Encrypted at rest"]
```

---

## Variables, locals, outputs
```hcl
variable "instance_count" {
  type        = number
  default     = 2
  description = "Number of app servers"
  validation {
    condition     = var.instance_count > 0
    error_message = "Must be at least 1."
  }
}

locals {
  name_prefix = "app-${var.environment}"
}

output "instance_ids" {
  value = aws_instance.app[*].id
}
```
- Pass via `terraform.tfvars`, `-var`, or env (`TF_VAR_environment`).
- Use `locals` for computed values to avoid repetition.

---

## Modules
Reuse infrastructure across environments:
```hcl
module "network" {
  source   = "./modules/network"
  cidr     = "10.0.0.0/16"
  env      = "prod"
}
```
A module is a directory of `.tf` files with its own variables/outputs. Keep
modules small, versioned, and documented.

---

## `for_each` / `count` / expressions
```hcl
resource "aws_instance" "app" {
  count         = var.instance_count
  ami           = data.aws_ami.ubuntu.id
  instance_type = "t3.micro"
}

resource "aws_s3_bucket" "b" {
  for_each = toset(["logs", "assets"])
  bucket   = "app-${each.key}"
}
```
```hcl
# Conditional and functions
size = var.env == "prod" ? "t3.large" : "t3.micro"
name = format("%s-%s", var.prefix, var.env)
```

---

## Dependencies
Terraform infers dependencies from references. Explicit when needed:
```hcl
depends_on = [module.network]
```

---

## Environments: workspaces vs directories
| Approach | Pros | Cons |
|----------|------|------|
| Workspaces (`terraform workspace`) | one config, multiple states | easy to mix up |
| Separate dirs per env | clear isolation | duplication (use modules) |
| Terragrunt | DRY multi-env | extra tooling |

Recommended: **modules + separate backend per environment**.

---

## Terraform in CI/CD
```mermaid
sequenceDiagram
    participant Dev
    participant CI as CI Pipeline
    participant TF as Terraform
    participant Cloud
    Dev->>CI: PR with .tf changes
    CI->>TF: terraform fmt -check, validate
    CI->>TF: terraform plan
    TF-->>CI: plan output (review)
    CI->>TF: terraform apply (on merge, gated)
    TF->>Cloud: create/update resources
```
- Run `plan` on PRs, `apply` on merge (with approval).
- Store state remotely; lock on apply.
- Never store cloud credentials in code — use OIDC/CI secrets.

---

## Best practices
- Pin provider versions; commit `.terraform.lock.hcl`.
- Keep state remote, encrypted, locked.
- Use modules for reuse; avoid copy-paste across envs.
- Plan before apply; review diffs.
- Tag resources (owner, environment, cost center).
- Keep secrets in a secret manager, not `.tf`/tfvars.
- Split large configs into logical files (`network.tf`, `compute.tf`).

## Common Pitfalls
- Committing state (secrets exposure) or losing state (orphaned resources).
- Concurrent applies without locking → corrupted state.
- `terraform apply` without reviewing `plan`.
- Editing cloud resources manually (drift from state).
- Hardcoding secrets/ARNs/IDs.
- Not pinning provider versions (unexpected upgrades).
- Using workspaces carelessly and applying to the wrong environment.
- Destructive changes in `plan` approved blindly (resource replacement).

## Revision Points
1. Terraform = declarative IaC with `init → plan → apply` workflow.
2. State maps config to real resources; store it remotely and lock it.
3. Providers, resources, data sources, variables, modules, outputs.
4. `plan` shows the diff; review before `apply`.
5. Use modules for reuse; pin versions; never commit state/secrets.
6. In CI: plan on PRs, gated apply on merge.

## Practice Exercises

1. **Basic — First plan.** Write `main.tf` with the AWS provider, one `aws_s3_bucket`, and a `bucket_name` output. Run `terraform init` and `terraform plan`. Expected: plan reports `1 to add` and shows the output.
2. **Intermediate — Validated count.** Add `variable "instance_count"` with a `> 0` validation and use `count`. Plan with `-var instance_count=3` and with `0`. Expected: 3 instances; a validation error for `0`.
3. **Challenge — Remote state + modules.** Add an S3 backend with DynamoDB locking, a `network` module, and `for_each` buckets for `logs`/`assets`. Expected: state stored remotely with a lock and `2` buckets planned; apply gated on merge.
