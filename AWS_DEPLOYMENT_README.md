git add .
git commit -m "Add AWS deployment configuration"
git push origin main# Voting Application - AWS Deployment Guide

This guide will help you deploy the Spring Boot voting application to AWS using GitHub Actions and Elastic Beanstalk.

## Prerequisites

1. **AWS Account**: Sign up at https://aws.amazon.com/
2. **GitHub Repository**: Push your code to a GitHub repository
3. **AWS CLI**: Install and configure AWS CLI locally

## Step 1: Set up AWS IAM User

1. Go to AWS IAM Console
2. Create a new user with programmatic access
3. Attach the following managed policies:
   - `AWSElasticBeanstalkFullAccess`
   - `IAMFullAccess` (for creating roles)
4. Note down the Access Key ID and Secret Access Key

## Step 2: Configure AWS CLI

```bash
aws configure
# Enter your Access Key ID, Secret Access Key, default region (e.g., us-east-1)
```

## Step 3: Create Elastic Beanstalk Application

```bash
# Create Elastic Beanstalk application
eb init voting-app --platform "Java 17 running on 64bit Amazon Linux 2" --region us-east-1

# Create environment
eb create voting-app-env --instance-type t3.micro
```

## Step 4: Configure GitHub Secrets

In your GitHub repository:

1. Go to Settings → Secrets and variables → Actions
2. Add the following secrets:
   - `AWS_ACCESS_KEY_ID`: Your AWS access key
   - `AWS_SECRET_ACCESS_KEY`: Your AWS secret key
   - `AWS_REGION`: Your AWS region (e.g., us-east-1)

## Step 5: Push Code and Deploy

```bash
# Add all files
git add .

# Commit changes
git commit -m "Add AWS deployment configuration"

# Push to main branch (this will trigger deployment)
git push origin main
```

## Step 6: Monitor Deployment

1. Go to AWS Elastic Beanstalk Console
2. Select your application and environment
3. Monitor the deployment logs and health status

## Accessing Your Application

Once deployed, your application will be available at:
`http://voting-app-env.eba-xxxxxxxx.us-east-1.elasticbeanstalk.com`

## Troubleshooting

### Common Issues:

1. **Port Configuration**: Elastic Beanstalk uses port 5000 by default for Java applications
2. **Health Checks**: Make sure your application responds to health checks
3. **Environment Variables**: Configure any required environment variables in EB console

### Logs:

```bash
# View application logs
eb logs

# SSH into instance (if needed)
eb ssh
```

## Cost Optimization

- Use t3.micro instances for development/testing
- Set up auto-scaling based on your needs
- Consider using Spot instances for cost savings

## Security Best Practices

1. Use IAM roles instead of access keys when possible
2. Restrict security groups to necessary ports only
3. Enable encryption for data at rest and in transit
4. Regularly rotate access keys

## Next Steps

- Set up monitoring with CloudWatch
- Configure backup strategies
- Implement CI/CD best practices
- Add automated testing to your pipeline