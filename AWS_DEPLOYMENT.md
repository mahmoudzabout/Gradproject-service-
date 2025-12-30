# AWS Lambda Deployment Guide

This guide explains how to deploy the Competition Platform to AWS Lambda with Function URL and AWS RDS MySQL database.

## Prerequisites

1. **AWS Account** with appropriate permissions
2. **AWS CLI** installed and configured
3. **Java 17** installed
4. **Maven 3.6+** installed

## Step 1: Create AWS RDS MySQL Database

### Option A: Using AWS Console

1. Go to **AWS RDS Console** → **Create database**
2. Choose **MySQL** (version 8.0+)
3. Select **Free tier** or your preferred tier
4. Configure:
   - **DB instance identifier**: `competition-db`
   - **Master username**: `admin`
   - **Master password**: Choose a strong password
5. Under **Connectivity**:
   - **Public access**: Yes (for initial setup)
   - **VPC security group**: Create new → Allow inbound on port 3306
6. Under **Additional configuration**:
   - **Initial database name**: `competitiondb`
7. Click **Create database**
8. Note down the **Endpoint** (e.g., `competition-db.xxx.us-east-1.rds.amazonaws.com`)

### Option B: Using AWS CLI

```bash
# Create RDS MySQL instance
aws rds create-db-instance \
    --db-instance-identifier competition-db \
    --db-instance-class db.t3.micro \
    --engine mysql \
    --engine-version 8.0 \
    --master-username admin \
    --master-user-password YOUR_PASSWORD \
    --allocated-storage 20 \
    --db-name competitiondb \
    --publicly-accessible \
    --backup-retention-period 0

# Wait for the instance to be available
aws rds wait db-instance-available --db-instance-identifier competition-db

# Get the endpoint
aws rds describe-db-instances \
    --db-instance-identifier competition-db \
    --query 'DBInstances[0].Endpoint.Address' \
    --output text
```

## Step 2: Build the Lambda Package

```bash
# Navigate to project directory
cd "/Users/mkzabout/Downloads/final project"

# Clean and build the project (creates shaded JAR)
mvn clean package -DskipTests

# The JAR will be at: target/competition-platform-1.0.0.jar
```

## Step 3: Create AWS Lambda Function

### Using AWS Console

1. Go to **AWS Lambda Console** → **Create function**
2. Choose **Author from scratch**
3. Configure:
   - **Function name**: `competition-platform`
   - **Runtime**: Java 17
   - **Architecture**: x86_64
4. Click **Create function**

### Configure Lambda Settings

1. **General configuration**:
   - **Memory**: 1024 MB (minimum for Spring Boot)
   - **Timeout**: 60 seconds (for cold starts)
   - **Ephemeral storage**: 512 MB

2. **Upload code**:
   - Click **Upload from** → **.zip or .jar file**
   - Upload `target/competition-platform-1.0.0.jar`

3. **Runtime settings**:
   - **Handler**: `com.competition.StreamLambdaHandler::handleRequest`

4. **Environment variables** (Configuration → Environment variables):
   ```
   RDS_HOSTNAME = your-rds-endpoint.us-east-1.rds.amazonaws.com
   RDS_PORT = 3306
   RDS_DB_NAME = competitiondb
   RDS_USERNAME = admin
   RDS_PASSWORD = your-password
   SPRING_PROFILES_ACTIVE = aws
   ```

### Using AWS CLI

```bash
# Create the Lambda function
aws lambda create-function \
    --function-name competition-platform \
    --runtime java17 \
    --handler com.competition.StreamLambdaHandler::handleRequest \
    --memory-size 1024 \
    --timeout 60 \
    --role arn:aws:iam::YOUR_ACCOUNT_ID:role/YOUR_LAMBDA_ROLE \
    --zip-file fileb://target/competition-platform-1.0.0.jar \
    --environment "Variables={RDS_HOSTNAME=your-endpoint,RDS_PORT=3306,RDS_DB_NAME=competitiondb,RDS_USERNAME=admin,RDS_PASSWORD=your-password,SPRING_PROFILES_ACTIVE=aws}"

# Update function code (for updates)
aws lambda update-function-code \
    --function-name competition-platform \
    --zip-file fileb://target/competition-platform-1.0.0.jar
```

## Step 4: Create Function URL

### Using AWS Console

1. Go to your Lambda function
2. Click **Configuration** → **Function URL**
3. Click **Create function URL**
4. Configure:
   - **Auth type**: NONE (for public access) or AWS_IAM (for secured access)
   - **CORS**: Enable if needed
5. Click **Save**
6. Copy the **Function URL** (e.g., `https://xxxx.lambda-url.us-east-1.on.aws/`)

### Using AWS CLI

```bash
# Create function URL
aws lambda create-function-url-config \
    --function-name competition-platform \
    --auth-type NONE

# Get the function URL
aws lambda get-function-url-config \
    --function-name competition-platform \
    --query 'FunctionUrl' \
    --output text

# Add permission for public access (if auth-type is NONE)
aws lambda add-permission \
    --function-name competition-platform \
    --statement-id FunctionURLAllowPublicAccess \
    --action lambda:InvokeFunctionUrl \
    --principal "*" \
    --function-url-auth-type NONE
```

## Step 5: Configure VPC (If RDS is in VPC)

If your RDS is not publicly accessible, configure Lambda to be in the same VPC:

1. Go to Lambda → Configuration → VPC
2. Select the same VPC as your RDS
3. Select subnets in different AZs
4. Select security group that allows:
   - Outbound to RDS security group on port 3306
5. Ensure RDS security group allows inbound from Lambda security group

## Step 6: Test the Deployment

### Test via Function URL

```bash
# Replace with your Function URL
FUNCTION_URL="https://xxxx.lambda-url.us-east-1.on.aws"

# Register a user
curl -X POST "$FUNCTION_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","username":"testuser","bio":"Hello AWS!"}'

# Get all tracks
curl "$FUNCTION_URL/tracks"

# Create an announcement
curl -X POST "$FUNCTION_URL/announcements" \
  -H "Content-Type: application/json" \
  -d '{"title":"Welcome!","description":"Platform is live on AWS!"}'
```

## Configuration Summary

### Environment Variables for Lambda

| Variable | Description | Example |
|----------|-------------|---------|
| `RDS_HOSTNAME` | RDS endpoint | `mydb.xxx.us-east-1.rds.amazonaws.com` |
| `RDS_PORT` | Database port | `3306` |
| `RDS_DB_NAME` | Database name | `competitiondb` |
| `RDS_USERNAME` | Database username | `admin` |
| `RDS_PASSWORD` | Database password | `yourpassword` |
| `SPRING_PROFILES_ACTIVE` | Active profile | `aws` |

### application-aws.properties (Already configured)

The `application-aws.properties` file uses these environment variables:
```properties
spring.datasource.url=jdbc:mysql://${RDS_HOSTNAME}:${RDS_PORT}/${RDS_DB_NAME}
spring.datasource.username=${RDS_USERNAME}
spring.datasource.password=${RDS_PASSWORD}
```

## Cost Considerations

### Lambda
- First 1M requests/month: Free
- Then: $0.20 per 1M requests
- Compute: $0.00001667 per GB-second

### RDS (db.t3.micro)
- ~$12-15/month (varies by region)
- Storage: $0.115 per GB/month

### Tips to Reduce Costs
1. Use **Provisioned Concurrency** to reduce cold starts (costs more)
2. Use **db.t3.micro** for development/testing
3. Consider **Aurora Serverless v2** for variable workloads

## Troubleshooting

### Cold Start Issues
- Increase Lambda memory (also increases CPU)
- Enable **Snap Start** for Java (preview feature)
- Use **Provisioned Concurrency**

### Database Connection Issues
1. Check security groups allow Lambda → RDS
2. Verify environment variables are set
3. Check RDS is in same VPC (if applicable)
4. Test connection from Lambda VPC

### Timeout Issues
- Increase Lambda timeout (up to 15 minutes)
- Spring Boot cold starts can take 10-20 seconds

### Check Lambda Logs
```bash
# View recent logs
aws logs tail /aws/lambda/competition-platform --follow
```

## Updating the Application

```bash
# 1. Make your code changes

# 2. Rebuild
mvn clean package -DskipTests

# 3. Update Lambda
aws lambda update-function-code \
    --function-name competition-platform \
    --zip-file fileb://target/competition-platform-1.0.0.jar

# 4. Test
curl https://your-function-url/tracks
```

## Security Best Practices

1. **Never commit** database passwords to git
2. Use **AWS Secrets Manager** for sensitive data
3. Enable **AWS_IAM** auth type for production
4. Configure **VPC** properly to restrict database access
5. Enable **RDS encryption** at rest
6. Use **IAM roles** with least privilege
