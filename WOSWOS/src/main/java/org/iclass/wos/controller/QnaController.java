// QnaController.java
// Thymeleaf 템플릿을 사용하여 페이지 이동(뷰 렌더링)을 처리하는 Controller
package org.iclass.wos.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.iclass.wos.dto.QnaBoardDto;
import org.iclass.wos.service.QnaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/board")
public class QnaController {

    // QnaService를 생성자 주입받음
    private final QnaService QnaService;
    
    /**
     * 게시글 작성 페이지 이동
     * @return "board/write" 템플릿 경로
     */
    @GetMapping("/write")
    public String writePage() {
        return "board/write"; // Thymeleaf 템플릿 경로
    }
    
    /**
     * 게시글 목록 페이지 이동
     * @param model 모델에 게시글 리스트 추가
     * @return "board/list" 템플릿 경로
     */
    @GetMapping("/list")
    public String listPosts(Model model) {
        List<QnaBoardDto> postShow = QnaService.listPosts();
        model.addAttribute("postShow", postShow);
        return "board/list"; // 게시글 목록 템플릿
    }
    
    /**
     * 게시글 상세보기 페이지 이동
     * @param idx 조회할 게시글 고유 번호
     * @param model 모델에 게시글 정보 추가
     * @return "board/read" 템플릿 경로 
     */
    @GetMapping("/read")
    public String readPost(int idx, Model model ,HttpSession session) {
    	Set<Integer> readList = (Set<Integer>)session.getAttribute("readList");
    	if(readList==null) {
    		readList = new HashSet<Integer>();
    		readList.add(idx);
    		session.setAttribute("readList", readList);
    	}
    	 boolean increaseViews = false;
    	    if (!readList.contains(idx)) {
    	        readList.add(idx); // 조회한 글 번호 추가
    	        increaseViews = true; // 처음 읽는 거니까 조회수 증가
    	} 
    	    
    	//readList에 idx 가 있으면 조회수 카운트 안함 - false
        QnaBoardDto post = QnaService.read(idx, increaseViews);
        model.addAttribute("post", post);
        return "board/read"; // 게시글 상세보기 템플릿
    	}
}
