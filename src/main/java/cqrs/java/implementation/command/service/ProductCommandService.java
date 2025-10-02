package cqrs.java.implementation.command.service;
import java.math.BigDecimal;

import cqrs.java.implementation.command.domain.Product;
import cqrs.java.implementation.command.domain.ProductRepository;
import cqrs.java.implementation.command.domain.Review;
import cqrs.java.implementation.command.domain.ReviewRepository;
import cqrs.java.implementation.command.events.ProductCreatedEvent;
import cqrs.java.implementation.command.events.ProductReviewEvent;
import cqrs.java.implementation.command.events.ProductUpdatedEvent;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import lombok.AllArgsConstructor;

@Service
@Transactional
@AllArgsConstructor
public class ProductCommandService {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Long createProduct(String name, String description, BigDecimal price, Integer stock, String category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);

        Product saved = productRepository.save(product);

        eventPublisher.publishEvent(
                new ProductCreatedEvent(saved.getId(), saved.getName(), saved.getDescription(), saved.getPrice(), saved.getStock(), saved.getCategory()));
        return saved.getId();
    }

    public void updateProduct(Long productId, String name, String description, BigDecimal price, Integer stock, String category) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + productId));
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        productRepository.save(product);

        eventPublisher.publishEvent(
                new ProductUpdatedEvent(product.getId(), product.getName(), product.getDescription(), product.getPrice(), product.getStock(),
                        product.getCategory()));
    }

    public Long addReview(Long productId, Integer vote, String comment) {
        if (vote < 0 || vote > 5) {
            throw new IllegalArgumentException("Vote must be between 0 and 5");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + productId));

        Review review = new Review();
        review.setVote(vote);
        review.setComment(comment);
        review.setProduct(product);

        Review saved = reviewRepository.save(review);

        eventPublisher.publishEvent(new ProductReviewEvent(product.getId(), saved.getId(), saved.getVote(), saved.getComment()));

        return saved.getId();
    }
}
