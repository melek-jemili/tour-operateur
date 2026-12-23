package tn.enit.touroperateur.booking.client;

import tn.enit.touroperateur.booking.entity.Booking;

public interface PaymentClient {
   
    String pay(Booking b, String key);

    
    void cancel(String key);
}
