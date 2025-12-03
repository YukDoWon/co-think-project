package org.iclass.wos.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.iclass.wos.dto.QnaCommentsDto;
import org.iclass.wos.mapper.QnaCommentsMapper;
import org.iclass.wos.mapper.QnaMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class QnaCommentsService{

	private final QnaCommentsMapper mapper;
	
    public QnaCommentsDto saveComments(QnaCommentsDto comments) {
        // MyBatis 매퍼를 통해 DB에 댓글을 삽입합니다.
        // 매퍼 XML에서 <selectKey>를 이용해 시퀀스 값이 DTO의 id 필드에 세팅된다고 가정합니다.
    	mapper.insert(comments);
        // 저장된 댓글 DTO를 반환 (필요에 따라 DB에서 새로 조회할 수도 있음)
        return comments;
    }
    
    public List<QnaCommentsDto> getCommentsByPostId(int postId) {
        // 매퍼를 통해 해당 게시글의 댓글 목록을 조회합니다.
        return mapper.selectByPostId(postId);
    }
	
    @Transactional
    public void softDeleteComment(int postId, String deletedBy) {
        log.info("🔥 [softDeleteComment] postId: {}, deletedBy: {}", postId, deletedBy);

        Map<String, Object> param = new HashMap<>();
        param.put("postId", postId);
        param.put("deletedBy", deletedBy);

        int result = mapper.softDeleteByPostId(param);  // 💥 수정: 리턴값 받기!!
        log.info("🔥 [softDeleteComment] 업데이트된 댓글 수: {}", result);
    }
}
