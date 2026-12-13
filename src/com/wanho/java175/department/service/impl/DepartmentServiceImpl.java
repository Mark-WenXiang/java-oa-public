package com.wanho.java175.department.service.impl;

import com.wanho.java175.department.dao.DepartmentDao;
import com.wanho.java175.department.dao.impl.DepartmentDaoImpl;
import com.wanho.java175.department.service.DepartmentService;
import com.wanho.java175.department.pojo.Department;
import com.wanho.java175.util.CacheUtil;
import com.wanho.java175.util.PageResult;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.DateConverter;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;


public class DepartmentServiceImpl implements DepartmentService {

    private static final String CACHE_DEPARTMENT_ALL = CacheUtil.key("department", "all");
    private static final int CACHE_TTL_SECONDS = 60;

    private DepartmentDao departmentDao = (DepartmentDao) new DepartmentDaoImpl();

    @Override
    public List<Department> selectAll() {
        return CacheUtil.getOrLoadList(CACHE_DEPARTMENT_ALL, Department.class, CACHE_TTL_SECONDS,
                departmentDao::selectAll);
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

        boolean updated = departmentDao.update(department);
        if (updated) {
            CacheUtil.delete(CACHE_DEPARTMENT_ALL);
        }
        return updated;
    }

    @Override
    public boolean delete(Department department) {
        boolean deleted = departmentDao.delete(department);
        if (deleted) {
            CacheUtil.delete(CACHE_DEPARTMENT_ALL);
        }
        return deleted;
    }

    @Override
    public boolean insert(Department department) {

        Date updDate = new Date(new java.util.Date().getTime());

        department.setCreatetime(updDate);

        boolean inserted = departmentDao.insert(department);
        if (inserted) {
            CacheUtil.delete(CACHE_DEPARTMENT_ALL);
        }
        return inserted;
    }

    @Override
    public List<Department> selectSearch(String sch) {
        List<Department> departmentList = departmentDao.selectSearch(sch);

        return departmentList;
    }

    @Override
    public PageResult<Department> selectPage(String sch, int pageNo, int pageSize) {
        return departmentDao.selectPage(sch, pageNo, pageSize);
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
