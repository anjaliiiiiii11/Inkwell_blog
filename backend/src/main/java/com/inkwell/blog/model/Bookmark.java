
package com.inkwell.blog.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "bookmarks",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"post_id", "user_id"}
    )
)
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "post_id")
    private BlogPost post;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    public Bookmark() {}

    public Bookmark(BlogPost p, AppUser u) {
        post = p;
        user = u;
    }

    public Long getId() {
        return id;
    }

    public BlogPost getPost() {
        return post;
    }

    public void setPost(BlogPost post) {
        this.post = post;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }
}
