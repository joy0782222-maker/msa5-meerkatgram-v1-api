package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostMapper postMapper;

    public PostPaginationResponseDTO getPagination(PostIndexRequestDTO postIndexRequestDTO) {
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();

        // page가 `0`일 경우 1 페이지 반환
        // int offset = postIndexRequestDTO.page() * postIndexRequestDTO.limit();
        int offset = page * limit;

        // 다음 페이지 여부 확인용 limit + 1
        // 결과가 limit보다 크면 다음 페이지 이씀
        List<Post> pagination = postMapper.pagination(offset, limit + 1);
        boolean hasNext = pagination.size() > limit;

        PostPaginationResponseDTO postPaginationResponseDTO =
            new PostPaginationResponseDTO(pagination, page, hasNext);

        return postPaginationResponseDTO;
    }
}

