package com.example.library.mail;

import lombok.AllArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@AllArgsConstructor
@Component
public class ConfirmationMailListener {
    private final JavaMailSender mailSender;
    private final EmailVerificationProperties properties;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendConfirmationMail(ConfirmationRequestedEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.from());
        message.setTo(event.email());
        message.setSubject("Potwierdź swój adres email");
        message.setText("""
                Cześć!

                Kliknij w link, aby potwierdzić rejestrację w bibliotece:
                %s/api/auth/confirm?token=%s

                Jeśli to nie Ty zakładałeś konto, zignoruj tę wiadomość.
                """.formatted(properties.baseUrl(), event.token()));
        mailSender.send(message);
    }
}
