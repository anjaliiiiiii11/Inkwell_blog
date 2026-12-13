package com.inkwell.blog.repository;
import com.inkwell.blog.model.BlogPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface BlogPostRepository extends JpaRepository<BlogPost,Long>{
 Page<BlogPost> findByTitleContainingIgnoreCaseOrExcerptContainingIgnoreCase(String title,String excerpt,Pageable pageable);
 Page<BlogPost> findByCategoryIgnoreCase(String category,Pageable pageable);
 Page<BlogPost> findByCategoryIgnoreCaseAndTitleContainingIgnoreCaseOrCategoryIgnoreCaseAndExcerptContainingIgnoreCase(String c1,String t,String c2,String e,Pageable p);
}
