package mx.edu.utez.parkalertapi.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import mx.edu.utez.parkalertapi.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

import java.io.UnsupportedEncodingException;

/** Envío de correos por SMTP (código de recuperación de contraseña). */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String smtpUsername;
    private final String from;
    private final String fromName;

    public EmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${spring.mail.username:}") String smtpUsername,
            @Value("${parkalert.mail.from:}") String from,
            @Value("${parkalert.mail.from-name:ParkAlert}") String fromName
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.smtpUsername = smtpUsername;
        this.from = StringUtils.hasText(from) ? from : smtpUsername;
        this.fromName = fromName;
    }

    /** true si hay credenciales SMTP configuradas. */
    public boolean isConfigured() {
        return StringUtils.hasText(smtpUsername) && mailSenderProvider.getIfAvailable() != null;
    }

    public void sendRecoveryCode(String to, String userName, String code, long ttlMinutes) {
        if (!isConfigured()) {
            // Modo desarrollo: sin SMTP el código solo aparece en la consola del servidor
            log.warn("SMTP no configurado (MAIL_USERNAME vacío). Código de recuperación para {}: {}", to, code);
            return;
        }
        try {
            JavaMailSender sender = mailSenderProvider.getObject();
            MimeMessage message = sender.createMimeMessage();
            // multipart = true: el correo lleva versión de texto plano y versión HTML
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from, fromName);
            helper.setTo(to);
            helper.setSubject("ParkAlert - Código para recuperar tu contraseña");
            helper.setText(plainText(userName, code, ttlMinutes), html(userName, code, ttlMinutes));
            sender.send(message);
            log.info("Código de recuperación enviado a {}", to);
        } catch (MessagingException | MailException | UnsupportedEncodingException e) {
            log.error("No se pudo enviar el correo a {}", to, e);
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "No se pudo enviar el correo. Intenta de nuevo en unos minutos.");
        }
    }

    private String plainText(String userName, String code, long ttlMinutes) {
        return "Hola " + userName + ",\n\n"
                + "Tu código para recuperar tu contraseña de ParkAlert es: " + code + "\n\n"
                + "Vence en " + ttlMinutes + " minutos. Si no lo solicitaste, ignora este correo.";
    }

    private String html(String userName, String code, long ttlMinutes) {
        String safeName = HtmlUtils.htmlEscape(userName);
        return """
                <div style="font-family:Arial,sans-serif;max-width:420px;margin:auto;padding:24px;
                            border:1px solid #e2e8f0;border-radius:16px;color:#0f172a">
                  <h2 style="margin:0">Park<span style="color:#2563eb">Alert</span></h2>
                  <p>Hola <strong>%s</strong>,</p>
                  <p>Usa este código para restablecer tu contraseña:</p>
                  <p style="font-size:32px;font-weight:bold;letter-spacing:12px;text-align:center;
                            background:#eff6ff;color:#1d4ed8;padding:16px;border-radius:12px">%s</p>
                  <p style="color:#64748b;font-size:13px">El código vence en %d minutos.
                     Si no solicitaste el cambio, ignora este correo.</p>
                </div>
                """.formatted(safeName, code, ttlMinutes);
    }
}
