package itheima.mapper;

import itheima.pojo.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    //新增
    @Insert("insert into category(category_name,category_alias,create_user,create_time,update_time) " +
            "values(#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime})")
    void add(Category category);

    //查询所有
    @Select("select * from category where create_user = #{userId}")
    List<Category> list(Integer userId);

    //根据id查询
    @Select("select * from category where id = #{id} and create_user = #{userId}")
    Category findById(@Param("id") Integer id, @Param("userId") Integer userId);

    //更新
    @Update("update category set category_name=#{category.categoryName},category_alias=#{category.categoryAlias},update_time=#{category.updateTime} where id=#{category.id} and create_user=#{userId}")
    int update(@Param("category") Category category, @Param("userId") Integer userId);

    //根据id删除
    @Delete("delete from category where id=#{id} and create_user=#{userId}")
    int deleteById(@Param("id") Integer id, @Param("userId") Integer userId);
}
