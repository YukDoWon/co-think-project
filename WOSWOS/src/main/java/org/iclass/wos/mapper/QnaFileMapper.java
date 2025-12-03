// QnaFileMapper.java
// MyBatis Mapper 인터페이스: QnA 파일 관련 데이터베이스 작업을 정의
package org.iclass.wos.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.iclass.wos.dto.QnaFileDto;

@Mapper
public interface QnaFileMapper {
    /**
     * 단일 파일 정보 삽입
     * @param dto 파일 데이터 객체
     * @return 삽입된 행의 수
     */
    int insert(QnaFileDto dto);
    
    /**
     * 여러 파일 정보를 한 번에 삽입
     * @param fileDto 파일 데이터 객체 리스트
     */
    void insertFiles(QnaFileDto fileDto);

    /**
     * 특정 게시글의 파일 리스트 조회
     * @param board_id 게시글 고유 번호
     * @return 파일 데이터 객체 리스트
     */
    List<QnaFileDto> selectFilesByBoardId(int board_id);

	void deleteByPostId(int idx);

	void deleteByFilePath(String file_Path);
}
