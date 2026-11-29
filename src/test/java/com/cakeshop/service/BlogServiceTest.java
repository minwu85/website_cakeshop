package com.cakeshop.service;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Blog;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.BlogMapper;
import org.junit.Before;
import org.junit.Test;

public class BlogServiceTest {

    private BlogMapper mapper;
    private BlogService service;

    @Before
    public void setUp() {
        mapper = mock(BlogMapper.class);
        service = new BlogService(mapper);
    }

    private Blog post(String title, String content, String category, Integer status) {
        Blog b = new Blog();
        b.setTitle(title);
        b.setContent(content);
        b.setCategory(category);
        b.setStatus(status);
        return b;
    }

    private void assertRejected(Blog b) {
        try {
            service.save(b);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(mapper, never()).insert(any(Blog.class));
        }
    }

    @Test
    public void savesValidPost() {
        service.save(post("Hello", "Body", "KNOWLEDGE", 1));
        verify(mapper).insert(any(Blog.class));
    }

    @Test
    public void rejectsInvalidPosts() {
        assertRejected(post(" ", "Body", "KNOWLEDGE", 1));
        assertRejected(post("T", "", "KNOWLEDGE", 1));
        assertRejected(post("T", "Body", "NEWS", 1));
        assertRejected(post("T", "Body", "TEAM", 7));
        assertRejected(post("T", new String(new char[20001]).replace('\0', 'x'), "TEAM", 1));
    }

    @Test
    public void hiddenPostsAreNotPublic() {
        Blog hidden = post("T", "B", "TEAM", 0);
        when(mapper.selectById(3)).thenReturn(hidden);
        assertNull(service.findPublished(3));
        assertNull(service.findPublished(99));
    }
}
