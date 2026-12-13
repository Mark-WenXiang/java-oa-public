<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty page}">
    <div class="oa-pagination">
        <div class="oa-pagination-summary">
            共 <strong>${page.total}</strong> 条 · 第 ${page.pageNo}/${page.totalPages} 页
        </div>
        <c:if test="${page.totalPages > 1}">
            <ul class="pagination">
                <li class="${page.hasPrev ? '' : 'disabled'}">
                    <c:choose>
                        <c:when test="${page.hasPrev}">
                            <a href="${pageBaseUrl}&pageNo=${page.pageNo - 1}" aria-label="上一页">上一页</a>
                        </c:when>
                        <c:otherwise><span>上一页</span></c:otherwise>
                    </c:choose>
                </li>
                <c:set var="startPage" value="${page.pageNo - 2 > 0 ? page.pageNo - 2 : 1}"/>
                <c:set var="endPage" value="${startPage + 4 < page.totalPages ? startPage + 4 : page.totalPages}"/>
                <c:forEach begin="${startPage}" end="${endPage}" var="p">
                    <li class="${p == page.pageNo ? 'active' : ''}">
                        <c:choose>
                            <c:when test="${p == page.pageNo}"><span>${p}</span></c:when>
                            <c:otherwise><a href="${pageBaseUrl}&pageNo=${p}">${p}</a></c:otherwise>
                        </c:choose>
                    </li>
                </c:forEach>
                <li class="${page.hasNext ? '' : 'disabled'}">
                    <c:choose>
                        <c:when test="${page.hasNext}">
                            <a href="${pageBaseUrl}&pageNo=${page.pageNo + 1}" aria-label="下一页">下一页</a>
                        </c:when>
                        <c:otherwise><span>下一页</span></c:otherwise>
                    </c:choose>
                </li>
            </ul>
        </c:if>
    </div>
</c:if>
