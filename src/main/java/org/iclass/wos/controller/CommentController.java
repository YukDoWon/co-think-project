package org.iclass.wos.controller;

import java.util.List;

import org.iclass.wos.dto.ApiResponse;
import org.iclass.wos.dto.CommentDto;
import org.iclass.wos.service.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    
    /**
     * 특정 게시글의 댓글 목록 조회
     * 
     * @param postId 게시글 ID
     * @return 정렬된 댓글 목록 (상위 3개 추천 댓글 + 나머지 댓글, 각각 대댓글 포함)
     */
    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<List<CommentDto>>> getComments(@PathVariable Long postId) {
        log.info("게시글 ID: {} 댓글 목록 조회 요청", postId);
        
        List<CommentDto> comments = commentService.getCommentsByPostId(postId);
        
        ApiResponse<List<CommentDto>> response = ApiResponse.success(comments);
        return ResponseEntity.ok(response);
    }
}