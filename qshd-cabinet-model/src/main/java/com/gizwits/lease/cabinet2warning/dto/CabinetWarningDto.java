package com.gizwits.lease.cabinet2warning.dto;

public class CabinetWarningDto {

    private Integer warning_type;

    private String warning_value;

    private String cabinet_mac;

    public Integer getWarning_type() {

        return warning_type;
    }

    public void setWarning_type(Integer warning_type) {

        this.warning_type = warning_type;
    }

    public String getWarning_value() {

        return warning_value;
    }

    public void setWarning_value(String warning_value) {

        this.warning_value = warning_value;
    }

    public String getCabinet_mac() {

        return cabinet_mac;
    }

    public void setCabinet_mac(String cabinet_mac) {

        this.cabinet_mac = cabinet_mac;
    }
}
