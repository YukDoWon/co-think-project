package org.iclass.wos.service;

import java.util.HashMap;
import java.util.Map;

import org.iclass.wos.dto.QnaPageDto;
import org.iclass.wos.mapper.QnaPageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class QnaPageService {
	private final QnaPageMapper mapper;
	
	public QnaPageDto getPageList(int currentPage, String sort, String direction) {
	    Map<String , Object> map = new HashMap<>();
	    
	    // 페이지 네이션 설정
	    int pageSize = 30;
	    int startNo = (currentPage - 1) * pageSize + 1;
	    int endNo = startNo + (pageSize - 1);
	    
	    // 파라미터 map에 값 전달
	    map.put("startNo", startNo);
	    map.put("endNo", endNo);
	    map.put("orderDirection", direction); // 정렬 방향 (asc/desc)
	    
	    int totalCount = mapper.getAllCount();
	    double temp = (double) totalCount / pageSize;
	    int totalPages = (int) Math.ceil(temp);

	    int startPage = (currentPage - 1) / 10 * 10 + 1;
	    int endPage = startPage + (10 - 1);
	    endPage = Math.min(totalPages, endPage);

	    String sortQuery = sort.equals("views") ? "views" : "latest";
	    String orderDirection = direction.equals("desc") ? "DESC" : "ASC"; // 정렬 방향

	    QnaPageDto pageDto = QnaPageDto.builder()
	        .totalCount(totalCount)
	        .totalPages(totalPages)
	        .startPage(startPage)
	        .endPage(endPage)
	        .list(sortQuery.equals("views")
	                ? mapper.selectPageListByViews(map) 
	                : mapper.selectPageListByLatest(map))
	        .build();

	    return pageDto;
	}

}
