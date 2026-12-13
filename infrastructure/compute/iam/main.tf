# Allow EC2 instances to assume this IAM role
data "aws_iam_policy_document" "ec2_assume_role" {
  statement {
    effect = "Allow"

    principals {
      type        = "Service"
      identifiers = ["ec2.amazonaws.com"]
    }

    actions = ["sts:AssumeRole"]
  }
}

# Create the CloudForge EC2 IAM role
resource "aws_iam_role" "cloudforge_ec2" {
  name               = "cloudforge-ec2-role"
  assume_role_policy = data.aws_iam_policy_document.ec2_assume_role.json
}

# Attach AWS Systems Manager permissions
resource "aws_iam_role_policy_attachment" "ssm" {
  role       = aws_iam_role.cloudforge_ec2.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore"
}

# Create an instance profile for EC2
resource "aws_iam_instance_profile" "cloudforge_ec2" {
  name = "cloudforge-ec2-instance-profile"
  role = aws_iam_role.cloudforge_ec2.name
}