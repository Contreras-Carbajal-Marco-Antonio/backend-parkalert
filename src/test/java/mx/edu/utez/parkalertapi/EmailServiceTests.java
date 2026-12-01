package mx.edu.utez.parkalertapi;

import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeMessage;
import mx.edu.utez.parkalertapi.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Arma el correo de recuperación como con SMTP real, pero sin conectarse a ningún servidor. */
class EmailServiceTests {

    @Test
    void buildsRecoveryEmailWithPlainTextAndHtml() throws Exception {
        List<MimeMessage> sent = new ArrayList<>();
        JavaMailSenderImpl sender = new JavaMailSenderImpl() {
            @Override
            public void send(MimeMessage... messages) {
                sent.addAll(List.of(messages));
            }
        };
        EmailService service = new EmailService(providerOf(sender), "parkalert@example.com", "", "ParkAlert");

        service.sendRecoveryCode("cliente@example.com", "Cliente", "1234", 15);

        assertEquals(1, sent.size());
        MimeMessage message = sent.get(0);
        message.saveChanges();
        assertTrue(message.getContent() instanceof Multipart, "El correo debe ser multipart (texto + HTML)");
        assertEquals("cliente@example.com", message.getAllRecipients()[0].toString());
    }

    private static ObjectProvider<JavaMailSender> providerOf(JavaMailSender sender) {
        return new ObjectProvider<>() {
            @Override
            public JavaMailSender getObject() {
                return sender;
            }

            @Override
            public JavaMailSender getObject(Object... args) {
                return sender;
            }

            @Override
            public JavaMailSender getIfAvailable() {
                return sender;
            }

            @Override
            public JavaMailSender getIfUnique() {
                return sender;
            }
        };
    }
}
