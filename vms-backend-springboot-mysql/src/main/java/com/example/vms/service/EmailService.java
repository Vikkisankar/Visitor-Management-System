package com.example.vms.service;

public interface EmailService {
    void send(String to, String subject, String body);
}
