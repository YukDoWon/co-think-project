package org.iclass.wos.service;

import java.time.LocalDateTime;

import org.iclass.wos.dto.QnaRecommendDto;
import org.iclass.wos.mapper.QnaRecommendMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QnaRecommendService {
    private final QnaRecommendMapper recommendMapper;
    
    public boolean toggleRecommend(QnaRecommendDto dto) {
        if (dto.getUserId() == null || dto.getUserId().isEmpty()) {
            log.error("추천을 처리할 사용자 ID가 없습니다.");
            return false;
        }

        // 서버가 직접 시간 세팅
        dto.setRecommendTime(LocalDateTime.now());

        QnaRecommendDto existing = recommendMapper.findByCommentAndUser(dto.getCommentId(), dto.getUserId());
        if (existing != null) {
            int deletedRows = recommendMapper.delete(dto);
            log.info("기존 추천 기록 발견 -> 추천 취소 처리 완료: {}", deletedRows);
            return false;  // 🔥 추천 취소했으니까 false 리턴
        } else {
            try {
                int insertedRows = recommendMapper.insert(dto);
                log.info("추천 기록 추가 완료: {}", insertedRows);
                return true; // 🔥 추천 추가했으니까 true 리턴
            } catch (DuplicateKeyException e) {
                log.warn("중복 추천 시도 -> 추천 취소 처리로 전환");

                // 예상치 못한 중복이 터졌으면 추천 취소
                int deletedRows = recommendMapper.delete(dto);
                log.info("중복 오류 발생 -> 오류 확인 : {}", deletedRows);
                return false;
            }
        }
    }
}