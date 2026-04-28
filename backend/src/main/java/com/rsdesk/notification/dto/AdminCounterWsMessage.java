package com.rsdesk.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminCounterWsMessage {

    private long total;
    private long open;
    private long inProgress;
    private long resolved;
    private long closed;
}
