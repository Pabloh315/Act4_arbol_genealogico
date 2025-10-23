package com.tuempresa.assitenteconductorinteligente.data;


import com.tuempresa.assitenteconductorinteligente.data.models.DrivingEvent;

import java.util.LinkedList;
import java.util.Queue;

public class TelemetryRepository {
    private static final Queue<DrivingEvent> queue = new LinkedList<>();

    public static void add(DrivingEvent e) {
        queue.add(e);
    }

    public static DrivingEvent poll() {
        return queue.poll();
    }

    public static boolean isEmpty() {
        return queue.isEmpty();
    }
}

