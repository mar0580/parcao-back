package com.parcao.notificacoes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty("parcao.email.habilitado")
class Email {

    private static final Logger LOG = LoggerFactory.getLogger(Email.class);

    private final JavaMailSender sender;
    private final String remetente;
    private final String destinatario;
    private final String copia;

    Email(JavaMailSender sender, @Value("${spring.mail.username}") String remetente,
          @Value("${spring.mail.recipient.user}") String destinatario, @Value("${spring.mail.recipient.dev}") String copia) {
        this.sender = sender;
        this.remetente = remetente;
        this.destinatario = destinatario;
        this.copia = copia;
    }

    void enviar(String assunto, String texto) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(destinatario);
        mensagem.setCc(copia);
        mensagem.setSubject(assunto);
        mensagem.setText(texto);
        try {
            sender.send(mensagem);
        } catch (MailException e) {
            LOG.error("Falha ao enviar e-mail \"{}\"", assunto, e);
        }
    }
}
