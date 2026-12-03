package itheima.service.impl;

import itheima.mapper.CategoryMapper;
import itheima.mapper.UserMapper;
import itheima.pojo.Category;
import itheima.pojo.User;
import itheima.utils.ThreadLocalUtil;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SecurityFixTest {

    @Test
    void userUpdateUsesCurrentUserId() {
        UserMapper userMapper = mock(UserMapper.class);
        UserServiceImpl service = new UserServiceImpl();
        ReflectionTestUtils.setField(service, "userMapper", userMapper);
        ThreadLocalUtil.set(Map.of("id", 1));
        try {
            User user = new User();
            user.setId(99);

            service.update(user);

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userMapper).update(captor.capture());
            assertEquals(1, captor.getValue().getId());
        } finally {
            ThreadLocalUtil.remove();
        }
    }

    @Test
    void categoryWritesUseCurrentUserIdAndRejectMissingRows() {
        CategoryMapper categoryMapper = mock(CategoryMapper.class);
        CategoryServiceImpl service = new CategoryServiceImpl();
        ReflectionTestUtils.setField(service, "categoryMapper", categoryMapper);
        ThreadLocalUtil.set(Map.of("id", 1));
        try {
            Category category = new Category();
            category.setId(99);
            when(categoryMapper.update(any(Category.class), eq(1))).thenReturn(0);
            when(categoryMapper.deleteById(99, 1)).thenReturn(0);

            assertFalse(service.update(category));
            assertFalse(service.deleteById(99));

            verify(categoryMapper).update(eq(category), eq(1));
            verify(categoryMapper).deleteById(99, 1);
        } finally {
            ThreadLocalUtil.remove();
        }
    }
}
