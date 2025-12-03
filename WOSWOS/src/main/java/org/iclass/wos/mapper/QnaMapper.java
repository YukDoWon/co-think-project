// QnaMapper.java
// MyBatis Mapper 인터페이스: QnA 게시글 관련 데이터베이스 작업을 정의
package org.iclass.wos.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.iclass.wos.dto.QnaBoardDto;

@Mapper
public interface QnaMapper {
    /**
     * 새로운 게시글 삽입
     * @param dto 게시글 데이터 객체
     * @return 삽입된 행의 수
     */
    int insert(QnaBoardDto dto);
    
    /**
     * 특정 조건에 따른 게시글 목록 조회
     * @param map 조건 및 페이징 정보가 담긴 맵
     * @return 게시글 리스트·
     */
    List<QnaBoardDto> selectById(Map<String, Object> map);
    
    /**
     * 페이징 적용된 게시글 목록 조회
     * @param map 페이징 정보가 담긴 맵
     * @return 게시글 리스트
     */
    List<QnaBoardDto> selectList(Map<String, Integer> map);
    
    /**
     * 전체 게시글 조회 (간단한 목록)
     * @return 모든 게시글 리스트
     */
    List<QnaBoardDto> getAllPostShow();

    /**
     * 게시글 목록 조회 (다른 방식)
     * @return 게시글 리스트
     */
    List<QnaBoardDto> posts();

    /**
     * 특정 게시글 조회 (읽기 전용)
     * @param idx 게시글 고유 번호
     * @return 해당 게시글 데이터 객체
     */
    QnaBoardDto setReadIdx(@Param("idx") int idx);

    /**
     * 게시글 조회수 증가
     * @param idx 게시글 고유 번호
     */
    void updateViews(int idx);

    /**
     * 게시글 상세 정보 조회
     * @param idx 게시글 고유 번호
     * @return 해당 게시글 데이터 객체
     */
    QnaBoardDto selectByIdx(int idx);

    List<QnaBoardDto> searchByKeyword(@Param("keyword") String keyword);
    
    QnaBoardDto findById(int idx);
    void softDelete(Map<String, Object> param);
    void update(QnaBoardDto dto);
}
