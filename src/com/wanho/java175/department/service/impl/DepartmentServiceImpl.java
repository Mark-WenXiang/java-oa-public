package com.wanho.java175.department.service.impl;

import com.wanho.java175.department.dao.DepartmentDao;
import com.wanho.java175.department.dao.impl.DepartmentDaoImpl;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.pojo.Department;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.DateConverter;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;


public class DepartmentServiceImpl implements DepartmentService {

    private DepartmentDao departmentDao = (DepartmentDao) new DepartmentDaoImpl();

    @Override
    public List<Department> selectAll() {
        return departmentDao.selectAll();
    }

    @Override
    public Department selectOne(String departmentid) {
        return departmentDao.selectOne(departmentid);
    }

    @Override
    public Department selectInformation(String departmentid) {

        Department department = departmentDao.selectInformation(departmentid);

        Department manager =  departmentDao.selectManagerName(departmentid);




        if(manager==null){

            department.setUsername("该部门暂无经理");

        }else{

            String managerName = manager.getUsername();

            department.setUsername(managerName);

        }

        return department;

    }

    @Override
    public boolean update(Department department) {

        Date nowDate = new Date(new java.util.Date().getTime());

        department.setUpdatetime(nowDate);



        return departmentDao.update(department);
    }

    @Override
    public boolean delete(Department department) {
        return departmentDao.delete(department);    }

    @Override
    public boolean insert(Department department) {

        Date updDate = new Date(new java.util.Date().getTime());

        department.setCreatetime(updDate);

        return departmentDao.insert(department);
    }

    @Override
    public List<Department> selectSearch(String sch) {
        List<Department> departmentList = departmentDao.selectSearch(sch);

        return departmentList;
    }

    @Override
    public List<Department> selectUsernameList(String departmentid) {
        return departmentDao.selectUsernameList(departmentid);
    }

    @Override
    public List<Department> selAddUserList() {
        return departmentDao.selAddUserList();
    }

    @Override
    public Department selectMyDepartment(String loginUserid) {
        return departmentDao.selectMyDepartment(loginUserid);
    }


}
