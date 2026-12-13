package com.inkwell.blog.repository;
import com.inkwell.blog.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BookmarkRepository extends JpaRepository<Bookmark,Long>{
 boolean existsByPostIdAndUserId(Long postId,Long userId); void deleteByPostIdAndUserId(Long postId,Long userId);
 List<Bookmark> findByUserId(Long userId);
}
