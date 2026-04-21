package com.example.miniflipkart.dto;

public class ProductResponseDTO {

    private Long id;
    private String name;
    private Double price;
    private String imageUrl;
    private String category;

    public ProductResponseDTO(Long id, String name,
                              Double price, String imageUrl,
                              String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }
}
