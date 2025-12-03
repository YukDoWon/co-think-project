package org.iclass.wos.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@ToString
public class QnaFileDto {

	 // 파일 관련 필드 (QNA_FILE 테이블)
    private int file_id;             // 파일 ID (PK)
    private int board_id;            // 게시글 ID (FK)
    private String file_Name;          // 원본 파일명
    private String file_Path;          // 파일 경로
    private LocalDateTime upload_Date; // 파일 업로드 날짜
    private String uploadDir;
    
    private List<QnaFileDto> fileList;
    private List<QnaFileDto> existingFiles;
    private List<QnaBoardDto> list;	  // 페이지에 보여줄 게시글 목록 
}


