package com.wanho.java175.department.dao.impl;


import com.wanho.java175.department.dao.DepartmentDao;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;
import com.wanho.java175.util.PageResult;

import java.util.List;


public class DepartmentDaoImpl implements DepartmentDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();

    @Override
    public List<Department> selectAll() {
        String sql = "select departmentid,name,introduce,createtime,updatetime\n" +
                "    from department  where del=0  and departmentid <> 5";
        Object[] paramAy = {};
        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    //回显修改部门
    @Override
    public Department selectOne(String departmentid) {
        String sql = "select departmentid,name,introduce,createtime,updatetime from department where departmentid = ? and del = 0";
        Object[] paramAy = {departmentid};
        return (Department) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);

    }

    //回显修改部门的部门负责人
    @Override
    public List<Department> selectUsernameList(String departmentid) {
        String sql = "select u.userid, u.username,d.name from department d,user u,position p where u.departmentid = d.departmentid and u.positionid = p.positionid and ((u.positionid = 2 and d.departmentid = 5) or (u.departmentid= ? and u.positionid = 2 ) ) order by case when u.departmentid = ? then 0 else u.departmentid end";
        Object[] paramAy = {departmentid,departmentid};

        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    //添加部门经理 回显 List
    @Override
    public List<Department> selAddUserList() {
        String sql = "select u.userid, u.username from department d,user u,position p where u.departmentid = d.departmentid and u.positionid = p.positionid and (u.positionid = 2 and d.departmentid = 5) ";
        Object[] paramAy = {};

        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    @Override
    public Department selectManagerName(String departmentid) {
        String sql = "select u.username from user u ,department d  where u.del=0 and u.positionid=2 and d.departmentid=? and u.departmentid=d.departmentid ";
        Object[] paramAy = {departmentid};

        return (Department) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    @Override
    public Department selectMyDepartment(String loginUserid) {

        String sql = "select departmentid,name,introduce,createtime,updatetime,informationdepartment\n" +
                "from department where departmentid = (select departmentid from user where userid = ?)\n" +
                "                  and del = 0";

        Object[] paramAy = {loginUserid};
        return (Department) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    @Override
    public Department selectInformation(String departmentid) {
        String sql = "select departmentid,name,introduce,createtime,updatetime,informationdepartment from department where departmentid = ? and del = 0";

        Object[] paramAy = {departmentid};
        return (Department) jdbcTemplate.queryObject(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    //搜索框
    @Override
    public List<Department> selectSearch(String sch) {

        String sql = "select departmentid,name,introduce,createtime,updatetime from department where del = 0 and (departmentid like ? or name like ? or introduce like ?)";
        String pattern = "%" + sch + "%";
        Object[] paramAy = {pattern, pattern, pattern};

        return jdbcTemplate.queryList(sql, rs -> MapperUtil.mapper(rs, Department.class), paramAy);
    }

    @Override
    public PageResult<Department> selectPage(String sch, int pageNo, int pageSize) {
        String selectSql = "select departmentid,name,introduce,createtime,updatetime "
                + "from department where del=0 and departmentid <> 5";
        String countSql = "select count(*) from department where del=0 and departmentid <> 5";
        Object[] params = new Object[0];
        if (sch != null && !sch.trim().isEmpty()) {
            String pattern = "%" + sch.trim() + "%";
            String filter = " and (departmentid like ? or name like ? or introduce like ?)";
            selectSql += filter;
            countSql += filter;
            params = new Object[]{pattern, pattern, pattern};
        }
        return jdbcTemplate.queryPage(selectSql + " order by departmentid", countSql,
                rs -> MapperUtil.mapper(rs, Department.class), pageNo, pageSize, params);
    }

    //删除部门
    @Override
    public boolean delete(Department department) {
        String sql = "update  department set del=1 where departmentid=?";
        Object[] paramAy = {department.getDepartmentid()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    //添加部门信息
    @Override
    public boolean insert(Department department) {
        String sql = "insert into department (departmentid,name,introduce,createtime,updatetime,informationdepartment) values(?,?,?,?,?,?)";
        Object[] paramAy = {department.getDepartmentid(),department.getName(),department.getIntroduce(),department.getCreatetime(),department.getCreatetime(),department.getInformationdepartment()} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public boolean update(Department department) {
        String sql = "update  department set name=?,introduce=?,updatetime=? where departmentid=?";
        Object[] paramAy = {department.getName(), department.getIntroduce(), department.getUpdatetime(), department.getDepartmentid()};
        return jdbcTemplate.update(sql, paramAy);
    }
//更改原部门经理 和现部门经理depid

}
