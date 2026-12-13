variable "aws_region" {
  description = "AWS region for CloudForge EC2"
  type        = string
  default     = "us-east-1"
}

variable "subnet_id" {
  description = "Existing CloudForge public subnet ID"
  type        = string
}

variable "security_group_id" {
  description = "Existing CloudForge Jenkins security group ID"
  type        = string
}

variable "instance_profile_name" {
  description = "Existing CloudForge EC2 IAM instance profile"
  type        = string
}

variable "key_name" {
  description = "Existing AWS EC2 key pair name"
  type        = string
}

variable "instance_type" {
  description = "EC2 instance type"
  type        = string
  default     = "t8i.small"
}

variable "root_volume_size" {
  description = "EC2 root EBS volume size in GB"
  type        = number
  default     = 20
}
