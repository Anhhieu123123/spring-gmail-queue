package com.example.emailqueue.service;

import com.example.emailqueue.entity.Product;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.List;

@Service
public class EmailComposer {

    private final SpringTemplateEngine templateEngine;

    public EmailComposer(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String buildProductEmail(String message, List<Product> products) {
        Context context = new Context();
        context.setVariable("message", message);
        context.setVariable("products", products);
        return templateEngine.process("email-template", context);
    }
}
