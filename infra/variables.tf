variable "repo_url" {
  description = "Public Git URL of this project, cloned on the server at boot"
  type        = string
}

variable "region" {
  description = "AWS Region of the project"
  type        = string
  default     = "eu-north-1"
}

variable "aws_profile" {
  description = "AWS CLI profile used by Terraform"
  type        = string
  default     = "java-chat"
}

variable "instance_type" {
  description = "Free-plan eligible ARM instance"
  type        = string
  default     = "t4g.micro"
}

variable "public_key_path" {
  description = "SSH public key that may log in as ec2-user"
  type        = string
  default     = "~/.ssh/id_ed25519.pub"
}

variable "chat_port" {
  description = "TCP port of the chat server"
  type        = number
  default     = 6967
}
