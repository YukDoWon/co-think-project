package org.iclass.wos.service;

import java.util.List;
import org.iclass.wos.dto.CommentDto;

public interface CommentService {
    
    /**
     * 특정 게시글의 댓글 목록 조회
     * - 추천수 상위 3개 댓글을 먼저 표시
     * - 나머지 댓글은 최신순으로 정렬
     * - 각 댓글에 대한 대댓글 포함
     * 
     * @param postId 게시글 ID
     * @return 정렬된 댓글 목록 (대댓글 포함)
     */
    List<CommentDto> getCommentsByPostId(Long postId);
}