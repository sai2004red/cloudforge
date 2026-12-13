provider "aws" {
  region = "us-east-1"

  default_tags {
    tags = {
      Project     = "CloudForge"
      Environment = "Dev"
      ManagedBy   = "Terraform"
    }
  }
}
