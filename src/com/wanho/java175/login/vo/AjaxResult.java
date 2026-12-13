package com.wanho.java175.login.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 封装 ajax 响应结果   保证 结构固定 内容多变
 * @program: day18-02-ajax
 * @description:
 * @author: ChaoFei.Zhang
 * @version: 1.0
 * @create: 2022-10-14 10:34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AjaxResult {
    /**响应状态码 */
    private Integer status ;
    /**响应消息*/
    private String msg ;
    /**响应数据   主要是查询接口返回的数据*/
    private Object data ;

    /**
     * 新增 修改 删除  只有状态 没有数据
     * @param status
     * @param msg
     */
    public AjaxResult(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }


}
