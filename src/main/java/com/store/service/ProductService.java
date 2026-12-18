package com.store.service;

import com.store.exception.CategoryNotFoundException;
import com.store.exception.DuplicateNameException;
import com.store.exception.InsufficientStockException;
import com.store.exception.PriceChangeTooLargeException;
import com.store.exception.ProductNotFoundException;
import com.store.exception.SupplierNotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.CreateProductRequest;
import com.store.web.dto.ProductDto;
import com.store.web.dto.QuantityRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository repository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<ProductDto> findAll() {
        return toDtos(repository.findAll());
    }

    public ProductDto findById(Long id) {
        return toDto(getProduct(id));
    }

    public List<ProductDto> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }
        return toDtos(repository.findByCategoryId(categoryId));
    }

    public List<ProductDto> findBySupplierId(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new SupplierNotFoundException(supplierId);
        }
        return toDtos(repository.findBySupplierId(supplierId));
    }

    public ProductDto create(CreateProductRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("product", request.name());
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(request.name(), request.price(), request.stock(), category, supplier);
        return toDto(repository.save(product));
    }

    public ProductDto update(Long id, CreateProductRequest request) {
        Product product = getProduct(id);
        if (!product.getName().equalsIgnoreCase(request.name()) && repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("product", request.name());
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());

        long difference = Math.abs((long) request.price() - product.getPrice());
        if (difference * 2 > product.getPrice()) {
            throw new PriceChangeTooLargeException(product.getPrice(), request.price());
        }

        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toDto(repository.save(product));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public ProductDto sell(Long id, QuantityRequest request) {
        Product product = getProduct(id);
        if (request.quantity() > product.getStock()) {
            throw new InsufficientStockException(product.getName(), product.getStock(), request.quantity());
        }
        product.setStock(product.getStock() - request.quantity());
        return toDto(repository.save(product));
    }

    public ProductDto restock(Long id, QuantityRequest request) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + request.quantity());
        return toDto(repository.save(product));
    }

    private Product getProduct(Long id) {
        Optional<Product> product = repository.findById(id);
        if (product.isEmpty()) {
            throw new ProductNotFoundException(id);
        }
        return product.get();
    }

    private Category getCategory(Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isEmpty()) {
            throw new CategoryNotFoundException(id);
        }
        return category.get();
    }

    private Supplier getSupplier(Long id) {
        Optional<Supplier> supplier = supplierRepository.findById(id);
        if (supplier.isEmpty()) {
            throw new SupplierNotFoundException(id);
        }
        return supplier.get();
    }

    private List<ProductDto> toDtos(List<Product> products) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(toDto(product));
        }
        return result;
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getPrice(), product.getStock(),
                product.getCategory().getName(), product.getSupplier().getName());
    }
}
