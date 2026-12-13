package com.wanho.java175.department.dao;

import com.wanho.java175.department.pojo.Department;

import java.util.List;

public interface DepartmentDao {
    List<Department> selectAll();

    Department selectOne(String departmentid);

    Department selectInformation(String departmentid);

    boolean update(Department department);

    boolean delete(Department department);

    boolean insert(Department department);

    List<Department> selectSearch(String sch);

    List<Department> selectUsernameList(String departmentid);

    List<Department> selAddUserList();


    Department selectManagerName(String departmentid);

    Department selectMyDepartment(String loginUserid);
}
