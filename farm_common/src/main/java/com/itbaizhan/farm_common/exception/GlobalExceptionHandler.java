package com.itbaizhan.farm_common.exception;

import com.itbaizhan.farm_common.result.BaseResult;

import com.itbaizhan.farm_common.result.CodeEnum;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.nio.file.AccessDeniedException;

/*
统一异常处理器
 */
@RestControllerAdvice//返回json数据
public class GlobalExceptionHandler {
    //系统异常
    @ExceptionHandler(Exception.class)
    public BaseResult defaultExceptionHandle(HttpServletRequest req, HttpServletResponse resp, Exception e){
        e.printStackTrace();
        return BaseResult.error(CodeEnum.SYSTEM_ERROR,e.getMessage());
    }



    //处理业务异常
    @ExceptionHandler(BusException.class)
    public BaseResult defaultExceptionHandle(BusException e){

        return BaseResult.error(e.getCodeEnum());
    }
    // 处理权限不足异常，捕捉到异常后再次抛出，交给AccessDeniedHandler处理
    @ExceptionHandler(AccessDeniedException.class)
    public void defaultExceptionHandler(AccessDeniedException e) throws AccessDeniedException {
        throw e;
    }
}
