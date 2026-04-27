# Quick Start Guide for EKS Deployment

## Prerequisites
- AWS Account
- EKS Cluster named `voting-app-cluster`
- ECR Repository named `voting-app`
- GitHub Secrets configured

## 1-Minute Setup

### Step 1: Clone and Setup Repo
```bash
git clone <your-repo>
cd voting-app
```

### Step 2: Add GitHub Secrets
Go to Settings → Secrets and variables → Actions:
```
AWS_ACCESS_KEY_ID=<your-key>
AWS_SECRET_ACCESS_KEY=<your-secret>
AWS_REGION=us-east-1
EKS_CLUSTER_NAME=voting-app-cluster
```

### Step 3: Deploy
```bash
git add .
git commit -m "Deploy to EKS"
git push origin main
```

### Step 4: Monitor
```bash
# Check deployment
kubectl get pods

# Get load balancer URL
kubectl get svc voting-app
```

## File Structure
```
voting-app/
├── Dockerfile                    # Docker image build
├── .dockerignore                # Docker ignore patterns
├── .github/workflows/
│   └── eks-deployment.yml       # GitHub Actions pipeline
├── k8s/
│   ├── namespace.yaml           # Kubernetes namespace
│   ├── configmap.yaml          # App configuration
│   ├── deployment.yaml         # Pod deployment
│   ├── service.yaml            # Load balancer
│   ├── hpa.yaml                # Auto-scaling
│   ├── ingress.yaml            # Custom domain
│   └── kustomization.yaml      # Kustomize config
└── KUBERNETES_DEPLOYMENT.md    # Full documentation
```

## What Happens on Push

1. **Build**: Maven compiles Java code
2. **Package**: Docker image created with JAR
3. **Push**: Image tagged and pushed to ECR
4. **Deploy**: kubectl applies all K8s manifests
5. **Rollout**: Pods updated with new image
6. **Scale**: HPA adjusts replicas as needed

## Access Your App
```bash
# Get service endpoint
kubectl get svc voting-app -o jsonpath='{.status.loadBalancer.ingress[0].hostname}'

# Or with port-forward
kubectl port-forward svc/voting-app 8080:80
# Visit: http://localhost:8080
```

## Troubleshooting
```bash
# Check pod status
kubectl get pods

# View logs
kubectl logs -f deployment/voting-app

# Describe issues
kubectl describe pod <pod-name>

# SSH into pod
kubectl exec -it <pod-name> -- sh
```

For detailed guide, see [KUBERNETES_DEPLOYMENT.md](KUBERNETES_DEPLOYMENT.md)
