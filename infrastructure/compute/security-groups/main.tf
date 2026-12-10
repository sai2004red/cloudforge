# Jenkins EC2 security group
resource "aws_security_group" "jenkins" {
  name        = "cloudforge-jenkins-sg"
  description = "Security group for CloudForge Jenkins EC2"
  vpc_id      = var.vpc_id

  tags = {
    Name = "cloudforge-jenkins-sg"
  }
}

# Public SSH access
resource "aws_vpc_security_group_ingress_rule" "ssh" {
  security_group_id = aws_security_group.jenkins.id

  description = "SSH access from anywhere"
  cidr_ipv4   = "0.0.0.0/0"
  from_port   = 22
  to_port     = 22
  ip_protocol = "tcp"
}

# Public Jenkins access
resource "aws_vpc_security_group_ingress_rule" "jenkins_web" {
  security_group_id = aws_security_group.jenkins.id

  description = "Jenkins web access from anywhere"
  cidr_ipv4   = "0.0.0.0/0"
  from_port   = 8080
  to_port     = 8080
  ip_protocol = "tcp"
}

# Allow outbound traffic
resource "aws_vpc_security_group_egress_rule" "all_outbound" {
  security_group_id = aws_security_group.jenkins.id

  description = "Allow outbound traffic"
  cidr_ipv4   = "0.0.0.0/0"
  ip_protocol = "-1"
}