package com.evershine.EvershineServer.blogApi.repository;

import com.evershine.EvershineServer.blogApi.dto.LightBlogResponseDto;
import com.evershine.EvershineServer.blogApi.dto.SearchResponse;
import com.evershine.EvershineServer.blogApi.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {

    @Query("select b.id as id, b.title as title, b.slug as slug, b.imageUrl as imageUrl " +
            "from Blog b where LOWER(b.title) like LOWER(concat('%', :keyword, '%')) " +
            "order by b.title asc")
    List<SearchResponse> searchResponse(String keyword, Pageable page);

    @Query("""
                SELECT new com.evershine.EvershineServer.blogApi.dto.LightBlogResponseDto(
                    b.title,
                    b.slug,
                    b.imageUrl,
                    b.createdAt
                )
                FROM Blog b
                ORDER BY b.createdAt DESC
            """)
    Page<LightBlogResponseDto> findAllLightBlogs(Pageable pageable);

    Optional<Blog> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
