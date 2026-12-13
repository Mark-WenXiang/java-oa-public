package com.wanho.java175.department.service;

import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.user.pojo.User;

import java.util.List;

public interface DepartmentService {
    List<Department> selectAll();

    Department selectOne(String departmentid);

    Department selectInformation(String departmentid);

    boolean update(Department department);

    boolean delete(Department department);

    boolean insert(Department department);

    List<Department> selectSearch(String sch);

    List<Department> selectUsernameList(String department);

    List<Department> selAddUserList();

    Department selectMyDepartment(String loginUserid);
}
