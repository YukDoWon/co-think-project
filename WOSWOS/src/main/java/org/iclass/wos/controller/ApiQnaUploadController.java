// ApiQnaUploadController.java
// 파일 다운로드 관련 API를 처리하는 Controller
package org.iclass.wos.controller;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/files")
public class ApiQnaUploadController {

    // 파일 업로드 디렉토리 경로 (application.properties에 설정)
    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 파일 다운로드 API
     * @param file_Name 다운로드할 파일의 이름
     * @return 파일 리소스를 포함한 Respons+eEntity (강제 다운로드)
     */
    @GetMapping("/download")
    public ResponseEntity<Resource> download(@RequestParam String file_Name) {
        // 업로드 디렉토리와 파일명을 결합하여 파일 경로 생성
        Path path = Paths.get(uploadDir, file_Name);
        Resource resource = new FileSystemResource(path.toFile());
        log.info("파일 저장 {}", file_Name);
        if (!resource.exists()) {
            // 파일이 존재하지 않으면 404 응답
            return ResponseEntity.notFound().build();
        }

        // 파일명 인코딩 처리 후 Content-Disposition 헤더 설정
        String encFileName = UriUtils.encode(file_Name, StandardCharsets.UTF_8);
        String contentDisposition = "attachment; file_Name=\"" + encFileName + "\"";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
