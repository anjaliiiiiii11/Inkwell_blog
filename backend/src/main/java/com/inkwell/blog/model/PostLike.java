package com.inkwell.blog.model;
import jakarta.persistence.*;
@Entity @Table(name="post_likes", uniqueConstraints=@UniqueConstraint(columnNames={"post_id","user_id"}))
public class PostLike {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="post_id") private BlogPost post;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private AppUser user;
 public PostLike(){} public PostLike(BlogPost p,AppUser u){post=p;user=u;}
 public Long getId(){return id;}
}
