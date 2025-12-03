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
public class QnaRecommendDto {
	private int commentId;
	private String userId;
	private LocalDateTime recommendTime;		
    private LocalDateTime deletedAt;  // 삭제 날짜 (필요시 null 가능)
}
