package com.murmur.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
    private boolean flag;
    private String  msg;
    private Object data;

    //添加、修改、删除成功，调用的方法，因为不需要携带数据会前端
    public static Result success(String msg){
        return new Result(true,msg,null);
    }
    //查询成功，调用的方法
    public static Result success(String msg,Object data){
        return new Result(true,msg,data);
    }
    //添加、修改、删除、查询失败，调用的方法，不需要携带数据
    public static Result error(String msg){
        return new Result(false,msg,null);
    }


}
