<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Điền khảo sát - ${requestScope.survey.title}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">
    <jsp:include page="common/header.jsp"/>
    <main class="flex-grow-1">
        <div class="container mt-4 mb-4">
            <div class="card">
                <div class="card-body">
                    <h4 class="card-title">${requestScope.survey.title}</h4>
                    <p class="text-muted small">${requestScope.survey.creatorName != null ? 'Bởi: ' : ''}${requestScope.survey.creatorName}</p>

                    <form action="${pageContext.request.contextPath}/surveyFillController" method="post" id="surveyForm">
                        <input type="hidden" name="surveyId" value="${requestScope.survey.surveyId}">
                        <c:forEach var="q" items="${requestScope.questions}" varStatus="st">
                            <div class="mb-4 p-3 border rounded">
                                <label class="form-label fw-bold">
                                    Câu ${st.index + 1}: ${q.content}
                                    <c:if test="${q.required}"><span class="text-danger">*</span></c:if>
                                </label>
                                <c:choose>
                                    <c:when test="${q.questionType == 1}">
                                        <div class="ms-3">
                                            <c:forEach var="opt" items="${q.options}">
                                                <div class="form-check">
                                                    <input class="form-check-input" type="radio" name="q_${q.questionId}" id="q${q.questionId}_${opt.optionId}" value="${opt.optionId}" ${q.required ? 'required' : ''}>
                                                    <label class="form-check-label" for="q${q.questionId}_${opt.optionId}">${opt.optionText}</label>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:when test="${q.questionType == 2}">
                                        <div class="ms-3">
                                            <c:forEach var="opt" items="${q.options}">
                                                <div class="form-check">
                                                    <input class="form-check-input" type="checkbox" name="q_${q.questionId}" id="q${q.questionId}_${opt.optionId}" value="${opt.optionId}">
                                                    <label class="form-check-label" for="q${q.questionId}_${opt.optionId}">${opt.optionText}</label>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <textarea class="form-control" name="q_${q.questionId}" rows="3" placeholder="Nhập câu trả lời..." ${q.required ? 'required' : ''}></textarea>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </c:forEach>
                        <div class="d-flex gap-2">
                            <button type="submit" class="btn btn-primary">Gửi khảo sát</button>
                            <a href="${pageContext.request.contextPath}/surveyDetailController?id=${requestScope.survey.surveyId}&from=${param.from != null ? param.from : 'list'}" class="btn btn-outline-secondary">Hủy</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </main>
    <jsp:include page="common/footer.jsp"/>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
