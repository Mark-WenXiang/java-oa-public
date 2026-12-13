package com.wanho.java175.project.service.impl;

import com.wanho.java175.project.dao.ProjectDao;
import com.wanho.java175.project.dao.impl.ProjectDaoImpl;
import com.wanho.java175.project.pojo.Project;
import com.wanho.java175.project.service.ProjectService;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.PageResult;

import java.util.List;

public class ProjectServiceImpl implements ProjectService {
    private ProjectDao projectDao = new ProjectDaoImpl();

    @Override
    public PageResult<Project> selectPage(String sch, String userid, int pageNo, int pageSize) {
        return projectDao.selectPage(sch, userid, pageNo, pageSize);
    }

    @Override
    public Project selectById(String pid) {
        return projectDao.selectById(pid);
    }

    @Override
    public List<User> selectMembers(String pid) {
        return projectDao.selectMembers(pid);
    }

    @Override
    public String nextProjectId() {
        return projectDao.nextProjectId();
    }

    @Override
    public void create(Project project, List<String> memberIds) {
        projectDao.create(project, memberIds);
    }

    @Override
    public void update(Project project, List<String> memberIds) {
        projectDao.update(project, memberIds);
    }

    @Override
    public void delete(String pid) {
        projectDao.delete(pid);
    }
}
