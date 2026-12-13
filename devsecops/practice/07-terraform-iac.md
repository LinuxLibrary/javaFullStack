# 07 - Infrastructure as Code with Terraform — Practice

Source: [07 - Infrastructure as Code with Terraform](../notes/07-terraform-iac.md)

## Practice Exercises

1. **Basic — First plan.** Write `main.tf` with the AWS provider, one `aws_s3_bucket`, and a `bucket_name` output. Run `terraform init` and `terraform plan`. Expected: plan reports `1 to add` and shows the output.
2. **Intermediate — Validated count.** Add `variable "instance_count"` with a `> 0` validation and use `count`. Plan with `-var instance_count=3` and with `0`. Expected: 3 instances; a validation error for `0`.
3. **Challenge — Remote state + modules.** Add an S3 backend with DynamoDB locking, a `network` module, and `for_each` buckets for `logs`/`assets`. Expected: state stored remotely with a lock and `2` buckets planned; apply gated on merge.
