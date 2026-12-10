output "vpc_id" {
  description = "ID of the CloudForge VPC"
  value       = aws_vpc.cloudforge.id
}

output "vpc_cidr" {
  description = "CIDR block of the CloudForge VPC"
  value       = aws_vpc.cloudforge.cidr_block
}

output "public_subnet_id" {
  description = "ID of the CloudForge public subnet"
  value       = aws_subnet.public.id
}

output "private_subnet_id" {
  description = "ID of the CloudForge private subnet"
  value       = aws_subnet.private.id
}

output "internet_gateway_id" {
  description = "ID of the CoudForge Internet Gateway"
  value       = aws_internet_gateway.cloudforge.id
}

output "public_route_table_id" {
  description = "ID of the public route table"
  value       = aws_route_table.public.id
}

output "private_route_table_id" {
  description = "ID of the private route table"
  value       = aws_route_table.private.id
}

output "aws_region" {
  description = "AWS region used by CloudForge"
  value       = var.aws_region
}