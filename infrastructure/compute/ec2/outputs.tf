output "instance_id" {
  description = "CloudForge EC2 instance ID"
  value       = aws_instance.cloudforge.id
}

output "instance_public_ip" {
  description = "Public IPv4 address of CloudForge EC2"
  value       = aws_instance.cloudforge.public_ip
}

output "instance_public_dns" {
  description = "Public DNS name of CloudForge EC2"
  value       = aws_instance.cloudforge.public_dns
}

output "jenkins_url" {
  description = "Jenkins dashboard URL"
  value       = "http://${aws_instance.cloudforge.public_ip}:8080"
}
