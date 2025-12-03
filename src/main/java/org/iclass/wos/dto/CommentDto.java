package org.iclass.wos.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class CommentDto {
    private Long id;                // 댓글 ID
    private Long postParentId;      // 게시글 ID
    private Long commentParentId;   // 부모 댓글 ID (NULL이면 최상위 댓글)
    private String writer;          // 작성자 닉네임
    private String content;         // 댓글 내용
    private String ip;              // IP 주소
    private LocalDateTime createat; // 작성일시
    private LocalDateTime updateat; // 수정일시
    private char status;            // 상태 (Y: 활성, N: 비활성)
    private char deleteFlag;        // 삭제 여부 (Y: 삭제, N: 정상)
    private String deleteBy;        // 삭제한 사용자
    
    // 추가 필드
    private int likeCount;          // 좋아요 수
    private boolean isTopLiked;     // 상위 추천 댓글 표시 플래그
    private List<CommentDto> replies = new ArrayList<>(); // 대댓글 목록
}