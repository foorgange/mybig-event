package itheima.service;

import itheima.pojo.Article;
import itheima.pojo.PageBean;

public interface ArticleService {
    boolean add(Article article);

    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);
}
