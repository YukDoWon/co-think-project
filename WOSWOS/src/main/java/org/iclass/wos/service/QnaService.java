package org.iclass.wos.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.iclass.wos.dto.QnaBoardDto;
import org.iclass.wos.dto.QnaFileDto;
import org.iclass.wos.mapper.QnaFileMapper;
import org.iclass.wos.mapper.QnaMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor

public class QnaService {
    private final QnaMapper mapper;
    private final QnaFileMapper fileMapper;
    private static final String UPLOAD_DIR = "C:/upload"; // ✅ 공통 경로 상수

    public int register(QnaBoardDto dto, List<QnaFileDto> fileList, MultipartFile[] files) {
        log.info("컨트롤러 -> 서비스 dto 확인 : {}", dto);
        mapper.insert(dto);
        int board_id = dto.getIdx();

        if (files != null && files.length > 0) {
            File uploadDirFile = new File(UPLOAD_DIR);
            if (!uploadDirFile.exists()) uploadDirFile.mkdirs();

            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                if (!file.isEmpty()) {
                    try {
                        String originalFilename = file.getOriginalFilename();
                        String storedFileName = UUID.randomUUID() + "_" + originalFilename;
                        String file_Path = Paths.get(UPLOAD_DIR, storedFileName).toString();

                        file.transferTo(new File(file_Path));
                        log.info("파일 저장 완료: {}", file_Path);

                        QnaFileDto fileDto = fileList.get(i);
                        fileDto.setFile_Name(originalFilename);
                        fileDto.setBoard_id(board_id);
                        fileDto.setFile_Path(storedFileName);
                        fileDto.setUpload_Date(LocalDateTime.now());

                        fileMapper.insert(fileDto);
                    } catch (IOException e) {
                        log.error("파일 저장 실패: {}", file.getOriginalFilename(), e);
                    }
                }
            }
        }
        return board_id;
    }

    public List<QnaBoardDto> listPosts() {
        return mapper.getAllPostShow();
    }

    @Transactional
    public QnaBoardDto read(int idx, boolean request) {
        if (request) mapper.updateViews(idx);
        QnaBoardDto post = mapper.setReadIdx(idx);
        List<QnaFileDto> files = fileMapper.selectFilesByBoardId(idx);
        post.setFiles(files);
        log.info("read service : {}", files);
        return post;
    }

    public List<QnaFileDto> getFilesByPost(int idx) {
        return null;
    }

    public List<QnaBoardDto> searchPosts(String keyword) {
        return mapper.searchByKeyword("%" + keyword + "%");
    }

    public QnaBoardDto findById(int idx) {
        QnaBoardDto dto = mapper.findById(idx);
        if (dto != null) {
            List<QnaFileDto> files = fileMapper.selectFilesByBoardId(idx);
            dto.setFiles(files);
        }
        return dto;
    }

    @Transactional
    public void softDelete(int idx, String deletedBy) {
        log.info("postId 확인 : {}", idx);
        log.info("deletedBy 확인 : {}", deletedBy);
        Map<String, Object> param = new HashMap<>();
        param.put("idx", idx);
        param.put("deletedBy", deletedBy);
        mapper.softDelete(param);
        fileMapper.deleteByPostId(idx);
    }
    
    @Transactional
    public void updateWithFiles(QnaBoardDto dto, List<QnaFileDto> existingFiles, MultipartFile[] newFiles) throws IOException {
        int postId = dto.getIdx();
        mapper.update(dto);

        List<QnaFileDto> storedFiles = fileMapper.selectFilesByBoardId(postId);
        Set<String> keepPaths = existingFiles != null
                ? existingFiles.stream().map(QnaFileDto::getFile_Path).collect(Collectors.toSet())
                : new HashSet<>();

        for (QnaFileDto file : storedFiles) {
            if (!keepPaths.contains(file.getFile_Path())) {
                fileMapper.deleteByFilePath(file.getFile_Path());

                File deleteFile = new File(Paths.get(UPLOAD_DIR, file.getFile_Path()).toString());
                if (deleteFile.exists()) {
                    boolean deleted = deleteFile.delete();
                    log.info("파일 삭제 {}: {}", deleteFile.getName(), deleted);
                }
            }
        }

        if (newFiles != null && newFiles.length > 0) {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            for (MultipartFile file : newFiles) {
                if (!file.isEmpty()) {
                    String originalFilename = file.getOriginalFilename();
                    String storedFileName = UUID.randomUUID() + "_" + originalFilename;
                    String file_Path = Paths.get(UPLOAD_DIR, storedFileName).toString();

                    file.transferTo(new File(file_Path));
                    log.info("새 파일 저장 완료: {}", file_Path);

                    QnaFileDto fileDto = QnaFileDto.builder()
                            .board_id(postId)
                            .file_Name(originalFilename)
                            .file_Path(storedFileName)
                            .upload_Date(LocalDateTime.now()) // ✅ 누락 필드 보완
                            .build();

                    fileMapper.insertFiles(fileDto);
                }
            }
        }
    }
}
