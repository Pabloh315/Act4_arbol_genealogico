package com.tuempresa.assitenteconductorinteligente.data.models;


public class DrivingEvent {
    public long timestamp;
    public boolean drowsy;
    public double harsh;

    public DrivingEvent(long timestamp, boolean drowsy, double harsh) {
        this.timestamp = timestamp;
        this.drowsy = drowsy;
        this.harsh = harsh;
    }
}
