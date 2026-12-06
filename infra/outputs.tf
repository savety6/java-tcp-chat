output "public_ip" {
  description = "Address for the students"
  value       = aws_instance.chat.public_ip
}

output "ssh" {
  value = "ssh ec2-user@${aws_instance.chat.public_ip}"
}

output "copy_students" {
  value = "scp server/students.csv ec2-user@${aws_instance.chat.public_ip}:/opt/chat/server/students.csv"
}

output "start_chat" {
  value = "ssh ec2-user@${aws_instance.chat.public_ip} 'cd /opt/chat && docker compose up -d && docker compose logs -f'"
}


