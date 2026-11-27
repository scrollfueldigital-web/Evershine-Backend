package com.evershine.EvershineServer.blogApi.service;

import com.evershine.EvershineServer.blogApi.dto.*;
import com.evershine.EvershineServer.blogApi.entity.Blog;
import com.evershine.EvershineServer.blogApi.repository.BlogRepository;
import com.evershine.EvershineServer.projectExceptionHandler.BlogNotFoundException;
import com.evershine.EvershineServer.projectExceptionHandler.DuplicateFilterException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;

    @Cacheable("blog-by-slug")
    @Transactional(readOnly = true)
    public BlogResponseDto getBlogBySlug(String slug) {
        Blog blog = blogRepository
                .findBySlug(slug)
                .orElseThrow(() ->
                        new BlogNotFoundException("Blog not found with slug: " + slug
                        ));
        return toBlogResponseDto(blog);
    }

    @Transactional(readOnly = true)
    @Cacheable("blogs")
    public PageResponseDto<LightBlogResponseDto> getAllBlogs(int pageNo) {

        pageNo = Math.max(0, pageNo);

        Pageable pageable = PageRequest.of(
                pageNo,
                6,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<LightBlogResponseDto> blogs = blogRepository.findAllLightBlogs(pageable);

        return PageResponseDto.from(blogs);
    }
    @Transactional
    @CacheEvict(value = "blogs", allEntries = true)
    public BlogResponseDto createBlog(BlogRequestDto blogRequestDto) {

        if(blogRepository.existsBySlug(blogRequestDto.getSlug()))
            throw new DuplicateFilterException("Blog already exist with slug: "+blogRequestDto.getSlug());

        Blog blog = toBlogFromRequest(blogRequestDto);

        blog = blogRepository.save(blog);
        return toBlogResponseDto(blog);
    }


    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = "blogs", allEntries = true),
                    @CacheEvict(value = "blog-by-slug", allEntries = true)
            }
    )
    public BlogResponseDto updateBlog(Long id, BlogRequestDto blogRequestDto) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new BlogNotFoundException("Blog not found with id: " + id));

        if(
                blogRequestDto.getSlug()!=null &&
                        !blogRequestDto.getSlug().equalsIgnoreCase(blog.getSlug())
                && blogRepository.existsBySlug(blogRequestDto.getSlug())
        ){
            throw new DuplicateFilterException("Blog already exist with slug: "+blogRequestDto.getSlug());
        }

        blog.setKeywords(blogRequestDto.getKeywords());
        blog.setContent(blogRequestDto.getContent());
        blog.setTitle(blogRequestDto.getTitle());
        blog.setImageUrl(blogRequestDto.getImageUrl());
        if(blogRequestDto.getSlug()!=null)
            blog.setSlug(blogRequestDto.getSlug());

        blogRepository.save(blog);

        return toBlogResponseDto(blog);
    }

    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = "blogs", allEntries = true),
                    @CacheEvict(value = "blog-by-slug", allEntries = true)
            }
    )
    public String deleteBlog(Long id) {

        Blog blog = blogRepository.findById(id)
                .orElseThrow(() ->
                        new BlogNotFoundException("Blog not found with id: " + id)
                );

        blogRepository.delete(blog);
        return "Blog deletion successful with id: "+blog.getId();
    }

    protected Blog toBlogFromRequest(BlogRequestDto blogRequestDto) {
        Blog blog = new Blog();
        blog.setContent(blogRequestDto.getContent());
        blog.setKeywords(blogRequestDto.getKeywords());
        blog.setSlug(blogRequestDto.getSlug());
        blog.setTitle(blogRequestDto.getTitle());
        blog.setImageUrl(blogRequestDto.getImageUrl());
        return blog;
    }

    protected LightBlogResponseDto toLightBlogResponseDto(Blog blog) {
        LightBlogResponseDto responseDto = new LightBlogResponseDto();
        responseDto.setTitle(blog.getTitle());
        responseDto.setSlug(blog.getSlug());
        responseDto.setImageUrl(blog.getImageUrl());
        responseDto.setCreatedAt(blog.getCreatedAt());
        return responseDto;
    }

    protected BlogResponseDto toBlogResponseDto(Blog blog) {
        BlogResponseDto responseDto = new BlogResponseDto();
        responseDto.setId(blog.getId());
        responseDto.setTitle(blog.getTitle());
        responseDto.setSlug(blog.getSlug());
        responseDto.setImageUrl(blog.getImageUrl());
        responseDto.setContent(blog.getContent());
        responseDto.setKeywords(blog.getKeywords());
        responseDto.setCreatedAt(blog.getCreatedAt());
        return responseDto;
    }
}

