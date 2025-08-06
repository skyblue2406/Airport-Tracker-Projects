#!/bin/bash

# Airport Tracker Deployment Script
# This script deploys the CloudFormation stack and manages the infrastructure

set -e

# Configuration
STACK_NAME="airport-tracker"
REGION="us-east-1"
PROFILE="default"
ENVIRONMENT="dev"
TEMPLATE_FILE="cloudformation/infrastructure.yml"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if AWS CLI is installed
check_aws_cli() {
    if ! command -v aws &> /dev/null; then
        print_error "AWS CLI is not installed. Please install it first."
        exit 1
    fi
    print_success "AWS CLI is installed"
}

# Function to check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install it first."
        exit 1
    fi
    print_success "Docker is installed"
}

# Function to validate CloudFormation template
validate_template() {
    print_status "Validating CloudFormation template..."
    aws cloudformation validate-template \
        --template-body file://$TEMPLATE_FILE \
        --region $REGION \
        --profile $PROFILE
    print_success "Template validation successful"
}

# Function to deploy CloudFormation stack
deploy_stack() {
    print_status "Deploying CloudFormation stack: $STACK_NAME-$ENVIRONMENT"
    
    aws cloudformation deploy \
        --template-file $TEMPLATE_FILE \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --parameter-overrides Environment=$ENVIRONMENT \
        --capabilities CAPABILITY_IAM \
        --region $REGION \
        --profile $PROFILE \
        --no-fail-on-empty-changeset
    
    if [ $? -eq 0 ]; then
        print_success "Stack deployment completed successfully"
    else
        print_error "Stack deployment failed"
        exit 1
    fi
}

# Function to get stack outputs
get_stack_outputs() {
    print_status "Getting stack outputs..."
    
    ECR_URI=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='ECRRepositoryURI'].OutputValue" \
        --output text)
    
    S3_BUCKET=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='S3BucketName'].OutputValue" \
        --output text)
    
    DYNAMODB_TABLE=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='DynamoDBTableName'].OutputValue" \
        --output text)
    
    LOAD_BALANCER_DNS=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='LoadBalancerDNS'].OutputValue" \
        --output text)
    
    echo "ECR Repository URI: $ECR_URI"
    echo "S3 Bucket Name: $S3_BUCKET"
    echo "DynamoDB Table Name: $DYNAMODB_TABLE"
    echo "Load Balancer DNS: $LOAD_BALANCER_DNS"
    
    # Save outputs to file for CI/CD pipeline
    cat > stack-outputs.env << EOF
ECR_URI=$ECR_URI
S3_BUCKET=$S3_BUCKET
DYNAMODB_TABLE=$DYNAMODB_TABLE
LOAD_BALANCER_DNS=$LOAD_BALANCER_DNS
EOF
    
    print_success "Stack outputs saved to stack-outputs.env"
}

# Function to build and push Docker image
build_and_push_image() {
    print_status "Building and pushing Docker image..."
    
    # Get ECR login token
    aws ecr get-login-password --region $REGION --profile $PROFILE | docker login --username AWS --password-stdin $ECR_URI
    
    # Build Docker image
    docker build -t airport-tracker:latest .
    
    # Tag image for ECR
    docker tag airport-tracker:latest $ECR_URI:latest
    docker tag airport-tracker:latest $ECR_URI:$(git rev-parse --short HEAD)
    
    # Push image to ECR
    docker push $ECR_URI:latest
    docker push $ECR_URI:$(git rev-parse --short HEAD)
    
    print_success "Docker image pushed successfully"
}

# Function to update ECS service
update_ecs_service() {
    print_status "Updating ECS service..."
    
    ECS_CLUSTER=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='ECSClusterName'].OutputValue" \
        --output text)
    
    ECS_SERVICE=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='ECSServiceName'].OutputValue" \
        --output text)
    
    aws ecs update-service \
        --cluster $ECS_CLUSTER \
        --service $ECS_SERVICE \
        --force-new-deployment \
        --region $REGION \
        --profile $PROFILE
    
    print_success "ECS service update initiated"
}

# Function to wait for deployment
wait_for_deployment() {
    print_status "Waiting for deployment to complete..."
    
    ECS_CLUSTER=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='ECSClusterName'].OutputValue" \
        --output text)
    
    ECS_SERVICE=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='ECSServiceName'].OutputValue" \
        --output text)
    
    aws ecs wait services-stable \
        --cluster $ECS_CLUSTER \
        --services $ECS_SERVICE \
        --region $REGION \
        --profile $PROFILE
    
    print_success "Deployment completed successfully"
}

# Function to run smoke tests
run_smoke_tests() {
    print_status "Running smoke tests..."
    
    LOAD_BALANCER_DNS=$(aws cloudformation describe-stacks \
        --stack-name $STACK_NAME-$ENVIRONMENT \
        --region $REGION \
        --profile $PROFILE \
        --query "Stacks[0].Outputs[?OutputKey=='LoadBalancerDNS'].OutputValue" \
        --output text)
    
    # Wait for load balancer to be ready
    sleep 30
    
    # Test health endpoint
    if curl -f "http://$LOAD_BALANCER_DNS/health" > /dev/null 2>&1; then
        print_success "Health check passed"
    else
        print_warning "Health check failed - service might still be starting up"
    fi
    
    # Test API endpoints
    if curl -f "http://$LOAD_BALANCER_DNS/api/airports" > /dev/null 2>&1; then
        print_success "API endpoints are accessible"
    else
        print_warning "API endpoints not yet accessible - service might still be starting up"
    fi
}

# Function to delete stack
delete_stack() {
    print_warning "Deleting CloudFormation stack: $STACK_NAME-$ENVIRONMENT"
    read -p "Are you sure you want to delete the stack? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        aws cloudformation delete-stack \
            --stack-name $STACK_NAME-$ENVIRONMENT \
            --region $REGION \
            --profile $PROFILE
        
        print_status "Stack deletion initiated"
        
        aws cloudformation wait stack-delete-complete \
            --stack-name $STACK_NAME-$ENVIRONMENT \
            --region $REGION \
            --profile $PROFILE
        
        print_success "Stack deleted successfully"
    else
        print_status "Stack deletion cancelled"
    fi
}

# Function to show help
show_help() {
    echo "Airport Tracker Deployment Script"
    echo ""
    echo "Usage: $0 [COMMAND] [OPTIONS]"
    echo ""
    echo "Commands:"
    echo "  deploy      Deploy the complete infrastructure and application"
    echo "  validate    Validate CloudFormation template"
    echo "  build       Build and push Docker image"
    echo "  update      Update ECS service with new deployment"
    echo "  test        Run smoke tests"
    echo "  outputs     Get stack outputs"
    echo "  delete      Delete the CloudFormation stack"
    echo "  help        Show this help message"
    echo ""
    echo "Options:"
    echo "  -e, --environment ENV    Set environment (dev, staging, prod) [default: dev]"
    echo "  -r, --region REGION      Set AWS region [default: us-east-1]"
    echo "  -p, --profile PROFILE    Set AWS profile [default: default]"
    echo ""
    echo "Examples:"
    echo "  $0 deploy -e staging"
    echo "  $0 build -e prod"
    echo "  $0 delete -e dev"
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -e|--environment)
            ENVIRONMENT="$2"
            shift 2
            ;;
        -r|--region)
            REGION="$2"
            shift 2
            ;;
        -p|--profile)
            PROFILE="$2"
            shift 2
            ;;
        deploy|validate|build|update|test|outputs|delete|help)
            COMMAND="$1"
            shift
            ;;
        *)
            print_error "Unknown option: $1"
            show_help
            exit 1
            ;;
    esac
done

# Set default command if none provided
if [ -z "$COMMAND" ]; then
    COMMAND="help"
fi

# Main execution
print_status "Airport Tracker Deployment Script"
print_status "Environment: $ENVIRONMENT"
print_status "Region: $REGION"
print_status "Profile: $PROFILE"
echo ""

case $COMMAND in
    deploy)
        check_aws_cli
        check_docker
        validate_template
        deploy_stack
        get_stack_outputs
        build_and_push_image
        update_ecs_service
        wait_for_deployment
        run_smoke_tests
        print_success "Full deployment completed successfully!"
        ;;
    validate)
        check_aws_cli
        validate_template
        ;;
    build)
        check_aws_cli
        check_docker
        get_stack_outputs
        source stack-outputs.env
        build_and_push_image
        ;;
    update)
        check_aws_cli
        update_ecs_service
        wait_for_deployment
        run_smoke_tests
        ;;
    test)
        run_smoke_tests
        ;;
    outputs)
        check_aws_cli
        get_stack_outputs
        ;;
    delete)
        check_aws_cli
        delete_stack
        ;;
    help)
        show_help
        ;;
    *)
        print_error "Unknown command: $COMMAND"
        show_help
        exit 1
        ;;
esac