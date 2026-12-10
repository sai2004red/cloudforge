output "jenkins_security_group_id" {
  description = "ID of the CloudForge Jenkins security group"
  value       = aws_security_group.jenkins.id
}

output "jenkins_security_group_name" {
  description = "Name of the CloudForge Jenkins security group"
  value       = aws_security_group.jenkins.name
}