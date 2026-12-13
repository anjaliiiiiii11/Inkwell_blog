package com.inkwell.blog.repository;
import com.inkwell.blog.model.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LikeRepository extends JpaRepository<PostLike,Long>{
 long countByPostId(Long postId); boolean existsByPostIdAndUserId(Long postId,Long userId);
 void deleteByPostIdAndUserId(Long postId,Long userId);
}
