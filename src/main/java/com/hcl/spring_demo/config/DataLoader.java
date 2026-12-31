package com.hcl.spring_demo.config;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public DataLoader(ProductRepository productRepository, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() > 0) {
            log.info("Products table already contains {} records. Skipping FakeStore seed.", productRepository.count());
            return;
        }

        ClassPathResource resource = new ClassPathResource("fakestore-products.json");
        try (InputStream inputStream = resource.getInputStream()) {
            List<Product> products = objectMapper.readValue(inputStream, new TypeReference<List<Product>>() {});
            products.sort(Comparator.comparing(Product::getId));
            for (Product product : products) {
                product.setId(null); // Allow MySQL IDENTITY to assign IDs 1..20 in exact order
            }
            List<Product> saved = productRepository.saveAll(products);
            log.info("Seeded {} exact FakeStore products into MySQL database.", saved.size());
        }
    }
}
