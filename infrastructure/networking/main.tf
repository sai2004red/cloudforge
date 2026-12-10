#1. Create the CloudForge VPC 
resource "aws_vpc" "cloudforge" {
  cidr_block           = var.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = {
    Name = "cloudforge-vpc"
  }
}

#2. Create the Internet Gateway 
resource "aws_internet_gateway" "cloudforge" {
  vpc_id = aws_vpc.cloudforge.id

  tags = {
    Name = "cloudforge-igw"
  }
}

#3. Create a public subnet 
resource "aws_subnet" "public" {
  vpc_id                  = aws_vpc.cloudforge.id
  cidr_block              = var.public_subnet_cidr
  availability_zone       = var.availability_zone
  map_public_ip_on_launch = true

  tags = {
    Name = "cloudforge-public-subnet"
    Tier = "Public"
  }
}

#4. Create the private subnet 
resource "aws_subnet" "private" {
  vpc_id                  = aws_vpc.cloudforge.id
  cidr_block              = var.private_subnet_cidr
  availability_zone       = var.availability_zone
  map_public_ip_on_launch = false

  tags = {
    Name = "cloudforge-private-subnet"
    Tier = "Private"
  }
}

#5. Create the Public Route Table
resource "aws_route_table" "public" {
  vpc_id = aws_vpc.cloudforge.id

  tags = {
    Name = "cloudforge-public-rt"
  }
}

#6. Add an Internet Route to the Public Route Table 
resource "aws_route" "public_internet_access" {
  route_table_id         = aws_route_table.public.id
  destination_cidr_block = "0.0.0.0/0"
  gateway_id             = aws_internet_gateway.cloudforge.id
}

#7. Associate the Public Subnet with the Public Route Table 
resource "aws_route_table_association" "public" {
  subnet_id      = aws_subnet.public.id
  route_table_id = aws_route_table.public.id
}

#8. Create the Private Route Table 
resource "aws_route_table" "private" {
  vpc_id = aws_vpc.cloudforge.id

  tags = {
    Name = "cloudforge-private-rt"
  }
}

#9. Associate the Private Subnet with the Private Route Table 
resource "aws_route_table_association" "private" {
  subnet_id      = aws_subnet.private.id
  route_table_id = aws_route_table.private.id
}