package com.wanho.java175.project.service;

import com.wanho.java175.project.pojo.Project;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.PageResult;

import java.util.List;

public interface ProjectService {
    PageResult<Project> selectPage(String sch, String userid, int pageNo, int pageSize);

    Project selectById(String pid);

    List<User> selectMembers(String pid);

    String nextProjectId();

    void create(Project project, List<String> memberIds);

    void update(Project project, List<String> memberIds);

    void delete(String pid);
}
