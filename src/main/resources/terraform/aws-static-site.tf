variable "tenant_id" {
  description = "The ID of the client"
  type        = string
}

variable "project_name" {
  description = "The name of the project"
  type        = string
}

provider "aws" {
  region = "us-east-1"
}

# Creates a unique bucket name combining tenant and project
resource "aws_s3_bucket" "client_site_bucket" {
  bucket = "${var.tenant_id}-${var.project_name}-hosting"

  tags = {
    Tenant      = var.tenant_id
    ManagedBy   = "NexusOps"
    Environment = "Production"
  }
}

resource "aws_s3_bucket_website_configuration" "site_config" {
  bucket = aws_s3_bucket.client_site_bucket.id

  index_document {
    suffix = "index.html"
  }
}

output "website_endpoint" {
  value = aws_s3_bucket_website_configuration.site_config.website_endpoint
}