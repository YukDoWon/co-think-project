package org.iclass.wos.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.iclass.wos.dto.QnaCommentsDto;

@Mapper
public interface  QnaCommentsMapper {
	
	// 댓글 저장: QnaCommentsDto를 받아서 DB에 삽입하는 메서드
	int insert(QnaCommentsDto dto);
	
	// 댓글 삭제
	int delete(int idx);
	
	// 특정 게시글(postId)에 대한 댓글 목록을 DTO 리스트로 반환
	 List<QnaCommentsDto> selectByPostId(int postId);

	 int softDeleteByPostId(Map<String, Object> param);
}
