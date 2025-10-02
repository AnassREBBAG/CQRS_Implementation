package cqrs.java.implementation.query.service;


import cqrs.java.implementation.command.events.ProductCreatedEvent;
import cqrs.java.implementation.command.events.ProductReviewEvent;
import cqrs.java.implementation.command.events.ProductUpdatedEvent;
import cqrs.java.implementation.query.domain.ProductView;
import cqrs.java.implementation.query.domain.ProductViewRepository;
import lombok.AllArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProductEventHandler {

    private final ProductViewRepository viewRepository;


    @ApplicationModuleListener
    public void on(ProductCreatedEvent event) {
        ProductView view = new ProductView();
        view.setId(event.id());
        view.setName(event.name());
        view.setDescription(event.description());
        view.setPrice(event.price());
        view.setStock(event.stock());
        view.setCategory(event.category());
        viewRepository.save(view);
    }

    @ApplicationModuleListener
    public void on(ProductUpdatedEvent event) {
        viewRepository.findById(event.id()).ifPresent(view -> {
            view.setName(event.name());
            view.setDescription(event.description());
            view.setPrice(event.price());
            view.setStock(event.stock());
            view.setCategory(event.category());
            viewRepository.save(view);
        });
    }


    @ApplicationModuleListener
    public void on(ProductReviewEvent event) {
        viewRepository.findById(event.productId()).ifPresent(view -> {

            double currentTotal = view.getAverageRating() * view.getReviewCount();
            int newCount = view.getReviewCount() + 1;
            double newAverage = (currentTotal + event.vote()) / newCount;

            view.setReviewCount(newCount);
            view.setAverageRating(newAverage);

            viewRepository.save(view);
        });
    }

}
