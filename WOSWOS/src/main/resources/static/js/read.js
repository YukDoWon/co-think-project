/************************************************************
 *                 함수 정의 영역 (Function Declarations)
 ************************************************************/

/**
 * 게시글 데이터를 가져와서 화면에 표시합니다.
 */


function loadPost() {
  const params = new URLSearchParams(window.location.search);
  const idx = params.get('idx');
  
  if (!idx) {
    alert("게시글 ID가 제공되지 않았습니다.");
    return;
  }
  
  fetch(`/api/board/read?idx=${idx}`)
    .then(response => {
      if (!response.ok) {
        throw new Error("게시글 로딩 실패");
      }
      return response.json();
    })
    .then(post => {
      document.getElementById('postTitle').textContent = post.title;
      document.getElementById('postMeta').textContent =
        "작성자: " + post.writer + " | 작성일: " +
        (post.createdAt ? post.createdAt.substring(0, 10) : "") +
        " | 조회수: " + post.views;
      document.getElementById('postSubstance').textContent = post.substance;

      // 코드 블록 처리
      function escapeHtml(str) {
        return str.replace(/&/g, "&amp;")
                  .replace(/</g, "&lt;")
                  .replace(/>/g, "&gt;");
      }
      const codeHtml = `<pre><code class="lang-${post.lang}">${escapeHtml(post.content)}</code></pre>`;
      document.getElementById('postContent').innerHTML = codeHtml;

      // 첨부파일 목록 처리
      const fileContainer = document.getElementById('fileAttachments');
      fileContainer.innerHTML = "";
      if (post.files && Array.isArray(post.files)) {
        post.files.forEach(file => {
          const downloadLink = document.createElement('a');
          downloadLink.href = `/api/files/download?file_Name=${encodeURIComponent(file.file_Path)}`;
          downloadLink.textContent = "다운로드: " + file.file_Name;
          downloadLink.target = "_blank";
          downloadLink.setAttribute('download', file.file_Name);
          downloadLink.className = "btn";
          fileContainer.appendChild(downloadLink);
        });
      }
      // Syntax highlighting 및 줄번호 초기화
      hljs.highlightAll();
      hljs.initLineNumbersOnLoad();
    })
    .catch(error => {
      console.error("오류 발생:", error);
    });
}

/**
 * 댓글 데이터를 가져와서 댓글 영역에 삽입합니다.
 * 로딩 상태와 에러 메시지도 함께 처리합니다.
 */
function loadComments() {
  const params = new URLSearchParams(window.location.search);
  const idxParam = params.get("idx");

  if (!idxParam || isNaN(Number(idxParam))) {
    alert("잘못된 접근입니다. 게시글 ID가 없습니다.");
    return;
  }

  const postId = Number(idxParam);
  const loadingDiv = document.getElementById("loading");
  const errorDiv = document.getElementById("errorMsg");
  loadingDiv.style.display = "block";
  errorDiv.style.display = "none";

  fetch(`/api/comments?postId=${postId}`)
    .then(response => {
      if (!response.ok) {
        throw new Error("댓글 불러오기 실패");
      }
      return response.json();
    })
    .then(comments => {
      console.log("전체 댓글 데이터:", comments);
      // 댓글 객체의 id와 parentId를 숫자로 강제 변환하고, 빈값은 null로 처리
	  comments.forEach(c => {
		console.log("원본 parentId:", c.parentId, "typeof:", typeof c.parentId);
	    c.id = Number(c.id);
	    // 여기에서 0을 null로 바꾸지 말자!
	    c.parentId = (c.parentId === null || c.parentId === undefined || c.parentId === "") ? null : Number(c.parentId);
		console.log(`[🔍 DEBUG] 댓글 ID: ${c.id}, 부모 ID: ${c.parentId}`);
	  });

      
      // 부모 댓글: parentId가 null인 경우
      const parentComments = comments.filter(c => c.parentId === null);
      // 답변(자식 댓글): parentId가 존재하는 경우
      const childComments = comments.filter(c => c.parentId !== null);

	  console.log("🔥 부모 댓글 목록", parentComments.map(c => c.id));
	  console.log("🔥 자식 댓글 목록", childComments.map(c => `[${c.id} => ${c.parentId}]`));
      const liveCommentList = document.getElementById("liveCommentList");
      liveCommentList.innerHTML = "";

      parentComments.forEach(parentComment => {
        const commentDiv = createCommentDiv(parentComment);
        // 현재 부모 댓글에 해당하는 답글 찾기
        const replies = childComments.filter(reply => Number(reply.parentId) === parentComment.id);
        if (replies.length > 0) {
          const replyContainer = document.createElement("div");
          replyContainer.className = "reply-container";
          replies.forEach(reply => {
            const replyDiv = createReplyDiv(reply);
            replyContainer.appendChild(replyDiv);
          });
          commentDiv.appendChild(replyContainer);
        }
        liveCommentList.appendChild(commentDiv);
      });
    })
    .catch(error => {
      console.error("댓글 불러오기 에러:", error);
      errorDiv.textContent = error.message;
      errorDiv.style.display = "block";
    })
    .finally(() => {
      loadingDiv.style.display = "none";
    });
}

function createCommentDiv(comment) {
  const commentDiv = document.createElement("div");
  commentDiv.className = "live-comment";
  commentDiv.setAttribute("data-comment-id", comment.id);

  const writerDiv = document.createElement("div");
  writerDiv.className = "writer";
  writerDiv.textContent = comment.writer;

  const textParagraph = document.createElement("p");
  textParagraph.className = "text";
  textParagraph.textContent = comment.content;

  const actionsDiv = document.createElement("div");
  actionsDiv.className = "comment-actions";

  const replyButton = document.createElement("button");
  replyButton.className = "reply-btn";
  replyButton.textContent = "답변";
  replyButton.onclick = function() {
    openReplyModal(comment.id, this);
  };

  const recommendButton = document.createElement("button");
  recommendButton.className = "recommend-btn";
  recommendButton.id = `recommend-btn-${comment.id}`;
  recommendButton.textContent = "추천";
  recommendButton.onclick = function() {
    recommendComment(comment.id);
  };

  const recommendCountSpan = document.createElement("span");
  recommendCountSpan.className = "recommend-count";
  recommendCountSpan.textContent = `추천: ${comment.recommendCount || 0}`;

  actionsDiv.appendChild(replyButton);
  actionsDiv.appendChild(recommendButton);
  actionsDiv.appendChild(recommendCountSpan);

  commentDiv.appendChild(writerDiv);
  commentDiv.appendChild(textParagraph);
  commentDiv.appendChild(actionsDiv);

  return commentDiv;
}

function createReplyDiv(reply) {
  const replyDiv = document.createElement("div");
  replyDiv.className = "reply";
  replyDiv.textContent = reply.content;
  return replyDiv;
}


/**
 * 댓글 작성 폼 제출 처리 (POST 방식)
 */
	function submitComment(event) {
	  event.preventDefault();
	  const textarea = document.getElementById("content");
	  const commentContent = textarea.value.trim();
	  if (!commentContent) {
	    alert("댓글 내용을 입력해주세요.");
	    return;
	  }
	  const params = new URLSearchParams(window.location.search);
	  const postId = Number(params.get("idx"));
	  const anonymousCheckbox = document.getElementById("anonymous");
	  const isAnonymous = anonymousCheckbox.checked ? "Y" : "N";
	  const writer = isAnonymous === "Y" ? "익명" : "ABCD";
	
	  fetch("/api/comments", {
	    method: "POST",
	    headers: { "Content-Type": "application/json" },
	    body: JSON.stringify({
		postId: postId,
		writer: writer,
		isAnonymous: isAnonymous,
		recommendCount: 0,
		content: commentContent
	    })
	  })
	    .then(response => {
	      if (!response.ok) {
	        throw new Error("댓글 등록 실패");
	      }
	      return response.json();
	    })
	    .then(() => {
	      loadComments(); // 댓글 새로 고침
	      textarea.value = "";
	    })
	    .catch(error => {
	      console.error("댓글 등록 에러:", error);
	      alert("댓글 등록에 실패했습니다.");
	    });
}

	/**	
	 * 답변 등록 처리: 입력된 답변을 해당 댓글의 답변 영역에 추가
	 */
	function submitReply() {
	  const replyText = document.getElementById('replyContent').value.trim();
	  if (replyText === "") {
	    alert("답변 내용을 입력하세요.");
	    return;
	  }

	  // ✅ 여기서 다시 선언!
	  const params = new URLSearchParams(window.location.search);
	  const idxParam = params.get("idx");

	  if (!idxParam || isNaN(Number(idxParam))) {
	    alert("게시글 정보가 유효하지 않습니다.");
	    return;
	  }

	  const postId = Number(idxParam);

	  const replyPayload = {
	    postId: postId,
	    writer: "currentUser",
	    content: replyText,
	    isAnonymous: "N",
	    recommendCount: 0,
	    parentId: currentCommentId
	  };

	  fetch("/api/comments", {
	    method: "POST",
	    headers: { "Content-Type": "application/json" },
	    body: JSON.stringify(replyPayload)
	  })
	    .then(response => {
	      if (!response.ok) {
	        throw new Error("답변 등록 실패");
	      }
	      return response.json();
	    })
	    .then(() => {
	      loadComments();
	    })
	    .catch(error => {
	      console.error("답변 등록 에러:", error);
	      alert("답변 등록에 실패했습니다.");
	    })
	    .finally(() => {
	      closeReplyModal();
	    });
	}



	/**
	 * 답변 모달 열기 (버튼 위치 기준)
	 */
	function openReplyModal(commentId, btnElement) {
	  currentCommentId = commentId;
	  const modal = document.getElementById('replyModal');
	  modal.style.display = 'block';
	  const rect = btnElement.getBoundingClientRect();
	  modal.style.left = rect.left + "px";
	  modal.style.top = (rect.bottom + window.scrollY + 5) + "px";
	}

	/**
	 * 
	 *
	 * 답변 모달 닫기
	 */
	function closeReplyModal() {
	  const modal = document.getElementById('replyModal');
	  modal.style.display = 'none';
	  document.getElementById('replyContent').value = '';
	  currentCommentId = null;
	}

	/**
	 * 추천 댓글 목록 로드: 추천 수가 1 이상인 댓글을 정렬하여 표시
	 */
	function loadRecommendedComments() {
	  const params = new URLSearchParams(window.location.search);
	  const postId = params.get('idx');
	  
	  fetch(`/api/comments?postId=${postId}`)
	    .then(response => {
	      if (!response.ok) {
	        throw new Error("추천 댓글 불러오기 실패");
	      }
	      return response.json();
	    })
	    .then(comments => {
	      // 추천 수 1 이상인 댓글 필터링 및 내림차순 정렬
	      let recommended = comments.filter(c => c.recommendCount >= 1);
	      recommended.sort((a, b) => b.recommendCount - a.recommendCount);
	      
	      const recContainer = document.getElementById("recommendedComments");
	      recContainer.innerHTML = "";
	      
	      recommended.forEach(comment => {
	        const recDiv = document.createElement("div");
	        recDiv.className = "live-comment";
	        
	        const writerDiv = document.createElement("div");
	        writerDiv.className = "writer";
	        writerDiv.textContent = comment.writer;
	        	
	        const textP = document.createElement("p");
	        textP.className = "text";
	        textP.textContent = comment.content;
	        
	        recDiv.appendChild(writerDiv);
	        recDiv.appendChild(textP);
	        recContainer.appendChild(recDiv);
	      });
	    })
	    .catch(error => {
	      console.error("추천 댓글 불러오기 에러:", error);
	    });
	}

	/**
	 * 추천 버튼 처리 함수: 추천 API 호출 후 댓글 리스트 갱신
	 */
	let recommendedComments = {}; // 추천 상태를 저장할 객체 (클라이언트 상태)

	function recommendComment(commentId) {
	  const userId = "currentUser";
	  const dto = {
	    commentId: commentId,
	    userId: userId,
	    recommendTime: new Date().toISOString()
	  };

	  fetch(`/api/${commentId}/recommend`, {
	    method: "POST",
	    headers: { "Content-Type": "application/json" },
	    body: JSON.stringify(dto)
	  })
	  .then(response => {
	    if (!response.ok) {
	      throw new Error("추천 실패");
	    }
	    return response.text(); // ✅ 응답 메시지를 읽는다
	  })
	  .then(message => {
	    if (message === "추천 완료") {
	      recommendedComments[commentId] = true;
	      const btn = document.getElementById(`recommend-btn-${commentId}`);
	      btn.textContent = "추천 취소";
	      btn.onclick = function() { cancelRecommend(commentId); };
	    } else if (message === "추천 취소") {
	      delete recommendedComments[commentId];
	      const btn = document.getElementById(`recommend-btn-${commentId}`);
	      btn.textContent = "추천";
	      btn.onclick = function() { recommendComment(commentId); };
	    }

	    alert(message); // ✅ 서버가 보내준 그대로 alert
	    loadComments();
		loadRecommendedComments();
	  })
	  .catch(error => {
	    console.error("추천 에러:", error);
	    alert("추천 실패");
	  });
	}


	function cancelRecommend(commentId) {
	  if (!recommendedComments[commentId]) {
	    alert("추천되지 않은 댓글입니다.");
	    return;
	  }

	  const userId = "currentUser";
	  const dto = {
	    commentId: commentId,
	    userId: userId,
	    recommendTime: new Date().toISOString()
	  };

	  fetch(`/api/comments/${commentId}/cancel-recommend`, {
	    method: "POST",
	    headers: { "Content-Type": "application/json" },
	    body: JSON.stringify(dto)
	  })
	  .then(response => {
	    if (!response.ok) {
	      throw new Error("추천 취소 실패");
	    }
	    delete recommendedComments[commentId];

	    const btn = document.getElementById(`recommend-btn-${commentId}`);
	    btn.textContent = "추천";
	    btn.onclick = function() { recommendComment(commentId); };

	    alert("추천 취소 완료!");
	    loadComments();
	  })
	  .catch(error => {
	    console.error("추천 취소 에러:", error);
	    alert("추천 취소 실패");
	  });
	}


/************************************************************
 *                 전역 변수 (Globals)
 ************************************************************/
let currentUser = null;  // 현재 답변할 댓글의 ID
let currentCommentId = null;

/************************************************************
 *  DOM 준비 후 이벤트 등록 및 초기 로드 (window.onload)
 ************************************************************/
	window.onload = function() {
	  // DOM 요소 접근
	  const sidebar = document.getElementById("sideModal");
	  const openBtn = document.getElementById("openSidebarBtn");
	  const contentArea = document.getElementById("sidebarContent");
	
	  // 사이드 모달 열기 이벤트 등록
	  openBtn.addEventListener("click", () => {
	    sidebar.style.left = "0";
	    fetch("/board/list")
	      .then(res => res.text())
	      .then(html => {
	        const parser = new DOMParser();
	        const doc = parser.parseFromString(html, "text/html");
	        const listSection = doc.querySelector("#boardlist");
	        contentArea.innerHTML = listSection ? listSection.innerHTML : "<p>목록을 불러올 수 없습니다.</p>";
	      });
	  });
	
	  // 사이드 모달 닫기 함수 (전역에서 접근 가능하도록)
	  window.closeSidebar = function() {
	    sidebar.style.left = "-450px";
	  };
	
	  // 초기 로드 호출: 게시글, 댓글, 추천 댓글 데이터
	  loadPost();
	  loadComments();
	  loadRecommendedComments();
	};

	// 게시글, 댓글 삭제 JSON 받아서 수정/삭제 버튼 제어
	const params = new URLSearchParams(window.location.search);
	const idx = params.get('idx');
	
	fetch(`/api/board/${idx}`)
	  .then(res => {
	    console.log("📡 fetch 응답 상태코드:", res.status); 
	    return res.json();
	  })
	  .then(result => {
	    console.log("📦 응답 데이터(result):", result); // ← 전체 응답 확인

	    const data = result.data;
	    const isOwner = result.isOwner;

	    console.log("📝 게시글 데이터:", data);     // ← 게시글 내용(title, writer 등)
	    console.log("🔐 작성자 본인 여부:", isOwner); // ← true/false

	    document.getElementById('postTitle').textContent = data.title;
	    document.getElementById('postMeta').textContent = `작성자: ${data.writer} / 작성일: ${data.createdAt}`;
	    document.getElementById('postSubstance').textContent = data.substance;
	    document.querySelector('#postContent code').textContent = data.content;

	    if (isOwner) {
	      document.getElementById("editBtn").style.display = "inline-block";
	      document.getElementById("deleteBtn").style.display = "inline-block";
	    }
	  });

	  document.getElementById("deleteBtn").addEventListener("click", () => {
	    if (confirm("정말 삭제하시겠습니까?")) {
			fetch(`/api/board/soft-delete/${idx}`, {
			  method: 'PATCH'
			})
			.then(res => {
			  if (res.ok) {
			    alert("삭제 성공!"); 
			    location.replace("/board/list"); // 캐시 없이 새 페이지로 이동
			  } else {
			    alert("삭제 권한이 없습니다!");
			  }
			});
	    }
	  });
	  
	  
	  /* 게시글 수정 기능 */
	  function goToEdit() {
	    const params = new URLSearchParams(window.location.search);
	    const idx = params.get('idx');
	    location.href = `/board/write?mode=edit&idx=${idx}`;
	  }
