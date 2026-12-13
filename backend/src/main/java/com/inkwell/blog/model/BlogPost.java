package com.inkwell.blog.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class BlogPost {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=220) private String title;
 @Column(length=500) private String excerpt;
 @Lob @Column(columnDefinition="LONGTEXT") private String content;
 private String category; private String coverImage;
 @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="author_id") private AppUser author;
 private long viewCount=0; private LocalDateTime createdAt; private LocalDateTime updatedAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void update(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getExcerpt(){return excerpt;} public void setExcerpt(String v){excerpt=v;}
 public String getContent(){return content;} public void setContent(String v){content=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public String getCoverImage(){return coverImage;} public void setCoverImage(String v){coverImage=v;}
 public AppUser getAuthor(){return author;} public void setAuthor(AppUser v){author=v;}
 public long getViewCount(){return viewCount;} public void setViewCount(long v){viewCount=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
