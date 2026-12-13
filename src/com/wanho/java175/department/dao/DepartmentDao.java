package com.wanho.java175.department.dao;

import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.util.PageResult;

import java.util.List;

public interface DepartmentDao {
    List<Department> selectAll();

    Department selectOne(String departmentid);

    Department selectInformation(String departmentid);

    boolean update(Department department);

    boolean delete(Department department);

    boolean insert(Department department);

    List<Department> selectSearch(String sch);

    PageResult<Department> selectPage(String sch, int pageNo, int pageSize);

    List<Department> selectUsernameList(String departmentid);

    List<Department> selAddUserList();


    Department selectManagerName(String departmentid);

    Department selectMyDepartment(String loginUserid);
}
