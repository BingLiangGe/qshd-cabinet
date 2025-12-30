package com.gizwits.lease.vo;

import com.gizwits.lease.model.CurrentClient;
import com.gizwits.lease.model.HistoryClient;

import java.util.List;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-06-09 10:23:17
 */
public class ClientVO {

    private Integer currentClientCount;

    private List<CurrentClient> currentClients;

    private Integer historyClientCount;

    private List<HistoryClient> historyClients;

    public Integer getCurrentClientCount() {

        return currentClientCount;
    }

    public void setCurrentClientCount(Integer currentClientCount) {

        this.currentClientCount = currentClientCount;
    }

    public List<CurrentClient> getCurrentClients() {

        return currentClients;
    }

    public void setCurrentClients(List<CurrentClient> currentClients) {

        this.currentClients = currentClients;
    }

    public Integer getHistoryClientCount() {

        return historyClientCount;
    }

    public void setHistoryClientCount(Integer historyClientCount) {

        this.historyClientCount = historyClientCount;
    }

    public List<HistoryClient> getHistoryClients() {

        return historyClients;
    }

    public void setHistoryClients(List<HistoryClient> historyClients) {

        this.historyClients = historyClients;
    }
}
