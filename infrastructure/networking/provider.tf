provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = "CloudForge"
      Environment = "Dev"
      ManagedBy   = "Terraform"
    }
  }
}
