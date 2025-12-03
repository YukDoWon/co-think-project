package org.iclass.wos.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class QnaBoardDto {
	 
	 private int idx;                 // 게시글 고유 ID
	 private String title;             // 게시글 제목
	 private String writer;			   // 작성자 
	 private String substance;		   // 게시글 내용
	 private String content;           // 에디터
     private LocalDateTime createdAt;  // 작성 날짜 및 시간
     private LocalDateTime updatedAt;  // 수정된 날짜 및 시간
     private String lang;		  	   // 언어 
     private int views;                // 조회수
     private int likes;                // 좋아요 수
     private List<QnaFileDto> files;	// QnaFileDto의 파일리스트를 files로 정의 
     private List<QnaFileDto> existingFiles;
     private String is_deleted;    // 삭제 여부 (Y/N)
     private String deletedBy;    // 삭제자
     private LocalDateTime deletedAt; // 삭제일시
     
     // <테이블(QNA_COMMENTS)에서 집계해서 계산한 값을 XML에서 조회하여 DTO에 매핑하는 전용 필드 값>
     //  ㄴ QNA_BOARD 테이블에 따로 컬럼 만들 필요 없음.
     private int commentCount;        // 전체 댓글 수
     private int recommendCommentCount; // 추천 댓글 수
}



