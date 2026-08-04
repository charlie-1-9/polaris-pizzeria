package com.epiis.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${mail.sender.name:Polaris}")
    private String senderName;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderName);
        message.setTo(toEmail);
        message.setSubject("POLARIS - Codigo de verificacion");
        message.setText(
            "Hola!\n\n" +
            "Tu codigo de verificacion es:\n\n" +
            "   " + code + "\n\n" +
            "Este codigo expira en 5 minutos.\n" +
            "Si no solicitaste este codigo, ignora este mensaje.\n\n" +
            "Equipo POLARIS"
        );
        mailSender.send(message);
    }
}
