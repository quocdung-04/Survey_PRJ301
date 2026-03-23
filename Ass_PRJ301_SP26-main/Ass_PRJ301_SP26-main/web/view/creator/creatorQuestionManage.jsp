<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Thêm câu hỏi - ${requestScope.survey.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        .creator-sidebar .nav-link:hover { background: rgba(255,255,255,0.1); border-radius: 4px; }
        .main-content { min-height: calc(100vh - 60px); }
        .option-row { margin-bottom: 0.5rem; }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <div class="d-flex flex-grow-1" style="min-height: 0;">
        <jsp:include page="creatorSidebar.jsp">
            <jsp:param name="active" value="questions"/>
        </jsp:include>
        <main class="flex-grow-1 main-content p-4 bg-light">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h4>Thêm câu hỏi</h4>
                    <p class="text-muted mb-0">Khảo sát: ${requestScope.survey.title}</p>
                </div>
                <a href="${pageContext.request.contextPath}/creatorQuestionController?action=select" class="btn btn-outline-secondary btn-sm">Chọn khảo sát khác</a>
            </div>

            <c:if test="${requestScope.error != null}">
                <div class="alert alert-danger">${requestScope.error}</div>
            </c:if>

            <div class="card shadow-sm mb-4">
                <div class="card-header">Câu hỏi đã thêm</div>
                <div class="card-body">
                    <c:forEach var="q" items="${requestScope.questions}" varStatus="st">
                        <div class="border rounded p-3 mb-2 d-flex justify-content-between align-items-start">
                            <div class="flex-grow-1">
                                <strong>${st.index + 1}. ${q.content}</strong>
                                <span class="badge bg-secondary ms-2">
                                    <c:choose>
                                        <c:when test="${q.questionType == 1}">Trắc nghiệm 1 đáp án</c:when>
                                        <c:when test="${q.questionType == 2}">Trắc nghiệm nhiều đáp án</c:when>
                                        <c:otherwise>Tự luận ngắn</c:otherwise>
                                    </c:choose>
                                </span>
                                <c:if test="${q.required}"><span class="badge bg-danger ms-1">Bắt buộc</span></c:if>
                                <c:if test="${!empty q.options}">
                                    <ul class="list-unstyled small mt-2 mb-0">
                                        <c:forEach var="opt" items="${q.options}">
                                            <li><i class="bi bi-dot"></i> ${opt.optionText}</li>
                                        </c:forEach>
                                    </ul>
                                </c:if>
                            </div>
                            <div class="btn-group btn-group-sm ms-2">
                                <a href="${pageContext.request.contextPath}/creatorQuestionController?action=add&surveyId=${requestScope.survey.surveyId}&editQuestionId=${q.questionId}" class="btn btn-outline-primary" title="Chỉnh sửa"><i class="bi bi-pencil-square"></i> Sửa</a>
                                <a href="#" class="btn btn-outline-danger btn-delete-question" data-question-id="${q.questionId}" data-survey-id="${requestScope.survey.surveyId}" title="Xóa"><i class="bi bi-trash"></i> Xóa</a>
                            </div>
                        </div>
                    </c:forEach>
                    <c:if test="${empty requestScope.questions}">
                        <p class="text-muted mb-0">Chưa có câu hỏi. Thêm câu hỏi bên dưới.</p>
                    </c:if>
                </div>
            </div>

            <div class="card shadow-sm">
                <div class="card-header">${requestScope.editQuestion != null ? 'Chỉnh sửa câu hỏi' : 'Thêm câu hỏi mới'}</div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/creatorQuestionController" method="post" id="questionForm">
                        <input type="hidden" name="action" value="${requestScope.editQuestion != null ? 'update' : 'add'}">
                        <input type="hidden" name="surveyId" value="${requestScope.survey.surveyId}">
                        <c:if test="${requestScope.editQuestion != null}">
                            <input type="hidden" name="questionId" value="${requestScope.editQuestion.questionId}">
                        </c:if>
                        <div class="mb-3">
                            <label class="form-label">Loại câu hỏi</label>
                            <div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="questionType" id="type1" value="1" ${requestScope.editQuestion == null || requestScope.editQuestion.questionType == 1 ? 'checked' : ''}>
                                    <label class="form-check-label" for="type1">Trắc nghiệm 1 đáp án</label>
                                </div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="questionType" id="type2" value="2" ${requestScope.editQuestion != null && requestScope.editQuestion.questionType == 2 ? 'checked' : ''}>
                                    <label class="form-check-label" for="type2">Trắc nghiệm nhiều đáp án</label>
                                </div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="questionType" id="type3" value="3" ${requestScope.editQuestion != null && requestScope.editQuestion.questionType == 3 ? 'checked' : ''}>
                                    <label class="form-check-label" for="type3">Tự luận ngắn</label>
                                </div>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label for="content" class="form-label">Nội dung câu hỏi <span class="text-danger">*</span></label>
                            <textarea class="form-control" id="content" name="content" rows="2" maxlength="500" placeholder="Nhập nội dung câu hỏi (tối đa 500 ký tự)">${requestScope.editQuestion != null ? requestScope.editQuestion.content : ''}</textarea>
                            <small class="text-muted"><span id="charCount">0</span>/500</small>
                        </div>
                        <div class="mb-3">
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" name="required" id="required" value="1" ${requestScope.editQuestion != null && requestScope.editQuestion.required ? 'checked' : ''}>
                                <label class="form-check-label" for="required">Bắt buộc trả lời</label>
                            </div>
                        </div>
                        <div class="mb-3" id="optionsContainer">
                            <label class="form-label">Các đáp án</label>
                            <div id="optionList">
                                <c:choose>
                                    <c:when test="${requestScope.editQuestion != null && !empty requestScope.editQuestion.options}">
                                        <c:forEach var="opt" items="${requestScope.editQuestion.options}" varStatus="optSt">
                                            <div class="option-row input-group mb-2">
                                                <input type="text" class="form-control" name="optionText" placeholder="Đáp án ${optSt.index + 1}" value="${opt.optionText}" maxlength="200">
                                                <button type="button" class="btn btn-outline-danger btn-remove-opt"><i class="bi bi-dash"></i></button>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="option-row input-group mb-2">
                                            <input type="text" class="form-control" name="optionText" placeholder="Đáp án 1" maxlength="200">
                                            <button type="button" class="btn btn-outline-danger btn-remove-opt" style="display:none;"><i class="bi bi-dash"></i></button>
                                        </div>
                                        <div class="option-row input-group mb-2">
                                            <input type="text" class="form-control" name="optionText" placeholder="Đáp án 2" maxlength="200">
                                            <button type="button" class="btn btn-outline-danger btn-remove-opt"><i class="bi bi-dash"></i></button>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <button type="button" class="btn btn-outline-primary btn-sm mt-1" id="addOption"><i class="bi bi-plus"></i> Thêm đáp án</button>
                        </div>
                        <button type="submit" class="btn btn-primary">${requestScope.editQuestion != null ? 'Cập nhật câu hỏi' : 'Thêm câu hỏi'}</button>
                        <c:if test="${requestScope.editQuestion != null}">
                            <a href="${pageContext.request.contextPath}/creatorQuestionController?action=add&surveyId=${requestScope.survey.surveyId}" class="btn btn-outline-secondary">Hủy</a>
                        </c:if>
                    </form>
                </div>
            </div>
        </main>
    </div>
    <jsp:include page="../common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        (function() {
            var typeRadios = document.querySelectorAll('input[name="questionType"]');
            var optionsContainer = document.getElementById('optionsContainer');
            var addBtn = document.getElementById('addOption');
            var optionList = document.getElementById('optionList');
            var contentField = document.getElementById('content');
            var charCount = document.getElementById('charCount');
            var optCount = optionList ? optionList.children.length : 2;

            function updateCharCount() {
                if (contentField && charCount) {
                    charCount.textContent = contentField.value.length;
                }
            }
            if (contentField) {
                contentField.addEventListener('input', updateCharCount);
                updateCharCount();
            }

            function toggleOptions() {
                var type = document.querySelector('input[name="questionType"]:checked');
                if (type) {
                    optionsContainer.style.display = (type.value == '1' || type.value == '2') ? 'block' : 'none';
                }
            }
            typeRadios.forEach(function(r) { r.addEventListener('change', toggleOptions); });
            toggleOptions();

            addBtn.addEventListener('click', function() {
                optCount++;
                var div = document.createElement('div');
                div.className = 'option-row input-group mb-2';
                div.innerHTML = '<input type="text" class="form-control" name="optionText" placeholder="Đáp án ' + optCount + '" maxlength="200">' +
                    '<button type="button" class="btn btn-outline-danger btn-remove-opt"><i class="bi bi-dash"></i></button>';
                optionList.appendChild(div);
                div.querySelector('.btn-remove-opt').addEventListener('click', function() {
                    if (optionList.children.length > 1) div.remove();
                });
            });
            document.querySelectorAll('.btn-remove-opt').forEach(function(btn) {
                btn.addEventListener('click', function() {
                    if (optionList.children.length > 1) this.closest('.option-row').remove();
                });
            });

            document.querySelectorAll('.btn-delete-question').forEach(function(btn) {
                btn.addEventListener('click', function(e) {
                    e.preventDefault();
                    var qid = this.getAttribute('data-question-id');
                    var sid = this.getAttribute('data-survey-id');
                    if (confirm('Bạn có chắc muốn xóa câu hỏi này? Các câu trả lời đã thu thập sẽ bị xóa.')) {
                        window.location.href = '${pageContext.request.contextPath}/creatorQuestionController?action=delete&questionId=' + qid + '&surveyId=' + sid;
                    }
                });
            });

            document.getElementById('questionForm').addEventListener('submit', function(e) {
                var content = document.getElementById('content').value.trim();
                if (!content) {
                    e.preventDefault();
                    alert('Vui lòng nhập nội dung câu hỏi.');
                    document.getElementById('content').focus();
                    return;
                }
                if (content.length > 500) {
                    e.preventDefault();
                    alert('Nội dung câu hỏi không được quá 500 ký tự.');
                    return;
                }
                var type = document.querySelector('input[name="questionType"]:checked').value;
                if (type == '1' || type == '2') {
                    var inputs = document.querySelectorAll('#optionList input[name="optionText"]');
                    var filled = 0;
                    for (var i = 0; i < inputs.length; i++) {
                        if (inputs[i].value.trim()) filled++;
                    }
                    if (filled === 0) {
                        e.preventDefault();
                        alert('Câu hỏi trắc nghiệm cần ít nhất 1 đáp án.');
                        return;
                    }
                }
            });
        })();
    </script>
</body>
</html>
