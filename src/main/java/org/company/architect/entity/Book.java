package org.company.architect.entity;



import jakarta.persistence.*;
import java.math.BigDecimal; // 新增导入

@Entity
@Table(name = "book")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(nullable = false, length = 30)
    private String author;

    @Column(length = 50)
    private String publisher;

    // 核心修改：Double → BigDecimal，保留precision/scale
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "img_url")
    private String imgUrl;

    // 无参构造
    public Book() {}

    // Getter & Setter（重点：price的get/set改为BigDecimal）
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public BigDecimal getPrice() { return price; } // 改为BigDecimal
    public void setPrice(BigDecimal price) { this.price = price; } // 改为BigDecimal

    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }


}