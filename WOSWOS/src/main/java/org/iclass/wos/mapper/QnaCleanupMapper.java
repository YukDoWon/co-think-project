package org.iclass.wos.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QnaCleanupMapper {
    int deleteFilesOlderThan(int days);
    int deleteCommentsOlderThan(int days);
    int deleteBoardsOlderThan(int days);
    int deleteFilesLogOlderThan(int days);
    int deleteCommentsLogOlderThan(int days);
    int deleteBoardLogOlderThan(int days);
}

