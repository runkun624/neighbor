package com.deeplove.neighborhelp.order.service.api.model;

import lombok.Data;

@Data
public class OrderStatusStats {
    private int published;

    private int canceled;

    private int accepted;

    private int started;

    private int ended;

    private int finished;
}
