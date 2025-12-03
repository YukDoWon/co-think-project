let sortDirection = 'desc';  // 기본 정렬: 내림차순
let currentSort = 'latest';  // 기본 정렬 기준: 최신순
let currentPage = 1;  // 기본 페이지: 1

// 게시글 가져오기 함수
function fetchPosts(page = 1, sort = `${currentSort},${sortDirection}`) {
  console.log("📦 요청 보냄 👉", page, sort);

  // 페이지 이동 시 정렬 상태 초기화
  if (page !== currentPage) {
    currentSort = 'latest';  // 정렬 기준: 최신순
    sortDirection = 'desc';  // 정렬 방향: 내림차순
  }

  fetch(`/api/board/page?page=${page}&sort=${sort}&t=${Date.now()}`)
    .then(response => response.json())
    .then(data => {
      console.log("📥 데이터 수신됨", data);
      if (data && data.list && data.list.length > 0) {
        renderPosts(data.list);  // 게시글 새로 렌더링
        renderPagination(data.totalPages);  // 페이지네이션 렌더링
      } else {
        renderPosts([]);  // 게시글이 없을 때 처리
        document.getElementById('pagination').innerHTML = '';
      }

      // 페이지네이션 후 버튼 상태 초기화 및 아이콘 업데이트
      resetSortButtons();
      updateSortIcons();  // 정렬 아이콘을 새로 고침
    })
    .catch(error => {
      console.error("🔥 오류 발생!", error);
    });
}


// 페이지네이션 렌더링 함수
function renderPagination(totalPages) {
  const pagination = document.getElementById('pagination');
  pagination.innerHTML = ''; // 기존 버튼들을 초기화

  const prev = document.createElement('button');
  prev.textContent = '◀ 이전';
  prev.disabled = currentPage === 1;  // 첫 번째 페이지에서는 '이전' 버튼 비활성화
  prev.addEventListener('click', () => {
    if (currentPage > 1) {
      currentPage--;  // 페이지 번호 감소
      fetchPosts(currentPage, `${currentSort},${sortDirection}`);  // 페이지 로드
    }
  });

  const next = document.createElement('button');
  next.textContent = '다음 ▶';
  next.disabled = currentPage === totalPages;  // 마지막 페이지에서는 '다음' 버튼 비활성화
  next.addEventListener('click', () => {
    if (currentPage < totalPages) {
      currentPage++;  // 페이지 번호 증가
      fetchPosts(currentPage, `${currentSort},${sortDirection}`);  // 페이지 로드
    }
  });

  pagination.appendChild(prev);
  pagination.appendChild(next);
}

// 게시글 렌더링 함수
function renderPosts(posts) {
  const tbody = document.getElementById('postTableBody');
  tbody.innerHTML = '';

  if (posts.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;">게시글이 없습니다.</td></tr>`;
    return;
  }

  const directionIcon = sortDirection === 'desc' ? '▲' : '▼';
  const medalEmojis = ['🥇', '🥈', '🥉'];

  // 메달 정보는 페이지마다 새로 계산
  posts.forEach((post, index) => {
    // 메달 붙일지 판단
    const commentLabel = `[${post.commentCount || 0}-${post.recommendCommentCount || 0}]`; // 💬 댓글수-추천수
    let viewsDisplay = post.views;
    if (currentSort === 'views' && sortDirection === 'desc' && index < 3 && currentPage === 1) {
      // 메달 아이콘이 표시될 위치
      viewsDisplay += ' ' + medalEmojis[index];
    }

    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td style="text-align:center;">${directionIcon}</td>
      <td>${post.title} ${commentLabel}</td>
      <td>${post.writer}</td>
      <td>${post.createdAt ? post.createdAt.substring(0, 10) : ''}</td>
      <td>${viewsDisplay}</td>
    `;
    tr.addEventListener('click', () => {
      window.location.href = `/board/read?idx=${post.idx}`;
    });
    tbody.appendChild(tr);
  });
}

// 정렬 기준 설정 함수
function setSort(clickedSort) {
  // 페이지 이동 후에는 정렬 상태 초기화
  currentPage = 1;  // 첫 번째 페이지로 이동

  // 기존 로직: 정렬 기준 설정
  if (clickedSort === 'views') {
    if (currentSort === 'views') {
      return;
    }
    currentSort = 'views';
    sortDirection = 'desc';
  }

  if (clickedSort === 'latest') {
    if (currentSort !== 'latest') {
      currentSort = 'latest';
      sortDirection = 'desc';
    } else {
      // 최신순 정렬일 때는 방향을 토글
      sortDirection = sortDirection === 'desc' ? 'asc' : 'desc';
    }
  }

  fetchPosts(currentPage, `${currentSort},${sortDirection}`);  // 새로 정렬된 데이터를 가져옴
  updateSortIcons();  // 정렬 아이콘 업데이트
  resetSortButtons();  // 버튼 상태 초기화
}

// 정렬 아이콘 업데이트 함수
function updateSortIcons() {
  const latestIcon = document.getElementById('sortIcon-latest');
  const viewsIcon = document.getElementById('sortIcon-views');

  latestIcon.textContent = '';
  viewsIcon.textContent = '';

  if (currentSort === 'latest') {
    latestIcon.textContent = sortDirection === 'desc' ? '▲' : '▼';
  } else if (currentSort === 'views') {
    viewsIcon.textContent = sortDirection === 'desc' ? '▼' : '▲';
  }
}

// 페이지가 넘어갈 때 정렬 버튼 상태 초기화
function resetSortButtons() {
  const latestButton = document.getElementById('sortButton-latest');
  const viewsButton = document.getElementById('sortButton-views');

  if (latestButton) {
    latestButton.classList.remove('active');
  }
  if (viewsButton) {
    viewsButton.classList.remove('active');
  }

  if (currentSort === 'latest' && latestButton) {
    latestButton.classList.add('active');
  } else if (currentSort === 'views' && viewsButton) {
    viewsButton.classList.add('active');
  }
}

// 검색 기능
function searchPosts() {
  const keyword = document.getElementById('searchInput').value.trim().toLowerCase();
  if (!keyword) return alert("검색어를 입력하세요");

  fetch(`/api/board/search?keyword=${encodeURIComponent(keyword)}`)
    .then(res => res.json())
    .then(data => {
      if (data && data.length > 0) {
        renderPosts(data);
      } else {
        document.getElementById('postTableBody').innerHTML = "<tr><td colspan='5'>검색 결과 없음</td></tr>";
        document.getElementById('pagination').innerHTML = '';
      }
    })
    .catch(err => {
      console.error("검색 중 오류났심더!", err);
    });
}

// DOM 로드 후 초기 데이터 로딩
window.addEventListener('DOMContentLoaded', () => {
  fetchPosts(currentPage);
});
