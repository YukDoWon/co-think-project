// QnaPageMapper.java
// MyBatis Mapper 인터페이스: QnA 게시글 페이징 관련 데이터베이스 작업을 정의
package org.iclass.wos.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.iclass.wos.dto.QnaBoardDto;

@Mapper
public interface QnaPageMapper {
    /**
     * 전체 게시글 수 조회
     * @return 전체 게시글 수
     */
    public int getAllCount();

    /**
     * 특정 범위의 게시글 리스트 조회 (페이징)
     * @param map 시작번호와 끝번호를 담은 맵
     * @return 해당 범위의 게시글 리스트
     */

	public List<QnaBoardDto> selectPageListByViews(Map<String, Object> map);
	public List<QnaBoardDto> selectPageListByLatest(Map<String, Object> map);

}
