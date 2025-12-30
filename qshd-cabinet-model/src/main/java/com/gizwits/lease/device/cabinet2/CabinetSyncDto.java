package com.gizwits.lease.device.cabinet2;

import java.io.Serializable;

/**
 * 下发给柜子，需要柜子同步业务后台utc和pin码
 */
public class CabinetSyncDto implements Serializable {

    private static final long serialVersionUID = -3222762985638869111L;

    private boolean syncUtc;
    private boolean syncPin;
    private boolean syncCabinetPassword;
    private boolean ack_enable;

    public boolean isSyncUtc() {

        return syncUtc;
    }

    public void setSyncUtc(boolean syncUtc) {

        this.syncUtc = syncUtc;
    }

    public boolean isSyncPin() {

        return syncPin;
    }

    public void setSyncPin(boolean syncPin) {

        this.syncPin = syncPin;
    }

    public boolean isSyncCabinetPassword() {

        return syncCabinetPassword;
    }

    public void setSyncCabinetPassword(boolean syncCabinetPassword) {

        this.syncCabinetPassword = syncCabinetPassword;
    }

    public boolean isAck_enable() {

        return ack_enable;
    }

    public void setAck_enable(boolean ack_enable) {

        this.ack_enable = ack_enable;
    }
}
