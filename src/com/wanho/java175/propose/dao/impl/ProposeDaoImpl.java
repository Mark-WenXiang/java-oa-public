package com.wanho.java175.propose.dao.impl;

import com.wanho.java175.propose.pojo.Propose;
import com.wanho.java175.propose.dao.ProposeDao;
import com.wanho.java175.util.JDBCTemplate;
import com.wanho.java175.util.MapperUtil;

import java.util.List;

/**
 * @author: 杨光
 */
public class ProposeDaoImpl implements ProposeDao {
    private JDBCTemplate jdbcTemplate = new JDBCTemplate();
    @Override
    public List<Propose> selectAll() {
        String sql = "select p.proposeid,p.setuserid,p.title,p.cont,\n" +
                "       p.states,p.createtime,user.username,d.name departmentname\n" +
                "from propose p,user,department d\n" +
                "where\n" +
                "   p.setuserid = user.userid\n" +
                "  and user.departmentid = d.departmentid order by createtime desc " ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Propose.class),paramAy);
    }

    @Override
    public List<Propose> selectNoStates(String auditStates,String loginUserid) {
        String sql = "select p.proposeid,p.setuserid,p.title,p.cont,\n" +
                "       p.states,p.createtime,user.username,d.name departmentname\n" +
                "from propose p,user,department d\n" +
                "where (p.states=? and p.getuserid=?)\n" +
                "  and  p.setuserid = user.userid\n" +
                "  and user.departmentid = d.departmentid order by createtime desc" ;
        Object[] paramAy = {auditStates,loginUserid} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Propose.class),paramAy);
    }

    @Override
    public boolean updateStates(String states,int proposeid) {
        String sql = "update propose set states = ? where proposeid = ?" ;
        Object[] paramAy = {states,proposeid} ;
        return jdbcTemplate.update(sql,paramAy);
    }

    @Override
    public List<Propose> selectManager() {
        String sql = "select u.userid,u.username,p.name positionname,d.name departmentname\n" +
                "from user u,department d,position p\n" +
                "where u.positionid<=2 and u.departmentid = d.departmentid\n" +
                "and u.positionid = p.positionid and u.del = 0 and d.del = 0" ;
        Object[] paramAy = {} ;
        return jdbcTemplate.queryList(sql,rs-> MapperUtil.mapper(rs, Propose.class),paramAy);
    }

    @Override
    public boolean addpropose(Propose propose) {
        String sql = "insert into propose (setuserid,getuserid,title,cont,states,createtime) values (?,?,?,?,'0',?) ";
        Object[] paramAy = {propose.getSetuserid(),propose.getGetuserid(),propose.getTitle(),propose.getCont(),propose.getCreatetime()} ;
        return jdbcTemplate.update(sql,paramAy);
    }
}
