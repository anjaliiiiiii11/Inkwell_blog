package com.inkwell.blog.controller;
import com.inkwell.blog.repository.*;import com.inkwell.blog.model.*;
import org.springframework.data.domain.Page;import org.springframework.data.domain.PageRequest;import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/admin")
public class AdminController{
 private final BlogPostRepository posts;private final UserRepository users;private final LikeRepository likes;
 public AdminController(BlogPostRepository p,UserRepository u,LikeRepository l){posts=p;users=u;likes=l;}
 @GetMapping("/overview") public Map<String,Object> overview(){return Map.of("posts",posts.count(),"users",users.count(),"likes",likes.count(),"views",posts.findAll().stream().mapToLong(BlogPost::getViewCount).sum());}
 @GetMapping("/posts") public Page<BlogPost> posts(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return posts.findAll(PageRequest.of(Math.max(0,page),Math.min(size,100)));}
 @GetMapping("/users") public Page<AppUser> users(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return users.findAll(PageRequest.of(Math.max(0,page),Math.min(size,100)));}
}
