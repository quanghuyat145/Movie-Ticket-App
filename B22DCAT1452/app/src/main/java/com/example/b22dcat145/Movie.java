package com.example.b22dcat145;

public class Movie {
    private String id;
    private String title;
    private String imageName; // Tên file trong drawable (vd: "loli", "mouse")
    private String description;
    private String imageUrl; // Thêm trường này để tránh lỗi mapping nếu data cũ có

    public Movie() {}

    public Movie(String id, String title, String imageName, String description) {
        this.id = id;
        this.title = title;
        this.imageName = imageName;
        this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
