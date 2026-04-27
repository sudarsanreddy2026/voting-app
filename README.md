# Voting Application - Complete Development & Deployment Guide

A Spring Boot voting application with GitHub Actions CI/CD pipeline and AWS Elastic Beanstalk deployment.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Prerequisites](#prerequisites)
3. [Local Development Setup](#local-development-setup)
4. [Application Architecture](#application-architecture)
5. [Building the Application](#building-the-application)
6. [GitHub Actions CI/CD](#github-actions-cicd)
7. [AWS Deployment](#aws-deployment)
8. [Issues Faced & Solutions](#issues-faced--solutions)
9. [Troubleshooting](#troubleshooting)
10. [Monitoring & Maintenance](#monitoring--maintenance)

---

## Project Overview

The Voting Application is a simple yet functional Spring Boot web application that allows users to vote on predefined options and view voting results in real-time.

**Key Features:**
- Simple voting interface
- Real-time results display
- H2 in-memory database for data persistence during runtime
- Responsive web UI with Thymeleaf templates
- RESTful API endpoints
- Automated CI/CD pipeline with GitHub Actions
- One-click deployment to AWS Elastic Beanstalk

**Technology Stack:**
- **Backend**: Spring Boot 3.1.5, Java 17
- **Database**: H2 (in-memory)
- **Frontend**: Thymeleaf, HTML/CSS
- **Build Tool**: Maven
- **CI/CD**: GitHub Actions
- **Cloud Platform**: AWS Elastic Beanstalk

---

## Prerequisites

### System Requirements
- **Java**: JDK 17 or higher
- **Maven**: 3.6.0 or higher
- **Git**: 2.0 or higher
- **OS**: Windows, macOS, or Linux

### Online Services
1. **GitHub Account**
   - Free tier is sufficient
   - Must have a public or private repository
   - Repository should have write access

2. **AWS Account**
   - Free tier eligible (for 12 months)
   - Valid credit card required for account creation
   - IAM user with programmatic access

3. **AWS CLI** (optional but recommended)
   - For local testing and management
   - Download from: https://aws.amazon.com/cli/

### Installation Commands

#### Windows (using Chocolatey)
```powershell
# Install Java 17
choco install openjdk17

# Install Maven
choco install maven

# Install Git
choco install git
```

#### macOS (using Homebrew)
```bash
# Install Java 17
brew install openjdk@17

# Install Maven
brew install maven

# Git usually comes pre-installed
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk maven git
```

### Verification
```bash
java -version          # Should show Java 17
mvn -version          # Should show Maven 3.6+
git --version         # Should show Git 2.0+
```

---

## Local Development Setup

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/voting_app.git
cd voting_app
```

### 2. Verify Project Structure

```
voting_app/
├── src/
│   ├── main/
│   │   ├── java/com/voting/app/
│   │   │   ├── VotingApplication.java          # Main Spring Boot class
│   │   │   ├── controller/VoteController.java  # API endpoints
│   │   │   ├── entity/Vote.java                # Database entity
│   │   │   ├── repository/VoteRepository.java  # Data access layer
│   │   │   └── service/VoteService.java        # Business logic
│   │   └── resources/
│   │       ├── application.properties          # App config
│   │       ├── static/                         # CSS, JS, images
│   │       └── templates/
│   │           ├── index.html                  # Voting page
│   │           └── results.html                # Results page
│   └── test/
├── .github/
│   └── workflows/
│       └── deploy.yml                          # GitHub Actions workflow
├── .ebextensions/
│   ├── 01_proxy.config                         # Nginx proxy setup
│   └── 02_environment.config                   # EB environment config
├── pom.xml                                      # Maven dependencies
├── Procfile                                     # Elastic Beanstalk startup
└── README.md                                    # This file
```

### 3. Build Locally

```bash
# Download dependencies and build
mvn clean package

# Output: target/voting-app-1.0.0.jar
```

### 4. Run Locally

```bash
# Method 1: Using Maven
mvn spring-boot:run

# Method 2: Using JAR directly
java -jar target/voting-app-1.0.0.jar

# Application will start on http://localhost:5000
```

### 5. Access the Application

- **Voting Page**: http://localhost:5000/
- **Results Page**: http://localhost:5000/results
- **H2 Console**: http://localhost:5000/h2-console (for debugging)

---

## Application Architecture

### Component Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     Web Browser (UI)                         │
│                    ↓         ↓         ↓                     │
│            index.html  results.html  static files             │
└──────────────────────────┬──────────────────────────────────┘
                           │
                    ┌──────▼──────┐
                    │ Spring Boot │
                    │  Thymeleaf  │
                    └──────┬──────┘
                           │
         ┌─────────────────┼─────────────────┐
         │                 │                 │
    ┌────▼────┐    ┌───────▼──────┐  ┌──────▼─────┐
    │Controller│    │  Service     │  │ Repository│
    │(REST API)│───►│ (Business    │──►│(Data      │
    │endpoints │    │  Logic)      │  │ Access)   │
    └──────────┘    └──────────────┘  └──────┬────┘
                                              │
                                    ┌─────────▼─────────┐
                                    │ H2 Database       │
                                    │ (In-Memory)       │
                                    └───────────────────┘
```

### API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/` | Voting page (Thymeleaf) |
| GET | `/results` | Results page (Thymeleaf) |
| POST | `/api/votes` | Submit a vote |
| GET | `/api/votes` | Get all votes |
| GET | `/api/votes/count` | Get vote count by option |

---

## Building the Application

### Build Process

```bash
# Step 1: Clean previous builds
mvn clean

# Step 2: Build the project
mvn package

# Output locations:
# - JAR file: target/voting-app-1.0.0.jar
# - Classes: target/classes/
# - Dependencies: ~/.m2/repository/
```

### Build Artifacts

The Maven build produces:
- **voting-app-1.0.0.jar** - Executable JAR (Spring Boot fat JAR)
- **voting-app-1.0.0.jar.original** - Original JAR (without Spring Boot wrapper)

### Custom Build Options

```bash
# Skip tests during build (faster)
mvn clean package -DskipTests

# Build with specific Java version
mvn clean package -source 17 -target 17

# Verbose output for debugging
mvn clean package -X
```

### JAR File Details

- **Type**: Spring Boot Fat JAR (all dependencies included)
- **Size**: ~60-80 MB
- **Executable**: Yes (`java -jar voting-app-1.0.0.jar`)
- **Contains**: Application code + all dependencies + embedded Tomcat

---

## GitHub Actions CI/CD

### Workflow Overview

The GitHub Actions workflow automatically builds and deploys your application when you push to the `main` branch.

```
┌─────────────────┐
│   git push      │
│  to main        │
└────────┬────────┘
         │
    ┌────▼──────────────────────────────┐
    │ GitHub Actions Workflow Triggered  │
    └────┬──────────────────────────────┘
         │
    ┌────▼────────────┐
    │ 1. Checkout     │
    │    Code         │
    └────┬────────────┘
         │
    ┌────▼────────────┐
    │ 2. Setup Java   │
    │    JDK 17       │
    └────┬────────────┘
         │
    ┌────▼────────────┐
    │ 3. Cache Maven  │
    │    Packages     │
    └────┬────────────┘
         │
    ┌────▼────────────┐
    │ 4. Build JAR    │
    │    with Maven   │
    └────┬────────────┘
         │
    ┌────▼────────────┐
    │ 5. Create ZIP   │
    │    Package      │
    └────┬────────────┘
         │
    ┌────▼────────────────────────┐
    │ 6. Deploy to Elastic        │
    │    Beanstalk                │
    └─────────────────────────────┘
```

### Workflow File: `.github/workflows/deploy.yml`

```yaml
name: Deploy to AWS Elastic Beanstalk

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'

    - name: Cache Maven packages
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
        restore-keys: ${{ runner.os }}-m2

    - name: Build with Maven
      run: mvn clean package -DskipTests

    - name: Generate deployment package
      run: |
        mkdir -p deploy
        find target -maxdepth 1 -name "*.jar" -type f -exec cp {} deploy/ \;
        cp -r .ebextensions deploy/ 2>/dev/null || true
        cp Procfile deploy/ 2>/dev/null || true
        cd deploy
        zip -r ../voting-app-${{ github.sha }}.zip .
        cd ..

    - name: Deploy to Elastic Beanstalk
      uses: einaregilsson/beanstalk-deploy@v21
      with:
        aws_access_key: ${{ secrets.AWS_ACCESS_KEY_ID }}
        aws_secret_key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
        application_name: voting-app
        environment_name: voting-app-env
        region: ${{ secrets.AWS_REGION }}
        version_label: ${{ github.sha }}
        version_description: ${{ github.sha }}
        deployment_package: voting-app-${{ github.sha }}.zip
```

### Key Configuration

- **Trigger**: Automatically runs on `push` to `main` branch
- **Runner**: Ubuntu Latest (Ubuntu 22.04 LTS)
- **Java Version**: JDK 17 (Temurin/Eclipse distribution)
- **Maven Cache**: Speeds up builds by caching dependencies
- **Skip Tests**: Tests are skipped for faster deployments
- **Artifact**: ZIP file with JAR + configuration files
- **Deployment**: Uses `einaregilsson/beanstalk-deploy@v21` action

### GitHub Secrets Setup

Before deployment, configure these secrets in GitHub:

1. Go to **Settings → Secrets and variables → Actions**
2. Create three secrets:

| Secret Name | Value | Example |
|-------------|-------|---------|
| `AWS_ACCESS_KEY_ID` | Your AWS access key | `AKIA...` |
| `AWS_SECRET_ACCESS_KEY` | Your AWS secret key | `ZlFv...` |
| `AWS_REGION` | AWS region | `eu-north-1` |

⚠️ **Never commit these to GitHub!** Use GitHub Secrets only.

### Monitoring Workflow

1. Go to **Actions** tab in GitHub
2. Click on latest workflow run
3. View real-time logs for each step
4. Check for errors in any step

---

## AWS Deployment

### Step 1: Create AWS Account

1. Visit https://aws.amazon.com/
2. Click **Create an AWS Account**
3. Follow the verification process
4. Set up billing information

### Step 2: Create IAM User for Deployment

```bash
# Using AWS Management Console:

1. Go to IAM Console
2. Click Users → Create User
3. Username: "github-deployer"
4. Enable "Programmatic access"
5. Attach policies:
   - AWSElasticBeanstalkFullAccess
   - IAMFullAccess
6. Download CSV with Access Key ID and Secret Access Key
```

### Step 3: Create Elastic Beanstalk Application

Using AWS Console:

```bash
1. Go to Elastic Beanstalk Console
2. Click "Create Application"
3. Application name: voting-app
4. Platform: Java 17 running on 64bit Amazon Linux 2
5. Application code: Sample application (we'll deploy ours)
6. Click "Create application"
```

Or using AWS CLI:

```bash
# Configure AWS CLI first
aws configure
# Enter your Access Key ID, Secret Key, region, and output format

# Initialize Elastic Beanstalk
eb init -p "Java 17 running on 64bit Amazon Linux 2" voting-app --region eu-north-1

# Create environment
eb create voting-app-env --instance-type t3.micro
```

### Step 4: Configure GitHub Secrets

Add these to your GitHub repository (Settings → Secrets):

```bash
AWS_ACCESS_KEY_ID=AKIA...
AWS_SECRET_ACCESS_KEY=ZlFv...
AWS_REGION=eu-north-1
```

### Step 5: Deploy via GitHub Actions

Simply push to main:

```bash
git add .
git commit -m "Trigger deployment"
git push origin main
```

The workflow will automatically build and deploy!

### Step 6: Access Your Application

After successful deployment:

```
http://voting-app-env.eba-xxxxxxxx.eu-north-1.elasticbeanstalk.com
```

Find the exact URL in Elastic Beanstalk Console under "Domain"

---

## Issues Faced & Solutions

### Issue 1: EISDIR - Illegal Operation on a Directory

**Error Message:**
```
Error: Deployment failed: Error: EISDIR: illegal operation on a directory, read
```

**Root Cause:**
The GitHub Actions workflow was trying to copy `target/*.jar` directly as a file, but when the glob pattern didn't match properly, it attempted to read the entire `target/` directory.

**Solution:**
- Changed to use `find` command with proper file type filtering
- Created a ZIP file explicitly instead of passing a directory
- Updated deployment to reference the ZIP file

**Files Changed:**
- `.github/workflows/deploy.yml` - Modified generate package step

---

### Issue 2: 502 Bad Gateway Error

**Error Message:**
```
502 Bad Gateway
```

**Root Causes:**
1. **Port Mismatch**: Application running on port 8080, but Elastic Beanstalk expects port 5000
2. **Hardcoded JAR Name**: Procfile referenced specific version, but build outputs different names
3. **Missing Proxy Configuration**: No Nginx configuration to route traffic properly

**Solutions Implemented:**

**1. Updated application.properties:**
```properties
# Changed from 8080 to 5000
server.port=${SERVER_PORT:5000}
```

**2. Updated Procfile:**
```bash
# Changed from hardcoded name to dynamic lookup
web: java -jar $(ls -t *.jar | head -1)
```

**3. Created Nginx Proxy Configuration (.ebextensions/01_proxy.config):**
- Routes HTTP traffic (port 80) to application (port 5000)
- Configures headers for proper request forwarding
- Enables keep-alive connections

**4. Created Environment Configuration (.ebextensions/02_environment.config):**
- Sets JVM memory limits (-Xmx256m -Xms256m)
- Configures CloudWatch logging
- Sets SERVER_PORT environment variable

**Files Changed:**
- `src/main/resources/application.properties`
- `Procfile`
- `.ebextensions/01_proxy.config` (new)
- `.ebextensions/02_environment.config` (new)

---

### Issue 3: Exposed AWS Credentials in Workflow File

**Security Issue:**
AWS credentials were hardcoded in the workflow file, exposing them to anyone with repository access.

**Solution:**
- Moved credentials to GitHub Secrets
- Updated workflow to reference secrets with `${{ secrets.SECRET_NAME }}`
- Credentials are never logged or displayed in workflow output

---

## Troubleshooting

### Application Won't Start Locally

**Problem:** `java -jar` command fails

**Solutions:**
1. Verify Java is installed: `java -version`
2. Check JAR exists: `ls target/voting-app-1.0.0.jar`
3. Rebuild JAR: `mvn clean package`
4. Check logs for errors: Run with verbose output

```bash
java -jar target/voting-app-1.0.0.jar -Xmx512m
```

### Build Fails with Maven Errors

**Problem:** `mvn clean package` returns errors

**Solutions:**
1. Clear Maven cache: `mvn clean`
2. Force download dependencies: `mvn dependency:resolve`
3. Check Java version: `java -version` (must be 17+)
4. Verify pom.xml syntax: `mvn validate`
5. Check internet connection for downloading dependencies

### GitHub Actions Workflow Fails

**Problem:** Workflow shows red X

**Solutions:**
1. Click on failed workflow in GitHub Actions tab
2. View logs for each step
3. Common causes:
   - Invalid GitHub Secrets (typo or not created)
   - Maven build failure (check Java version)
   - AWS credentials invalid or lacking permissions
   - Elastic Beanstalk environment doesn't exist

### Deployment Succeeds but Application Shows 502

**Solutions:**
1. **Wait for deployment**: Elastic Beanstalk needs 3-5 minutes to fully start
2. **Check application logs**:
   ```bash
   eb logs
   ```
3. **Verify environment is healthy**:
   ```bash
   eb health
   ```
4. **Restart environment**:
   ```bash
   eb restart
   ```
5. **Check security group**: Ensure port 80 is open in inbound rules

### High Costs on AWS

**Solutions:**
1. Use t3.micro (free tier eligible for 12 months)
2. Delete unused environments: `eb terminate`
3. Set up auto-scaling to reduce instances when idle
4. Monitor CloudWatch for unusual activity

### Database Shows No Data

**Note:** H2 in-memory database resets when application restarts!

**Solutions:**
1. For production, migrate to RDS (Relational Database Service)
2. Use environment variables to configure database URL
3. Consider adding persistence with file-based H2

### Application Timeout During Deployment

**Solutions:**
1. Check Elastic Beanstalk logs in AWS Console
2. Increase timeout in deployment configuration
3. Ensure JAR file is properly created:
   ```bash
   mvn clean package -DskipTests
   unzip -l target/voting-app-1.0.0.jar | head -20
   ```
4. Check instance has enough memory (t3.micro has 1GB)

---

## Monitoring & Maintenance

### Monitor Deployments

**Using GitHub:**
```bash
# View workflow runs
1. Go to Actions tab
2. Click on workflow name
3. View logs for each step
4. Check deployment history
```

**Using AWS Elastic Beanstalk:**
```bash
# View environment health
eb health

# View recent logs
eb logs

# SSH into instance (if needed)
eb ssh
```

### View Application Logs

**Locally:**
```bash
# Spring Boot shows logs in terminal when running
mvn spring-boot:run
```

**On Elastic Beanstalk:**
```bash
# Fetch all logs
eb logs --stream

# SSH and view directly
eb ssh
tail -f /var/log/eb-activity.log
```

### Update Application

To deploy a new version:

```bash
# Make code changes
git add .
git commit -m "Your message"
git push origin main

# GitHub Actions automatically builds and deploys
# Monitor in GitHub Actions tab
```

### Schedule Updates

- Daily: Check AWS billing to monitor costs
- Weekly: Review CloudWatch metrics
- Monthly: Review application logs for errors
- As needed: Update dependencies in pom.xml

### Backup Data

Since using H2 in-memory database:
- Data is NOT persisted between deployments
- For production data persistence, migrate to RDS

```bash
# Future: Set up RDS
aws rds create-db-instance --db-instance-identifier voting-app-db \
  --db-instance-class db.t3.micro --engine mysql
```

### Cost Management

**Free Tier (12 months):**
- 750 hours/month of t3.micro instance
- 20 GB of data transfer
- RDS free tier eligible

**After Free Tier:**
- t3.micro: ~$8-10/month
- Data transfer: $0.09/GB
- Consider stopping non-production environments

### Scaling

**Horizontal Scaling (Add Instances):**
```bash
eb scale 2  # Scale to 2 instances
```

**Vertical Scaling (Bigger Instance):**
```bash
eb scale --size t3.small
```

**Auto-Scaling Configuration:**
Set up in Elastic Beanstalk Console → Capacity

---

## Quick Reference

### Useful Commands

```bash
# Local Development
mvn clean package                    # Build JAR
mvn spring-boot:run                 # Run locally
mvn clean package -DskipTests        # Fast build

# Git Workflow
git status                           # Check changes
git add .                            # Stage changes
git commit -m "message"              # Commit changes
git push origin main                 # Trigger deployment

# AWS CLI
aws configure                        # Setup credentials
eb init                              # Initialize EB
eb create                            # Create environment
eb deploy                            # Deploy current version
eb logs                              # View logs
eb health                            # Check health
eb terminate                         # Delete environment

# Troubleshooting
java -jar target/voting-app-1.0.0.jar
mvn validate                         # Check pom.xml
mvn dependency:tree                  # View dependencies
```

### Important Files

| File | Purpose |
|------|---------|
| `pom.xml` | Maven dependencies and build config |
| `Procfile` | Elastic Beanstalk startup command |
| `src/main/resources/application.properties` | Spring Boot configuration |
| `.github/workflows/deploy.yml` | CI/CD pipeline definition |
| `.ebextensions/01_proxy.config` | Nginx proxy configuration |
| `.ebextensions/02_environment.config` | EB environment settings |

### Contact & Support

- **GitHub Issues**: Report bugs or request features
- **AWS Support**: Create support tickets in AWS Console
- **Documentation**: 
  - Spring Boot: https://spring.io/projects/spring-boot
  - Elastic Beanstalk: https://aws.amazon.com/elasticbeanstalk/
  - Maven: https://maven.apache.org/

---

## Summary

This document covers the complete lifecycle of the Voting Application:

✅ **Development**: Local setup and running  
✅ **Building**: Maven build process and artifacts  
✅ **CI/CD**: GitHub Actions automated pipeline  
✅ **Deployment**: AWS Elastic Beanstalk configuration  
✅ **Issues**: Problems faced and solutions implemented  
✅ **Maintenance**: Monitoring and cost management  

**Happy coding and deploying!** 🚀
