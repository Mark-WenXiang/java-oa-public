package com.wanho.java175.project.dao.impl;

import com.wanho.java175.project.dao.ProjectDao;
import com.wanho.java175.project.pojo.Project;
import com.wanho.java175.user.pojo.User;
import com.wanho.java175.util.AppException;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.PageResult;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ProjectDaoImpl implements ProjectDao {
    private static final String BASE_SELECT = "select p.pid,p.pname,p.cont,p.rate,p.bonus,p.createtime,p.updatetime,p.state,p.del,"
            + "(select group_concat(u.username order by u.username separator '、') "
            + " from user_project up,user u where up.pid=p.pid and up.userid=u.userid and u.del=0) memberNames "
            + "from project p where p.del=0";
    private static final String BASE_COUNT = "select count(*) from project p where p.del=0";

    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public PageResult<Project> selectPage(String sch, String userid, int pageNo, int pageSize) {
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();
        if (sch != null && !sch.trim().isEmpty()) {
            String pattern = "%" + sch.trim() + "%";
            where.append(" and (p.pname like ? or p.cont like ? or p.pid like ?)");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (userid != null && !userid.trim().isEmpty()) {
            where.append(" and exists (select 1 from user_project up2 where up2.pid=p.pid and up2.userid=?)");
            params.add(userid.trim());
        }
        return jdbcTemplate.queryPage(BASE_SELECT + where + " order by p.createtime desc,p.pid",
                BASE_COUNT + where, rs -> MapperUtil.mapper(rs, Project.class),
                pageNo, pageSize, params.toArray());
    }

    @Override
    public Project selectById(String pid) {
        String sql = BASE_SELECT + " and p.pid=?";
        return (Project) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Project.class), pid);
    }

    @Override
    public List<User> selectMembers(String pid) {
        String sql = "select u.userid,u.username,u.departmentid,u.positionid,"
                + "d.name departmentname,p.name positionname "
                + "from user_project up,user u,department d,position p "
                + "where up.pid=? and up.userid=u.userid "
                + "and u.departmentid=d.departmentid and u.positionid=p.positionid and u.del=0 "
                + "order by u.username";
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, User.class), pid);
    }

    @Override
    public String nextProjectId() {
        int max = jdbcTemplate.queryInt(
                "select ifnull(max(cast(substring(pid,2) as unsigned)),0) from project where pid regexp '^P[0-9]+$'");
        return String.format("P%03d", max + 1);
    }

    @Override
    public void create(Project project, List<String> memberIds) {
        jdbcTemplate.executeInTransaction(() -> {
            String sql = "insert into project (pid,pname,cont,rate,bonus,createtime,updatetime,state,del) "
                    + "values (?,?,?,?,?,now(),now(),?,'0')";
            if (!jdbcTemplate.update(sql, project.getPid(), project.getPname(), project.getCont(),
                    project.getRate(), project.getBonus(), project.getState())) {
                throw new AppException(500, "创建项目失败");
            }
            addMembers(project.getPid(), memberIds);
            return null;
        });
    }

    @Override
    public void update(Project project, List<String> memberIds) {
        jdbcTemplate.executeInTransaction(() -> {
            String sql = "update project set pname=?,cont=?,rate=?,bonus=?,state=?,updatetime=now() "
                    + "where pid=? and del=0";
            if (!jdbcTemplate.update(sql, project.getPname(), project.getCont(), project.getRate(),
                    project.getBonus(), project.getState(), project.getPid())) {
                throw new AppException(404, "项目不存在或已删除");
            }
            jdbcTemplate.update("delete from user_project where pid=?", project.getPid());
            addMembers(project.getPid(), memberIds);
            return null;
        });
    }

    @Override
    public void delete(String pid) {
        boolean deleted = jdbcTemplate.update("update project set del=1,updatetime=now() where pid=? and del=0", pid);
        if (!deleted) {
            throw new AppException(404, "项目不存在或已删除");
        }
    }

    private void addMembers(String pid, List<String> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return;
        }
        Set<String> unique = new LinkedHashSet<>(memberIds);
        for (String userid : unique) {
            if (userid != null && !userid.trim().isEmpty()) {
                jdbcTemplate.update("insert ignore into user_project (userid,pid) values (?,?)", userid.trim(), pid);
            }
        }
    }
}
