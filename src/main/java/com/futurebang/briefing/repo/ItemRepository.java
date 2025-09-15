package com.futurebang.briefing.repo;

import com.futurebang.briefing.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 新闻条目数据访问接口
 * 
 * 继承JpaRepository提供基础的CRUD操作
 * 定义自定义查询方法用于去重和检索
 * 
 * @author futurebang
 */
public interface ItemRepository extends JpaRepository<Item, Long> {
    
    /**
     * 根据URL查找文章条目
     * 用于检查文章是否已存在，避免重复存储
     * 
     * @param url 文章URL
     * @return 如果找到则返回Item，否则返回Optional.empty()
     */
    Optional<Item> findByUrl(String url);

    /**
     * 查询指定时间之后添加的文章标题
     * 用于去重算法，获取最近的文章标题列表进行相似度比较
     * 
     * @param since 起始时间点
     * @return 文章标题列表
     */
    @Query("select i.title from Item i where i.addedAt > :since")
    List<String> recentTitles(@Param("since") Instant since);
}