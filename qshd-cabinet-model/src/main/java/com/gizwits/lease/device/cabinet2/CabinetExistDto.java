package com.gizwits.lease.device.cabinet2;

import java.io.Serializable;

public class CabinetExistDto implements Serializable {

    private static final long serialVersionUID = -7645830129664678984L;

    /**
     * 柜子是否被导入到后台环境（在运营管理后台柜子上线的时候需要通过backend ：设备管理-->换电柜列表导入）
     */
    private boolean exist_backend;

    private boolean show_in_client;

    public boolean isExist_backend() {

        return exist_backend;
    }

    public void setExist_backend(boolean exist_backend) {

        this.exist_backend = exist_backend;
    }

    public boolean isShow_in_client() {

        return show_in_client;
    }

    public void setShow_in_client(boolean show_in_client) {

        this.show_in_client = show_in_client;
    }
}
