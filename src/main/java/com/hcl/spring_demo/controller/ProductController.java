package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.exception.InvalidProductException;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.Rating;
import com.hcl.spring_demo.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;




@Tag(
        name= "Hcl e-commerce",
        description = "API FOR MANAGING ........"
)
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/products")
public class ProductController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "title", "price", "category", "rating.rate", "rating.count"
    );

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create product
    @PostMapping
    public ResponseEntity<Product> save(@Valid @RequestBody Product product) {
        if (product.getId() != null) {
            if (productRepository.existsById(product.getId())) {
                throw new InvalidProductException("Product already exists with id " + product.getId());
            }
            product.setId(null);
        }
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    // Read all products
    @Operation(
            summary = "to get the all products",
            description = "fetches all products .. avail........."
    )
    @ApiResponse(
            responseCode = "200",
            description = "products retrieved done...."
    )
    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    // Read all products with pagination and sorting
    @GetMapping("/page")
    public Page<Product> findAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return productRepository.findAll(pageable);
    }

    // Read product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
    }

    // Update product (full update)
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Integer id, @Valid @RequestBody Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        existingProduct.setTitle(product.getTitle());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setImage(product.getImage());
        existingProduct.setRating(product.getRating());
        return productRepository.save(existingProduct);
    }

    // Delete product by ID
    @DeleteMapping("/{id}")
    public String deleteProductById(@PathVariable Integer id) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        productRepository.delete(existingProduct);
        return "Product deleted successfully";
    }

    // Partially update product
    @PatchMapping("/{id}")
    public Product patchProduct(@PathVariable Integer id, @RequestBody Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        if (product.getTitle() != null) {
            if (product.getTitle().isBlank()) {
                throw new InvalidProductException("Product title cannot be empty");
            }
            existingProduct.setTitle(product.getTitle());
        }

        if (product.getPrice() != null) {
            if (product.getPrice() < 0) {
                throw new InvalidProductException("Price cannot be negative");
            }
            existingProduct.setPrice(product.getPrice());
        }

        if (product.getDescription() != null) {
            if (product.getDescription().isBlank()) {
                throw new InvalidProductException("Product description cannot be empty");
            }
            existingProduct.setDescription(product.getDescription());
        }

        if (product.getCategory() != null) {
            if (product.getCategory().isBlank()) {
                throw new InvalidProductException("Product category cannot be empty");
            }
            existingProduct.setCategory(product.getCategory());
        }

        if (product.getImage() != null) {
            if (product.getImage().isBlank()) {
                throw new InvalidProductException("Product image URL cannot be empty");
            }
            existingProduct.setImage(product.getImage());
        }

        if (product.getRating() != null) {
            Rating incoming = product.getRating();
            Rating existingRating = existingProduct.getRating() != null ? existingProduct.getRating() : new Rating();

            if (incoming.getRate() != null) {
                if (incoming.getRate() < 0.0 || incoming.getRate() > 5.0) {
                    throw new InvalidProductException("Rating rate must be between 0.0 and 5.0");
                }
                existingRating.setRate(incoming.getRate());
            }

            if (incoming.getCount() != null) {
                if (incoming.getCount() < 0) {
                    throw new InvalidProductException("Rating count cannot be negative");
                }
                existingRating.setCount(incoming.getCount());
            }

            existingProduct.setRating(existingRating);
        }

        return productRepository.save(existingProduct);
    }

    // List all distinct categories
    @GetMapping("/categories")
    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    // Search by exact title
    @GetMapping("/search")
    public List<Product> searchProductByTitle(@RequestParam String title) {
        return productRepository.findByTitle(title);
    }

    // Search by title contains (case-insensitive)
    @GetMapping("/search/contains")
    public List<Product> findAllByTitleContainingIgnoreCase(@RequestParam String title) {
        return productRepository.findByTitleContainingIgnoreCase(title);
    }

    // Paginated search by title contains
    @GetMapping("/search/contains/page")
    public Page<Product> findAllByTitleContainingIgnoreCasePaginated(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return productRepository.findByTitleContainingIgnoreCase(title, pageable);
    }

    // Search by category
    @GetMapping("/search/category")
    public List<Product> searchProductByCategory(@RequestParam String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    // Paginated search by category
    @GetMapping("/search/category/page")
    public Page<Product> searchProductByCategoryPaginated(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return productRepository.findByCategoryIgnoreCase(category, pageable);
    }

    // Search by exact price
    @GetMapping("/search/price")
    public List<Product> searchProductByPrice(@RequestParam Double price) {
        if (price < 0) {
            throw new InvalidProductException("Price cannot be negative");
        }
        return productRepository.findByPrice(price);
    }

    // Search by price range
    @GetMapping("/search/price-range")
    public List<Product> searchProductByPriceRange(
            @RequestParam Double min,
            @RequestParam Double max) {
        if (min < 0 || max < 0) {
            throw new InvalidProductException("Price bounds cannot be negative");
        }
        if (min > max) {
            throw new InvalidProductException("Minimum price cannot be greater than maximum price");
        }
        return productRepository.findByPriceBetween(min, max);
    }

    // Search by title and price
    @GetMapping("/search/title-and-price")
    public List<Product> searchProductByTitleAndPrice(
            @RequestParam String title,
            @RequestParam Double price) {
        if (price < 0) {
            throw new InvalidProductException("Price cannot be negative");
        }
        return productRepository.findByTitleAndPrice(title, price);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        if (page < 0) {
            throw new InvalidProductException("Page index must not be less than zero");
        }
        if (size < 1 || size > 100) {
            throw new InvalidProductException("Page size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidProductException("Invalid sortBy field '" + sortBy + "'. Allowed fields: " + ALLOWED_SORT_FIELDS);
        }

        Sort.Direction direction;
        if ("asc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.DESC;
        } else {
            throw new InvalidProductException("Invalid sortDir '" + sortDir + "'. Allowed values: asc, desc");
        }

        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
