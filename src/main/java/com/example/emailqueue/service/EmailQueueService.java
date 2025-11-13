package com.example.emailqueue.service;

import com.example.emailqueue.entity.EmailQueue;
import com.example.emailqueue.entity.EmailStatus;
import com.example.emailqueue.entity.Product;
import com.example.emailqueue.repository.EmailQueueRepository;
import com.example.emailqueue.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailQueueService {

    private static final Logger log = LoggerFactory.getLogger(EmailQueueService.class);

    private final EmailQueueRepository emailQueueRepository;
    private final ProductRepository productRepository;
    private final JavaMailSender mailSender;
    private final EmailComposer emailComposer;

    public EmailQueueService(EmailQueueRepository emailQueueRepository,
                             ProductRepository productRepository,
                             JavaMailSender mailSender,
                             EmailComposer emailComposer) {
        this.emailQueueRepository = emailQueueRepository;
        this.productRepository = productRepository;
        this.mailSender = mailSender;
        this.emailComposer = emailComposer;
    }

    public void enqueueEmail(String recipient, String subject, String message, List<Long> productIds) {
        String productIdsStr = productIds == null || productIds.isEmpty()
                ? ""
                : productIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        EmailQueue emailQueue = new EmailQueue(recipient, subject, message, productIdsStr);
        emailQueueRepository.save(emailQueue);
        log.info("Enqueued email to {} with products {}", recipient, productIdsStr);
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processQueue() {
        List<EmailQueue> pendingEmails = emailQueueRepository.findTop10ByStatusOrderByCreatedAtAsc(EmailStatus.PENDING);
        if (pendingEmails.isEmpty()) {
            return;
        }
        log.info("Processing {} emails from queue", pendingEmails.size());

        for (EmailQueue email : pendingEmails) {
            try {
                email.setStatus(EmailStatus.IN_PROGRESS);
                email.setUpdatedAt(LocalDateTime.now());
                emailQueueRepository.save(email);

                sendEmailNow(email);

                email.setStatus(EmailStatus.SENT);
                email.setUpdatedAt(LocalDateTime.now());
                email.setErrorMessage(null);
                emailQueueRepository.save(email);
            } catch (Exception ex) {
                log.error("Failed to send email id {}: {}", email.getId(), ex.getMessage(), ex);
                email.setStatus(EmailStatus.FAILED);
                email.setUpdatedAt(LocalDateTime.now());
                email.setErrorMessage(ex.getMessage());
                emailQueueRepository.save(email);
            }
        }
    }

    private void sendEmailNow(EmailQueue email) throws MessagingException, MailException {
        List<Long> productIds = parseProductIds(email.getProductIds());
        List<Product> products = productIds.isEmpty()
                ? Collections.emptyList()
                : productRepository.findAllById(productIds);

        String htmlContent = emailComposer.buildProductEmail(email.getMessage(), products);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
        helper.setTo(email.getRecipient());
        helper.setSubject(email.getSubject());
        helper.setText(htmlContent, true);
        mailSender.send(mimeMessage);
    }

    private List<Long> parseProductIds(String productIds) {
        if (productIds == null || productIds.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(productIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }
}
