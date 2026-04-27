# Kubernetes Deployment Guide for Voting App

This guide will help you deploy the Spring Boot voting application to AWS EKS (Elastic Kubernetes Service) using GitHub Actions.

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [AWS EKS Cluster Setup](#aws-eks-cluster-setup)
3. [ECR Repository Setup](#ecr-repository-setup)
4. [GitHub Secrets Configuration](#github-secrets-configuration)
5. [CI/CD Pipeline Overview](#cicd-pipeline-overview)
6. [Kubernetes Manifests](#kubernetes-manifests)
7. [Deployment Instructions](#deployment-instructions)
8. [Monitoring and Troubleshooting](#monitoring-and-troubleshooting)

## Prerequisites

- AWS Account with appropriate permissions
- GitHub repository with the voting app code
- AWS CLI installed and configured locally
- `kubectl` installed locally
- `eksctl` installed (optional but recommended)
- Docker installed locally (for testing images)

## AWS EKS Cluster Setup

### Option 1: Using eksctl (Recommended)

```bash
# Install eksctl
curl --silent --location "https://github.com/weaveworks/eksctl/releases/latest/download/eksctl_$(uname -s)_amd64.tar.gz" | tar xz -C /tmp
sudo mv /tmp/eksctl /usr/local/bin

# Create EKS cluster
eksctl create cluster \
  --name voting-app-cluster \
  --version 1.28 \
  --region us-east-1 \
  --nodegroup-name standard-workers \
  --node-type t3.medium \
  --nodes 3 \
  --nodes-min 2 \
  --nodes-max 5

# Update kubeconfig
aws eks update-kubeconfig --region us-east-1 --name voting-app-cluster

# Verify cluster
kubectl get nodes
kubectl get svc
```

### Option 2: Using AWS Console

1. Go to AWS EKS Console
2. Click "Create Cluster"
3. Enter cluster name: `voting-app-cluster`
4. Choose Kubernetes version: 1.28 or later
5. Select VPC and subnets
6. Configure node group with desired capacity (3 nodes recommended)
7. Create and wait for cluster to be active

## ECR Repository Setup

### Create ECR Repository

```bash
# Set region
export AWS_REGION=us-east-1

# Create ECR repository
aws ecr create-repository \
  --repository-name voting-app \
  --region $AWS_REGION

# Note the repository URI - you'll need this in GitHub Secrets
# Format: ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/voting-app
```

### Configure ECR Lifecycle Policy (Optional)

```bash
# Create lifecycle policy to clean up old images
aws ecr put-lifecycle-policy \
  --repository-name voting-app \
  --lifecycle-policy-text file://ecr-lifecycle-policy.json
```

Create `ecr-lifecycle-policy.json`:
```json
{
  "rules": [
    {
      "rulePriority": 1,
      "description": "Keep last 10 images",
      "selection": {
        "tagStatus": "tagged",
        "tagPrefixList": ["v"],
        "countType": "imageCountMoreThan",
        "countNumber": 10
      },
      "action": {
        "type": "expire"
      }
    },
    {
      "rulePriority": 2,
      "description": "Remove untagged images after 7 days",
      "selection": {
        "tagStatus": "untagged",
        "countType": "sinceImagePushed",
        "countUnit": "days",
        "countNumber": 7
      },
      "action": {
        "type": "expire"
      }
    }
  ]
}
```

## GitHub Secrets Configuration

Add the following secrets to your GitHub repository (Settings → Secrets and variables → Actions):

1. **AWS_ACCESS_KEY_ID**: Your AWS IAM user access key
2. **AWS_SECRET_ACCESS_KEY**: Your AWS IAM user secret key
3. **AWS_REGION**: us-east-1
4. **EKS_CLUSTER_NAME**: voting-app-cluster

### Create IAM User for GitHub Actions

```bash
# Create IAM user
aws iam create-user --user-name github-actions

# Create access key
aws iam create-access-key --user-name github-actions

# Attach policies
aws iam attach-user-policy \
  --user-name github-actions \
  --policy-arn arn:aws:iam::aws:policy/AmazonEC2ContainerRegistryPowerUser

aws iam attach-user-policy \
  --user-name github-actions \
  --policy-arn arn:aws:iam::aws:policy/AmazonEKSClusterPolicy

aws iam attach-user-policy \
  --user-name github-actions \
  --policy-arn arn:aws:iam::aws:policy/AmazonEKSServiceRolePolicy
```

## CI/CD Pipeline Overview

### GitHub Actions Workflow

The workflow in `.github/workflows/eks-deployment.yml` performs the following steps:

**Build and Push Job:**
1. Checks out code from repository
2. Configures AWS credentials
3. Logs in to Amazon ECR
4. Builds Docker image with multi-stage build:
   - **Build stage**: Compiles Java application using Maven
   - **Runtime stage**: Creates lean image with only JDK and compiled JAR
5. Tags image with commit SHA and `latest`
6. Pushes both tags to ECR

**Deploy to EKS Job (only on main branch):**
1. Configures AWS credentials
2. Updates kubeconfig to connect to EKS cluster
3. Creates default namespace
4. Updates deployment manifest with new image URI
5. Applies all Kubernetes manifests
6. Waits for rolling update to complete
7. Displays service endpoint

### Build Process Details

**Dockerfile:**
- Multi-stage build reduces final image size
- First stage builds with Maven (includes all build tools)
- Second stage copies only the compiled JAR
- Uses Alpine base image for smaller footprint
- Includes health check endpoint

## Kubernetes Manifests

### Overview of K8s Resources

```
k8s/
├── kustomization.yaml    # Kustomize configuration
├── namespace.yaml         # Kubernetes namespace
├── configmap.yaml        # Environment configuration
├── deployment.yaml       # Application deployment
├── service.yaml          # LoadBalancer service
├── hpa.yaml              # Horizontal Pod Autoscaler
└── ingress.yaml          # Ingress for custom domain
```

### Resource Details

**Deployment (deployment.yaml)**
- 3 replicas by default (configurable)
- Rolling update strategy (1 surge, 0 unavailable)
- Resource requests: 100m CPU / 256Mi memory
- Resource limits: 500m CPU / 512Mi memory
- Liveness probe: Checks `/health` endpoint
- Readiness probe: Waits for application startup
- Security context configured

**Service (service.yaml)**
- Type: LoadBalancer (AWS ELB)
- Exposes port 80 → container port 5000
- Automatically creates AWS Load Balancer

**Horizontal Pod Autoscaler (hpa.yaml)**
- Min replicas: 2
- Max replicas: 10
- Scales based on CPU (70%) and memory (80%)
- Configurable scale-up and scale-down behavior

**Ingress (ingress.yaml)**
- Uses AWS ALB controller
- Configured for domain: votingapp.com
- HTTPS support with ACM certificate
- HTTP → HTTPS redirect

**ConfigMap (configmap.yaml)**
- Spring application configuration
- Environment variables for all containers
- Easily customizable without rebuilding image

## Deployment Instructions

### Step 1: Prepare Your Repository

```bash
# Clone or navigate to your voting app repository
cd voting-app

# Verify all files are in place
ls -la Dockerfile
ls -la .github/workflows/eks-deployment.yml
ls -la k8s/

# Add and commit
git add .
git commit -m "Add Kubernetes and Docker configuration for EKS deployment"
git push origin main
```

### Step 2: Configure AWS Resources

```bash
# 1. Create EKS cluster (if not already created)
eksctl create cluster --name voting-app-cluster --region us-east-1 --node-type t3.medium --nodes 3

# 2. Create ECR repository
aws ecr create-repository --repository-name voting-app --region us-east-1

# 3. Note the ECR repository URI for GitHub Secrets
```

### Step 3: Configure GitHub Secrets

1. Go to your GitHub repository
2. Navigate to Settings → Secrets and variables → Actions
3. Add secrets:
   - `AWS_ACCESS_KEY_ID`
   - `AWS_SECRET_ACCESS_KEY`
   - `AWS_REGION`: us-east-1
   - `EKS_CLUSTER_NAME`: voting-app-cluster

### Step 4: Update Ingress Configuration

Edit `k8s/ingress.yaml`:
- Replace `votingapp.com` with your domain
- Replace `ACCOUNT_ID` and `CERTIFICATE_ID` with your values:
  ```bash
  # Get your AWS account ID
  aws sts get-caller-identity --query Account --output text
  
  # Get your ACM certificate ARN
  aws acm list-certificates --region us-east-1
  ```

### Step 5: Deploy via GitHub Actions

Option A: **Automatic Deployment**
```bash
# Push to main branch (triggers workflow automatically)
git push origin main
```

Option B: **Manual Deployment**
```bash
# In GitHub, go to Actions tab
# Select "Build and Deploy to EKS" workflow
# Click "Run workflow" → "Run workflow"
```

### Step 6: Verify Deployment

```bash
# Update kubeconfig
aws eks update-kubeconfig --region us-east-1 --name voting-app-cluster

# Check deployment status
kubectl get deployments
kubectl get pods
kubectl get svc voting-app

# Get LoadBalancer external IP
kubectl get svc voting-app -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'

# Check logs
kubectl logs -f deployment/voting-app
```

## Monitoring and Troubleshooting

### Check Deployment Status

```bash
# Get deployment details
kubectl describe deployment voting-app

# Get pod details
kubectl describe pod <pod-name>

# View application logs
kubectl logs -f deployment/voting-app

# View multiple pods
kubectl logs -f deployment/voting-app --all-containers=true

# Watch rollout status
kubectl rollout status deployment/voting-app --timeout=5m
```

### Common Issues and Solutions

**Issue: Pod stuck in Pending state**
```bash
# Check events
kubectl describe node

# Check resource availability
kubectl top nodes
kubectl top pods
```

**Issue: Image pull errors**
```bash
# Verify ECR credentials
aws ecr describe-repositories --repository-names voting-app

# Check image exists
aws ecr describe-images --repository-name voting-app

# Verify IAM permissions
```

**Issue: Application health check failing**
```bash
# Check if endpoint is accessible
kubectl port-forward svc/voting-app 8080:80
curl http://localhost:8080/health

# View application logs
kubectl logs deployment/voting-app

# Check environment variables
kubectl set env pod <pod-name> --list
```

**Issue: LoadBalancer not getting external IP**
```bash
# Check service status
kubectl describe svc voting-app

# Verify AWS permissions
aws ec2 describe-load-balancers
```

### Useful Commands

```bash
# Get all resources
kubectl get all -n default

# Edit deployment (for quick debugging)
kubectl edit deployment voting-app

# Scale deployment manually
kubectl scale deployment voting-app --replicas=5

# Restart pods
kubectl rollout restart deployment/voting-app

# Set new image manually (for debugging)
kubectl set image deployment/voting-app \
  voting-app=<ECR_REGISTRY>/voting-app:latest

# Port forward for local testing
kubectl port-forward svc/voting-app 8080:80

# Execute command in pod
kubectl exec -it <pod-name> -- sh

# Delete everything
kubectl delete all --selector=app=voting-app
```

### Monitoring with kubectl

```bash
# Watch resources in real-time
kubectl get pods --watch

# Check HPA status
kubectl get hpa voting-app-hpa

# View scaling events
kubectl describe hpa voting-app-hpa

# Monitor resource usage
kubectl top pods
kubectl top nodes
```

## Next Steps

1. **Set up monitoring**: Install Prometheus and Grafana
2. **Configure backup**: Set up EBS snapshots for data persistence
3. **Enable logging**: Use CloudWatch Logs for aggregated logging
4. **Add database**: Replace H2 with RDS PostgreSQL
5. **SSL/TLS**: Configure AWS Certificate Manager for HTTPS
6. **Domain management**: Update Route 53 DNS records

## Support and Documentation

- [AWS EKS Documentation](https://docs.aws.amazon.com/eks/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Spring Boot on Kubernetes](https://spring.io/guides/gs/spring-boot-kubernetes/)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
