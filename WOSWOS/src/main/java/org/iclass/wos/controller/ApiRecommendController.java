package org.iclass.wos.controller;
import org.iclass.wos.dto.QnaRecommendDto;
import org.iclass.wos.service.QnaRecommendService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiRecommendController {
    
    private final QnaRecommendService recommendService;
    
    @PostMapping("/{commentId}/recommend")
    public ResponseEntity<String> recommendComment(@PathVariable int commentId, @RequestBody QnaRecommendDto dto) {
        try {
            boolean recommended = recommendService.toggleRecommend(dto);

            if (recommended) {
                return ResponseEntity.ok("추천 완료");    // ✅
            } else {
                return ResponseEntity.ok("추천 취소");    // ✅
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버 에러");
        }
    }
}