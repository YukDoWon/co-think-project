package org.iclass.wos.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iclass.wos.dto.CommentDto;

@Mapper
public interface CommentMapper {
    
    // 특정 게시글의 최상위 댓글 조회 (좋아요 수 포함)
    List<CommentDto> findTopLevelCommentsByPostId(@Param("postId") Long postId);
    
    // 특정 게시글의 최상위 추천수 상위 N개 댓글 조회
    List<CommentDto> findTopLikedCommentsByPostId(@Param("postId") Long postId, @Param("limit") int limit);
    
    // 특정 게시글의 최상위 댓글 조회 (특정 ID 목록 제외)
    List<CommentDto> findTopLevelCommentsByPostIdExcludeIds(
            @Param("postId") Long postId, 
            @Param("excludeIds") List<Long> excludeIds);
    
    // 특정 댓글의 대댓글 조회
    List<CommentDto> findRepliesByParentId(@Param("parentId") Long parentId);
    
    // 특정 댓글의 좋아요 수 조회
    int countLikesByCommentId(@Param("commentId") Long commentId);
}