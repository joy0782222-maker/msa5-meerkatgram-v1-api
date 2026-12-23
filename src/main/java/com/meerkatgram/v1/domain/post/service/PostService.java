package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import com.meerkatgram.v1.domain.post.mapper.LikeMapper;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostMapper postMapper;
    private final LikeMapper likeMapper;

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

        // return PostPaginationResponseDTO.from(pagination.subList(0, limit), page, hasNext);
        // List.subList(fromIdx, toIndex): 해당 리스트의 fromIdx부터 toIndex 앞까지 잘라서 반환하는 메소드
        // > 만약 없는 인덱스를 전달해주면, 예외가 발생한다.
        // 마지막 페이지는 subList() 하지 않고 db조회 결과 걍 사용
        return PostPaginationResponseDTO.from(
            hasNext ? pagination.subList(0, limit) : pagination,
            page,
            hasNext
        );
    }

    public PostDetailResponseDTO getDetail(Long id) {
        // Optional<T>: 값이 있을수도 없을 수도 있는 상태를 명시적으로 표현
        //     Optional<T>:.orElseThrow():
        //     - 결과가 null일 경우 실행할 처리를 작성하는 메소드
        //     - 결과가 null이 아닌경우 Optional을 벗기고 <T>의 결과를 반환
        // 게시글 조회
        PostWithAuthor post = postMapper.findWithAuthorById(id)
            .orElseThrow(() -> new BusinessException(CustomErrorCode.NOT_FOUND_RESOURCE_ERROR, "이미 삭제된 게시글"));
        // 게시글의 좋아요 개수 조회
        long likeCount = likeMapper.countByPostId(id);


        // todo: 고인한 유저가 해당 게시글의 좋아요 여부 획득처리 구현필요
        boolean liked = false;

        // todo: 코멘트 기능 추후에 추가예정

        return PostDetailResponseDTO.from(post, likeCount, liked);

    }
}
