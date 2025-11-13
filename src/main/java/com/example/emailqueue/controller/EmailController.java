package com.example.emailqueue.controller;

import com.example.emailqueue.entity.Product;
import com.example.emailqueue.repository.ProductRepository;
import com.example.emailqueue.service.EmailQueueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/email")
public class EmailController {

    private final ProductRepository productRepository;
    private final EmailQueueService emailQueueService;

    public EmailController(ProductRepository productRepository,
                           EmailQueueService emailQueueService) {
        this.productRepository = productRepository;
        this.emailQueueService = emailQueueService;
    }

    @GetMapping
    public String showForm(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        model.addAttribute("emailRequest", new EmailRequest());
        return "email-form";
    }

    @PostMapping("/send")
    public String enqueueEmail(@ModelAttribute EmailRequest emailRequest, Model model) {
        emailQueueService.enqueueEmail(
                emailRequest.getRecipient(),
                emailRequest.getSubject(),
                emailRequest.getMessage(),
                emailRequest.getProductIds()
        );
        model.addAttribute("success", true);
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("emailRequest", new EmailRequest());
        return "email-form";
    }

    public static class EmailRequest {
        private String recipient;
        private String subject;
        private String message;
        private List<Long> productIds;

        public String getRecipient() {
            return recipient;
        }

        public void setRecipient(String recipient) {
            this.recipient = recipient;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<Long> getProductIds() {
            return productIds;
        }

        public void setProductIds(List<Long> productIds) {
            this.productIds = productIds;
        }
    }
}
