package org.iclass.wos.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class QnaCommentsDto {
    private int id;                   // 시퀀스로 채워짐
    private String writer;            // 댓글 작성자
    private String content;           // 댓글 내용
    private int postId;               // 해당 게시글 ID
    private Integer parentId;         // 상위 댓글 ID (답글일 경우, 없으면 null)
    private String isAnonymous;       // 익명 여부 (예: "Y" 또는 "N")
    private int recommendCount;       // 추천 수
    private LocalDateTime createAt;   // 작성 시간
    private LocalDateTime modifiedAt; // 수정 날짜 (필요시 null 가능)
    private LocalDateTime deletedAt;  // 삭제 날짜 (필요시 null 가능)
    private String isModified;        // 수정 여부 ("Y" 또는 "N")
    private String is_deleted;         // 삭제 여부 ("Y" 또는 "N")
    private String deletedBy;		  // 삭제 ID 
}