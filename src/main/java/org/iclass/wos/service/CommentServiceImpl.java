package org.iclass.wos.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.iclass.wos.dto.CommentDto;
import org.iclass.wos.exception.BusinessException;
import org.iclass.wos.exception.ErrorCode;
import org.iclass.wos.mapper.CommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    
    private final CommentMapper commentMapper;
    
    // 상위 추천 댓글 개수
    private static final int TOP_COMMENTS_COUNT = 3;
    
    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> getCommentsByPostId(Long postId) {
        if (postId == null) {
            throw new BusinessException("게시글 ID는 필수입니다.", ErrorCode.INVALID_REQUEST);
        }
        
        log.debug("게시글 ID: {} 댓글 조회 시작", postId);
        
        // 1. 추천수 상위 N개 댓글 조회
        List<CommentDto> topLikedComments = commentMapper.findTopLikedCommentsByPostId(postId, TOP_COMMENTS_COUNT);
        
        // 2. 상위 댓글 ID 목록 추출
        List<Long> topCommentIds = topLikedComments.stream()
                .map(CommentDto::getId)
                .collect(Collectors.toList());
        
        // 3. 나머지 댓글 조회 (작성일시 기준 최신순)
        List<CommentDto> otherComments = commentMapper.findTopLevelCommentsByPostIdExcludeIds(postId, topCommentIds);
        
        // 4. 상위 추천 댓글에 표시 플래그 설정 (UI 렌더링 용도)
        topLikedComments.forEach(comment -> comment.setTopLiked(true));
        
        // 5. 최종 결과 합치기: 상위 추천 댓글 + 나머지 댓글
        List<CommentDto> result = new ArrayList<>(topLikedComments);
        result.addAll(otherComments);
        
        // 6. 각 댓글의 대댓글 조회하여 설정
        for (CommentDto comment : result) {
            List<CommentDto> replies = commentMapper.findRepliesByParentId(comment.getId());
            comment.setReplies(replies);
        }
        
        log.debug("게시글 ID: {} 댓글 조회 완료. 최상위 댓글 {}개, 전체 대댓글 포함 목록 구성", 
                 postId, result.size());
        
        return result;
    }
}