// ApiQnaController.java
// Q&A API 관련 엔드포인트를 처리하는 Controller
package org.iclass.wos.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.iclass.wos.dto.QnaBoardDto;
import org.iclass.wos.dto.QnaFileDto;
import org.iclass.wos.dto.QnaPageDto;
import org.iclass.wos.service.QnaCommentsService;
import org.iclass.wos.service.QnaPageService;
import org.iclass.wos.service.QnaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/api/board")
public class ApiQnaController {
    
    // QnaService와 QnaPageService를 생성자 주입받음
    private final QnaService QnaService;
    private final QnaPageService PageService;
    private final QnaCommentsService CommentsService;
    /**
     * 게시글 등록 API
     * @param title 게시글 제목
     * @param substance 게시글 요약/부제
     * @param content 게시글 본문
     * @param language 게시글 언어
     * @param files 첨부파일 배열 (옵션)
     * @return 게시글 등록 결과 (board_id 및 메시지)
     */
    @PostMapping("/write")
    public ResponseEntity<?> writePost(
            @RequestParam String title,
            @RequestParam String substance,
            @RequestParam String content,
            @RequestParam String lang,
            @RequestParam(required = false) MultipartFile[] files) {
        log.info("title = {}", title);
        log.info("substance = {}", substance);
        log.info("content = {}", content);
        
        try {
            // 게시글 정보를 담은 DTO 생성
            QnaBoardDto dto = QnaBoardDto.builder()
                    .title(title)
                    .substance(substance)
                    .content(content)
                    .writer("작성자")
                    .lang(lang)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // 첨부파일 DTO 리스트 초기화
            List<QnaFileDto> fileList = new ArrayList<>();
            if (files != null && files.length > 0) {
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        // 각 첨부파일의 정보 저장
                        QnaFileDto fileDto = QnaFileDto.builder()
                                .file_Name(file.getOriginalFilename())
                                .build();
                        fileList.add(fileDto);
                    }
                }
            }
            // 게시글 등록 및 파일 저장 처리 후 게시글 ID 반환
            int board_id = QnaService.register(dto, fileList, files);
            return ResponseEntity.ok(Map.of("board_id", board_id, "message", "게시글이 성공적으로 등록되었습니다."));
        } catch (Exception e) {
            log.error("게시글 등록 실패: ", e);
            return ResponseEntity.badRequest().body(Map.of("error", "게시글 등록에 실패했습니다."));
        }
    }

    /**
     * 전체 게시글 목록 조회 API
     * @return 모든 게시글의 리스트
     */
    @GetMapping("/list")
    public ResponseEntity<List<QnaBoardDto>> listPosts() {
        List<QnaBoardDto> posts = QnaService.listPosts();
        log.info("목록확인 : {} ", posts);
        return ResponseEntity.ok(posts);
    }
    
    /**
     * 페이지 단위로 게시글 목록 조회 API
     * @param page 조회할 페이지 번호 (기본값 1)
     * @return 페이지 정보와 해당 페이지의 게시글 리스트를 포함한 DTO
     */
    @GetMapping("/page")
    public ResponseEntity<QnaPageDto> getPageList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "latest,desc") String sort
    ) {
        String[] parts = sort.split(",");
        String sortField  = parts[0];
        String direction = parts[1];

        QnaPageDto pageDto = PageService.getPageList(page, sortField, direction);
        return ResponseEntity.ok(pageDto);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<QnaBoardDto>> searchBoard(@RequestParam("keyword") String keyword) {
        log.info("🔍 검색어: {}", keyword);
        List<QnaBoardDto> results = QnaService.searchPosts(keyword);
        return ResponseEntity.ok(results);
    }
    /**
     * 특정 게시글 상세 조회 API
     * @param idx 조회할 게시글의 고유 번호
     * @return 해당 게시글 정보 DTO
     */
    @GetMapping("/read")
    public ResponseEntity<QnaBoardDto> readPost(@RequestParam int idx)  {
        QnaBoardDto post = QnaService.read(idx, false);
        return ResponseEntity.ok(post);
    }
    
    @GetMapping("/{idx}")
    public ResponseEntity<?> getBoardDetail(@PathVariable int idx, HttpSession session) {
        String writer = (String) session.getAttribute("writer");

        // ⭐ 테스트용: writer가 null이여도 수정/삭제 가능하게끔 test 
        QnaBoardDto dto = QnaService.findById(idx); 
        if (writer == null) {
        	writer = dto.getWriter();  // 테스트 시 본인이 작성자인 걸로 간주
        }
        
        // Qna_Files 테이블에서 idx 로 조회해서 -> QnaBoardDto의 files 변수에 저장.
        
        boolean isOwner = dto.getWriter().equals(writer); 
        log.info("💡 요청받은 idx = {}", idx);
        log.info("🥓🥓 요청받은 writer = {}", writer);

        Map<String, Object> result = new HashMap<>();
        result.put("data", dto);
        result.put("isOwner", isOwner);

        return ResponseEntity.ok(result);
    }

    // 게시글 삭제
    @PatchMapping("/soft-delete/{idx}")
    public ResponseEntity<?> softDeleteBoard(@PathVariable int idx, HttpSession session) {
        String writer = (String) session.getAttribute("writer");
        QnaBoardDto dto = QnaService.findById(idx);

        if (writer == null) 
        	writer = "작성자";  // 테스트용
        if (!dto.getWriter().equals(writer)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("삭제 권한 없음");
        }
        
        QnaService.softDelete(idx, writer);       
        CommentsService.softDeleteComment(idx, writer);
        return ResponseEntity.ok().build();
    }
    
    // 게시글 수정
    @PostMapping(
    		  value = "/update/{idx}",
    		  consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    		)
    public ResponseEntity<?> updateBoard(
            @PathVariable int idx,
            @RequestParam("title") String title,
            @RequestParam("substance") String substance,
            @RequestParam("content") String content,
            @RequestParam("lang") String lang,
            @RequestParam(value = "existingFiles", required = false) String existingFilesJson,
            @RequestParam(value = "files", required = false) MultipartFile[] files,
            HttpSession session
    ) {
        try {
            String currentUser = (String) session.getAttribute("writer");  // ✅ 로그인 사용자 ID
            if (currentUser == null) {
            	currentUser = "작성자";  // 테스트용 
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body(ApiResponse.error("로그인이 필요합니다."));
            }

            QnaBoardDto existing = QnaService.findById(idx);

            if (!existing.getWriter().equals(currentUser)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("수정 권한이 없습니다."));
            }

            QnaBoardDto dto = QnaBoardDto.builder()
                    .idx(idx)
                    .title(title)
                    .substance(substance)
                    .content(content)
                    .lang(lang)
                    .writer(currentUser)
                    .updatedAt(LocalDateTime.now())
                    .build();

            if (existingFilesJson != null) {
                ObjectMapper objectMapper = new ObjectMapper();
                List<String> paths = objectMapper.readValue(existingFilesJson, new TypeReference<>() {});
                List<QnaFileDto> keepFiles = paths.stream()
                        .map(path -> QnaFileDto.builder().file_Path(path).build())
                        .collect(Collectors.toList());
                dto.setFiles(keepFiles);
            }

            QnaService.updateWithFiles(dto, dto.getFiles(), files);
            return ResponseEntity.ok(ApiResponse.success("게시글이 성공적으로 수정되었습니다."));
        } catch (Exception e) {
            log.error("게시글 수정 실패", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("서버 오류로 인해 게시글 수정 실패"));
        }
    }
}