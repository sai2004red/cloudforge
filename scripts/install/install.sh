#!/bin/bash
set -Eeuo pipefail

# Log installation output
exec > >(tee -a /var/log/cloudforge-install.log) 2>&1

echo "======================================"
echo "CloudForge EC2 installation started"
echo "======================================"

# 1. Update system
dnf update -y

# 2. Install required packages
# Amazon Linux 2023 already includes curl-minimal.
dnf install -y \
    java-21-amazon-corretto \
    git \
    docker \
    wget

# 3. Configure Jenkins LTS repository
wget -O /etc/yum.repos.d/jenkins.repo \
    https://pkg.jenkins.io/rpm-stable/jenkins.repo

# 4. Import Jenkins signing key
rpm --import \
    https://pkg.jenkins.io/rpm-stable/jenkins.io-2026.key

# 5. Install Jenkins
dnf install -y jenkins

# 6. Start Docker
systemctl enable --now docker

# 7. Configure Docker access for ec2-user
usermod -aG docker ec2-user

# 8. Start Jenkins
systemctl enable --now jenkins

# 9. Get EC2 public IPv4 using IMDSv2
TOKEN=$(curl -fsS -X PUT \
    -H "X-aws-ec2-metadata-token-ttl-seconds: 21600" \
    http://169.254.169.254/latest/api/token)

PUBLIC_IP=$(curl -fsS \
    -H "X-aws-ec2-metadata-token: $TOKEN" \
    http://169.254.169.254/latest/meta-data/public-ipv4)

# 10. Wait for Jenkins initial password
echo "Waiting for Jenkins initialization..."

PASSWORD_FILE="/var/lib/jenkins/secrets/initialAdminPassword"
SECURE_PASSWORD_FILE="/root/cloudforge-jenkins-password"

PASSWORD_READY=false

for i in {1..60}; do
    if [ -s "$PASSWORD_FILE" ]; then
        PASSWORD_READY=true
        break
    fi
    sleep 5
done

# 11. Securely save Jenkins initial password
echo ""
echo "======================================"
echo "       CLOUDFORGE JENKINS DETAILS"
echo "======================================"
echo "Jenkins URL: http://${PUBLIC_IP}:8080"

if [ "$PASSWORD_READY" = true ]; then
    install -m 600 /dev/null "$SECURE_PASSWORD_FILE"
    cat "$PASSWORD_FILE" > "$SECURE_PASSWORD_FILE"

    echo "Initial administrator password saved securely."
    echo "Retrieve it using: sudo cat $SECURE_PASSWORD_FILE"
else
    echo "Jenkins password is not ready yet."
    echo "Check Jenkins service status and retrieve it later."
fi

echo "======================================"
echo "CloudForge installation finished"
echo "======================================"
