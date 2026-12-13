package com.wanho.java175.project.controller;

import com.wanho.java175.login.pojo.Login;
import com.wanho.java175.project.pojo.Project;
import com.wanho.java175.project.service.ProjectService;
import com.wanho.java175.project.service.impl.ProjectServiceImpl;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.user.service.UserService;
import com.wanho.java175.user.service.impl.UserServiceImpl;
import com.wanho.java175.util.AppException;
import com.wanho.java175.util.PageResult;
import com.wanho.java175.util.ValidationUtils;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/project.do")
@Slf4j
public class ProjectController extends HttpServlet {
    private ProjectService projectService = new ProjectServiceImpl();
    private UserService userService = new UserServiceImpl();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        this.doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String method = request.getParameter("method");
        if (method == null || method.trim().isEmpty()) {
            method = "list";
        }
        try {
            Method declaredMethod = getClass().getDeclaredMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            declaredMethod.invoke(this, request, response);
        } catch (NoSuchMethodException e) {
            response.sendError(404, "请求的方法不存在");
        } catch (IllegalAccessException e) {
            response.sendError(403, "方法访问受限");
        } catch (InvocationTargetException e) {
            log.error("项目操作异常", e.getCause());
            response.sendError(500, "项目操作异常");
        }
    }

    protected void list(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showProjectPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"),
                null, "all-projects.jsp", "list");
    }

    protected void myList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userid = currentUserid(request);
        if (userid == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }
        showProjectPage(request, response, request.getParameter("sch"), request.getParameter("pageNo"),
                userid, "my-projects.jsp", "myList");
    }

    protected void toAddView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireManager(request, response)) {
            return;
        }
        loadFormData(request);
        request.setAttribute("nextPid", projectService.nextProjectId());
        request.getRequestDispatcher("/add-project.jsp").forward(request, response);
    }

    protected void add(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireManager(request, response)) {
            return;
        }
        String pid = null;
        try {
            pid = projectService.nextProjectId();
            Project project = buildProject(request);
            project.setPid(pid);
            List<String> members = parseMembers(request.getParameterValues("members"), currentUserid(request));
            projectService.create(project, members);
            response.sendRedirect(request.getContextPath() + "/project.do?method=detail&pid="
                    + URLEncoder.encode(pid, "UTF-8"));
        } catch (AppException e) {
            showAddError(request, response, pid, e.getMessage());
        } catch (Exception e) {
            log.error("创建项目失败", e);
            showAddError(request, response, pid, "创建项目失败，请稍后重试");
        }
    }

    protected void detail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Project project = projectService.selectById(ValidationUtils.requireText(request.getParameter("pid"), "项目编号"));
        if (project == null) {
            response.sendError(404, "项目不存在或已删除");
            return;
        }
        request.setAttribute("project", project);
        request.setAttribute("members", projectService.selectMembers(project.getPid()));
        request.getRequestDispatcher("/project-detail.jsp").forward(request, response);
    }

    protected void updateView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireManager(request, response)) {
            return;
        }
        Project project = projectService.selectById(ValidationUtils.requireText(request.getParameter("pid"), "项目编号"));
        if (project == null) {
            response.sendError(404, "项目不存在或已删除");
            return;
        }
        List<User> members = projectService.selectMembers(project.getPid());
        Map<String, Boolean> selected = new HashMap<>();
        for (User member : members) {
            selected.put(member.getUserid(), true);
        }
        request.setAttribute("project", project);
        request.setAttribute("memberSelected", selected);
        loadFormData(request);
        request.getRequestDispatcher("/update-project.jsp").forward(request, response);
    }

    protected void update(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireManager(request, response)) {
            return;
        }
        try {
            Project project = buildProject(request);
            String pid = ValidationUtils.requireText(request.getParameter("pid"), "项目编号");
            project.setPid(pid);
            List<String> members = parseMembers(request.getParameterValues("members"), currentUserid(request));
            projectService.update(project, members);
            response.sendRedirect(request.getContextPath() + "/project.do?method=detail&pid="
                    + URLEncoder.encode(pid, "UTF-8"));
        } catch (AppException e) {
            request.setAttribute("errorMessage", e.getMessage());
            Project project = projectService.selectById(ValidationUtils.trimToEmpty(request.getParameter("pid")));
            request.setAttribute("project", project);
            loadFormData(request);
            request.getRequestDispatcher("/update-project.jsp").forward(request, response);
        }
    }

    protected void delete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireManager(request, response)) {
            return;
        }
        projectService.delete(ValidationUtils.requireText(request.getParameter("pid"), "项目编号"));
        response.sendRedirect(request.getContextPath() + "/project.do?method=list");
    }

    private void showProjectPage(HttpServletRequest request, HttpServletResponse response,
                                 String schParam, String pageNoParam, String userid,
                                 String jsp, String method) throws ServletException, IOException {
        String sch = schParam == null ? "" : schParam.trim();
        int pageNo = parseInt(pageNoParam, 1);
        PageResult<Project> page = projectService.selectPage(sch, userid, pageNo, 8);

        String baseUrl = request.getContextPath() + "/project.do?method=" + method;
        if (!sch.isEmpty()) {
            baseUrl += "&sch=" + URLEncoder.encode(sch, "UTF-8");
        }
        request.setAttribute("page", page);
        request.setAttribute("sch", sch);
        request.setAttribute("pageBaseUrl", baseUrl);
        request.getRequestDispatcher("/" + jsp).forward(request, response);
    }

    private Project buildProject(HttpServletRequest request) {
        Project project = new Project();
        project.setPname(ValidationUtils.requireText(request.getParameter("pname"), "项目名称"));
        project.setCont(ValidationUtils.maxLength(request.getParameter("cont"), 255, "项目简介"));
        project.setRate(String.valueOf(parseRate(request.getParameter("rate"))));
        project.setBonus(parseBonus(request.getParameter("bonus")));
        project.setState(parseState(request.getParameter("state")));
        return project;
    }

    private List<String> parseMembers(String[] values, String currentUserid) {
        Set<String> members = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.trim().isEmpty()) {
                    members.add(value.trim());
                }
            }
        }
        if (currentUserid != null) {
            members.add(currentUserid);
        }
        return new ArrayList<>(members);
    }

    private void loadFormData(HttpServletRequest request) {
        request.setAttribute("userList", userService.selectAll());
    }

    private void showAddError(HttpServletRequest request, HttpServletResponse response,
                              String pid, String message) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.setAttribute("nextPid", pid == null ? projectService.nextProjectId() : pid);
        loadFormData(request);
        request.getRequestDispatcher("/add-project.jsp").forward(request, response);
    }

    private boolean requireManager(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String positionId = (String) request.getSession().getAttribute("MyPositionID");
        if ("1".equals(positionId) || "2".equals(positionId) || "3".equals(positionId)) {
            return true;
        }
        response.sendError(403, "无权管理项目");
        return false;
    }

    private String currentUserid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Login login = (Login) session.getAttribute("login");
        return login == null ? null : login.getUserid();
    }

    private int parseRate(String value) {
        int rate = parseInt(value, 0);
        return Math.max(0, Math.min(100, rate));
    }

    private int parseBonus(String value) {
        return Math.max(0, parseInt(value, 0));
    }

    private String parseState(String value) {
        if ("1".equals(value) || "2".equals(value)) {
            return value;
        }
        return "0";
    }

    private int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
