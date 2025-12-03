package org.iclass.wos.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iclass.wos.dto.QnaRecommendDto;

@Mapper
public interface QnaRecommendMapper {
	
	// 추천 추가(insert)
	int insert(QnaRecommendDto dto);
	
	// 추천 취소
	int delete(QnaRecommendDto dto);
	
	// 특정 게시글(postId)에 대한 댓글 목록을 DTO 리스트로 반환
	 List<QnaRecommendDto> selectByPostId(int postId);

	 QnaRecommendDto findByCommentAndUser(@Param("commentId") int commentId, @Param("userId") String userId);
}
