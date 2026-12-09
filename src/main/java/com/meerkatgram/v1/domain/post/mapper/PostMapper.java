package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {
    // 삭제 되지않은 게시글 목록 조회
    List<Post> pagination(@Param("offset") int offset, @Param("limit") int limit);
}
