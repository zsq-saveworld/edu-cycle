package com.ecadmin.market.vo;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class Result {
    private Integer code;
    private String message;
    private Map<String, Object> data = new HashMap<>();

    public static Result ok(String msg) {
        Result result = new Result();
        result.code = 200;
        result.message = msg;
        return result;
    }

    public static Result ok() {
        return ok("操作成功");
    }

    public static Result error(Integer code, String msg) {
        Result result = new Result();
        result.code = code;
        result.message = msg;
        return result;
    }

    public Result data(String key, Object value) {
        this.data.put(key, value);
        return this;
    }
}