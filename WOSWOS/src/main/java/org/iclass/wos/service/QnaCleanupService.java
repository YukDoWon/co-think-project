package org.iclass.wos.service;

import org.iclass.wos.mapper.QnaCleanupMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QnaCleanupService {

	private final QnaCleanupMapper cleanupMapper;

	@Scheduled(cron = "0 57 9 * * *")
	public void deleteOldSoftDeletedData() {
	    int days = 0;  

	    log.info("[🔥테스트] 하드 딜리트 시작 - 기준: {}분 전", days);

	    int filesDeleted = cleanupMapper.deleteFilesOlderThan(days);
	    int commentsDeleted = cleanupMapper.deleteCommentsOlderThan(days);
	    int boardDeleted = cleanupMapper.deleteBoardsOlderThan(days);
	    int filesLogDeleted = cleanupMapper.deleteFilesLogOlderThan(days);
	    int commentsLogDeleted = cleanupMapper.deleteCommentsLogOlderThan(days);
	    int boardLogDeleted = cleanupMapper.deleteBoardLogOlderThan(days);

	    log.info("원본파일 삭제 완료 → 파일: {}건, 댓글: {}건, 게시글: {}건", 
	              filesDeleted, commentsDeleted, boardDeleted);
	    log.info("로그파일 삭제 완료 → 파일: {}건, 댓글: {}건, 게시글: {}", 
	    		filesLogDeleted, commentsLogDeleted, boardLogDeleted);
	}
}
