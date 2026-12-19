package edu.itc.shop.testing;

import java.util.concurrent.atomic.AtomicLong;

import edu.itc.shop.domain.Product;

public class ProductBuilder {

    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    private String sku = "TEST-" + SEQUENCE.incrementAndGet();
    private String name = "Test Product";
    private int priceCents = 1000;
    private int stock = 0;

    private ProductBuilder() {
    }

    public static ProductBuilder aProduct() {
        return new ProductBuilder();
    }

    public ProductBuilder withSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder withPriceCents(int priceCents) {
        this.priceCents = priceCents;
        return this;
    }

    public ProductBuilder withStock(int stock) {
        this.stock = stock;
        return this;
    }

    public Product build() {
        return new Product(sku, name, priceCents, stock);
    }
}