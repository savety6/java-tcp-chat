terraform {
  required_version = ">= 1.6"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

provider "aws" {
  region  = var.region
  profile = var.aws_profile

  default_tags {
    tags = {
      Project = "java-tcp-chat"
    }
  }
}

data "aws_vpc" "default" {
  default = true
}

data "aws_ssm_parameter" "amazon_linux_arm64" {
  name = "/aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-arm64"
}

resource "aws_key_pair" "teacher" {
  key_name   = "java-chat-teacher"
  public_key = file(pathexpand(var.public_key_path))
}

resource "aws_security_group" "chat" {
  name        = "java-chat"
  description = "SSH and chat port for the Java TCP chat"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "SSH"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  ingress {
    description = "Chat"
    from_port   = var.chat_port
    to_port     = var.chat_port
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    description = "All outbound traffic"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_instance" "chat" {
  ami                    = data.aws_ssm_parameter.amazon_linux_arm64.insecure_value
  instance_type          = var.instance_type
  key_name               = aws_key_pair.teacher.key_name
  vpc_security_group_ids = [aws_security_group.chat.id]

  user_data = templatefile("${path.module}/user-data.sh", {
    repo_url = var.repo_url
  })
  user_data_replace_on_change = true

  metadata_options {
    http_tokens = "required"
  }

  root_block_device {
    volume_type = "gp3"
    volume_size = 10
    encrypted   = true
  }

  tags = {
    Name = "java-chat"
  }
}
