package org.iclass.wos.controller;

import java.util.List;

import org.iclass.wos.dto.QnaCommentsDto;
import org.iclass.wos.service.QnaCommentsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@Slf4j
@RestController
@RequestMapping("/api")
public class ApiQnaCommentsController {
	
	private final QnaCommentsService service;
	
	
	// POST: 댓글 저장 및 저장된 댓글 반환
	@PostMapping("/comments")
    public ResponseEntity<QnaCommentsDto> addComment(@RequestBody QnaCommentsDto dto) {
		QnaCommentsDto savedComment = service.saveComments(dto);
        return new ResponseEntity<>(savedComment, HttpStatus.CREATED);
    }
	// GET: 특정 게시글의 댓글 목록 조회 (쿼리 파라미터로 postId 전달)
    @GetMapping("/comments")
    public ResponseEntity<List<QnaCommentsDto>> getComments(@RequestParam int postId) {
        List<QnaCommentsDto> comments = service.getCommentsByPostId(postId);
        return ResponseEntity.ok(comments);
    }
}
