package com.inkwell.blog.controller;
import com.inkwell.blog.model.*;import com.inkwell.blog.repository.*;import com.inkwell.blog.service.CurrentUser;
import org.springframework.data.domain.*;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api")
public class BlogController{
 private final BlogPostRepository posts;private final LikeRepository likes;private final BookmarkRepository bookmarks;private final UserRepository users;private final CurrentUser current;
 public BlogController(BlogPostRepository p,LikeRepository l,BookmarkRepository b,UserRepository u,CurrentUser c){posts=p;likes=l;bookmarks=b;users=u;current=c;}
 @GetMapping("/posts") public Page<BlogPost> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="9") int size,
  @RequestParam(defaultValue="createdAt") String sort,@RequestParam(defaultValue="desc") String direction,
  @RequestParam(required=false) String search,@RequestParam(required=false) String category){
  Set<String> allowed=Set.of("createdAt","updatedAt","title","viewCount");
  String field=allowed.contains(sort)?sort:"createdAt";Sort s=direction.equalsIgnoreCase("asc")?Sort.by(field).ascending():Sort.by(field).descending();
  Pageable pageable=PageRequest.of(Math.max(0,page),Math.min(Math.max(1,size),50),s);
  boolean hasSearch=search!=null&&!search.isBlank(),hasCat=category!=null&&!category.isBlank()&&!category.equalsIgnoreCase("All");
  if(hasSearch&&hasCat)return posts.findByCategoryIgnoreCaseAndTitleContainingIgnoreCaseOrCategoryIgnoreCaseAndExcerptContainingIgnoreCase(category,search,category,search,pageable);
  if(hasCat)return posts.findByCategoryIgnoreCase(category,pageable);
  if(hasSearch)return posts.findByTitleContainingIgnoreCaseOrExcerptContainingIgnoreCase(search,search,pageable);
  return posts.findAll(pageable);
 }
 @GetMapping("/posts/{id}") public BlogPost get(@PathVariable Long id){BlogPost p=post(id);p.setViewCount(p.getViewCount()+1);return posts.save(p);}
 @PostMapping("/posts") @ResponseStatus(HttpStatus.CREATED) public BlogPost create(@RequestBody BlogPost input){BlogPost p=new BlogPost();copy(input,p);p.setAuthor(current.get());return posts.save(p);}
 @PutMapping("/posts/{id}") public BlogPost update(@PathVariable Long id,@RequestBody BlogPost input){BlogPost p=post(id);authorize(p);copy(input,p);return posts.save(p);}
 @DeleteMapping("/posts/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){BlogPost p=post(id);authorize(p);posts.delete(p);}
 @PostMapping("/posts/{id}/like") public Map<String,Object> like(@PathVariable Long id){BlogPost p=post(id);AppUser u=current.get();boolean liked=likes.existsByPostIdAndUserId(id,u.getId());if(liked)likes.deleteByPostIdAndUserId(id,u.getId());else likes.save(new PostLike(p,u));return Map.of("liked",!liked,"likeCount",likes.countByPostId(id));}
 @PostMapping("/posts/{id}/bookmark") public Map<String,Object> bookmark(@PathVariable Long id){post(id);AppUser u=current.get();boolean saved=bookmarks.existsByPostIdAndUserId(id,u.getId());if(saved)bookmarks.deleteByPostIdAndUserId(id,u.getId());else bookmarks.save(new Bookmark(post(id),u));return Map.of("bookmarked",!saved);}
 @GetMapping("/posts/{id}/engagement") public Map<String,Object> engagement(@PathVariable Long id){BlogPost p=post(id);boolean authenticated=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication()!=null&&!org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName().equals("anonymousUser");boolean liked=false,saved=false;if(authenticated){AppUser u=current.get();liked=likes.existsByPostIdAndUserId(id,u.getId());saved=bookmarks.existsByPostIdAndUserId(id,u.getId());}return Map.of("likes",likes.countByPostId(id),"views",p.getViewCount(),"liked",liked,"bookmarked",saved);}
 @GetMapping("/categories") public List<String> categories(){return posts.findAll().stream().map(BlogPost::getCategory).filter(Objects::nonNull).distinct().sorted().toList();}
 @GetMapping("/me/bookmarks") public List<BlogPost> myBookmarks(){return bookmarks.findByUserId(current.get().getId()).stream().map(Bookmark::getPost).toList();}
 private BlogPost post(Long id){return posts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found"));}
 private void authorize(BlogPost p){AppUser u=current.get();if(!u.getRole().equals(Role.ADMIN)&&(p.getAuthor()==null||!p.getAuthor().getId().equals(u.getId())))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your post");}
 private void copy(BlogPost a,BlogPost b){b.setTitle(a.getTitle());b.setExcerpt(a.getExcerpt());b.setContent(a.getContent());b.setCategory(a.getCategory());b.setCoverImage(a.getCoverImage());}
}
