output "ec2_role_name" {
  description = "IAM role assigned to CloudForge EC2"
  value       = aws_iam_role.cloudforge_ec2.name
}

output "ec2_instance_profile_name" {
  description = "Instance profile attached to CloudForge EC2"
  value       = aws_iam_instance_profile.cloudforge_ec2.name
}