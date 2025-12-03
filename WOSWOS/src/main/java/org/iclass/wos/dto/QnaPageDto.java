package org.iclass.wos.dto;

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

public class QnaPageDto {
	private int totalCount;		
	private int totalPages;
	private int startPage;
	private int endPage;
	
	private List<QnaBoardDto> list;
}
	

