window.submitForm = async function () {
  const submitBtn = document.getElementById('submitBtn');
  if (submitBtn.disabled) return;
  submitBtn.disabled = true;

  const params = new URLSearchParams(window.location.search);
  const mode = params.get('mode');
  const idx = params.get('idx');
  const isEdit = mode === 'edit' && idx;

  const formData = new FormData();
  formData.append("title", document.getElementById('title').value);
  formData.append("substance", document.getElementById('substance').value);
  formData.append("content", editor.getValue());
  formData.append("lang", document.getElementById('lang').value);

  // ✅ 기존 파일 정보 수집
  const existingFilePaths = Array.from(document.querySelectorAll('input[name="existingFiles"]'))
    .map(input => input.value);
  formData.append("existingFiles", JSON.stringify(existingFilePaths));

  // ✅ 새 파일 추가
  files.forEach(file => formData.append("files", file));

  const url = isEdit ? `/api/board/update/${idx}` : '/api/board/write';
  const method = 'POST';  // 🚨 무조건 POST로


  try {
    const res = await fetch(url, {
      method,
      body: formData,
	  credentials: 'include'
    });
    const result = await res.json();
    if (!res.ok) throw new Error(result.message || '서버 오류');

    alert(isEdit ? '게시글이 수정되었습니다.' : '게시글이 등록되었습니다.');
    window.location.href = '/board/list';
  } catch (err) {
    console.error("🚨 저장 실패:", err);
    alert("에러: " + err.message);
    submitBtn.disabled = false;
  }
};

// ✅ Ace Editor + 파일 드래그 처리
const editor = ace.edit("editor");
editor.setTheme("ace/theme/tomorrow_night");
editor.setFontSize(15);
editor.setShowPrintMargin(false);
editor.session.setUseWrapMode(true);
editor.session.setMode("ace/mode/text");

const langMap = {
  java: "java",
  javascript: "javascript",
  python: "python",
  html: "html",
  css: "css",
  sql: "sql"
};

document.getElementById("lang").addEventListener("change", () => {
  const selectedLang = document.getElementById("lang").value.toLowerCase();
  editor.session.setMode(`ace/mode/${langMap[selectedLang] || 'text'}`);
});

let files = new Set();
const dropArea = document.getElementById("dropArea");
const fileInput = document.getElementById("fileInput");
const newFilesDiv = document.getElementById("newFiles");

function handleFiles(fileList) {
  for (const file of fileList) files.add(file);
  updateFileList();
}

function updateFileList() {
  newFilesDiv.innerHTML = "<h4>New Files</h4>";
  Array.from(files).forEach(file => {
    const div = document.createElement("div");
    div.className = "file-item";
    div.innerHTML = `<span>${file.name}</span> <button type="button" onclick="removeFile('${file.name}')">×</button>`;
    newFilesDiv.appendChild(div);
  });
}

window.removeFile = function (fileName) {
  files = new Set(Array.from(files).filter(file => file.name !== fileName));
  updateFileList();
};

window.removeExistingFile = function (btn) {
  const item = btn.closest('.file-item');
  if (item) item.remove();
};

dropArea.addEventListener("dragover", e => {
  e.preventDefault();
  dropArea.classList.add("dragover");
});

dropArea.addEventListener("dragleave", () => dropArea.classList.remove("dragover"));

dropArea.addEventListener("drop", e => {
  e.preventDefault();
  dropArea.classList.remove("dragover");
  handleFiles(e.dataTransfer.files);
});

dropArea.addEventListener("click", () => fileInput.click());
fileInput.addEventListener("change", () => handleFiles(fileInput.files));

// ✅ 수정 모드 진입 시 기존 데이터 불러오기
window.addEventListener("DOMContentLoaded", () => {
  const params = new URLSearchParams(window.location.search);
  const mode = params.get('mode');
  const idx = params.get('idx');
  const isEdit = mode === 'edit' && idx;

  if (isEdit) {
    fetch(`/api/board/${idx}`)
      .then(res => res.json())
      .then(result => {
        const data = result.data;
        const isOwner = result.isOwner;

        if (!isOwner) {
          alert("수정 권한이 없습니다.");
          location.href = "/board/list";
          return;
        }

        document.getElementById("title").value = data.title;
        document.getElementById("substance").value = data.substance;
        document.getElementById("lang").value = data.lang;

        const aceLang = langMap[data.lang.toLowerCase()] || 'text';
        editor.session.setMode(`ace/mode/${aceLang}`);
        editor.setValue(data.content, -1);

        const existingFilesDiv = document.getElementById("existingFiles");
        existingFilesDiv.innerHTML = "<h4>Existing Files</h4>";

        data.files.forEach(file => {
          const div = document.createElement("div");
          div.className = "file-item";
          div.innerHTML = `
            <span>${file.file_Name}</span>
            <input type="hidden" name="existingFiles" value="${file.file_Path}">
            <button type="button" onclick="removeExistingFile(this)">×</button>
          `;
          existingFilesDiv.appendChild(div);
        });
      })
      .catch(err => {
        console.error("게시글 로딩 실패", err);
        alert("게시글 정보를 불러오지 못했습니다.");
      });
  }
});
