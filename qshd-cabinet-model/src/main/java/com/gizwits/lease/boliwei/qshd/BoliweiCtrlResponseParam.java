package com.gizwits.lease.boliwei.qshd;

public class BoliweiCtrlResponseParam {


    public static final String RESULT_BORROW_OK = "borrow_ok";
    public static final String RESULT_BORROW_FAILURE = "borrow_failure";
    public static final String RESULT_REMAND_OK = "remand_ok";
    public static final String RESULT_REMAND_FAILURE = "remand_failure";
    public static final String RESULT_REMAND_EX_OK = "remand_ex_ok";
    public static final String RESULT_REMAND_EX_FAILURE = "remand_ex_failure";
    public static final String RESULT_REMAND_EX_UNCKECK_OK = "remand_ex_uncheck_ok";
    public static final String RESULT_REMAND_EX_UNCKECK_FAILURE = "remand_ex_uncheck_failure";
    public static final String RESULT_PROCESS = "process";


    // 执行结果
    private String result;
    // 执行过程类型
    private String type;
    // 执行过程相关的门编号
    private Integer index;
    // 执行过程相关的电池条码
    private String sn;
    //执行过程中柜子上报当前读取到的电池条码，柜子本地与下发的sn校验使用的
    private String cursn;
    //电池电量的百分比
    private String batSoc;

    private Object errs;  //无电池出来的时候上报--- 有电池出来的时候上报：List<BoliweiCtrlResponseParamErrs>

    public String getResult() {

        return result;
    }

    public void setResult(String result) {

        this.result = result;
    }

    public String getType() {

        return type;
    }

    public void setType(String type) {

        this.type = type;
    }

    public Integer getIndex() {

        return index;
    }

    public void setIndex(Integer index) {

        this.index = index;
    }

    public String getSn() {

        return sn;
    }

    public void setSn(String sn) {

        this.sn = sn;
    }

    public String getCursn() {

        return cursn;
    }

    public void setCursn(String cursn) {

        this.cursn = cursn;
    }

    public String getBatSoc() {

        return batSoc;
    }

    public void setBatSoc(String batSoc) {

        this.batSoc = batSoc;
    }

    public Object getErrs() {

        return errs;
    }

    public void setErrs(Object errs) {

        this.errs = errs;
    }
}