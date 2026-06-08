package com.busticketing.notificationservice.service;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

    @Value("${notifications.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${twilio.phone-number:}")
    private String fromPhoneNumber;

    public void sendSms(String to, String messageText) {
        if (!smsEnabled) {
            System.out.println("SMS disabled. Would send to " + to + ": " + messageText);
            return;
        }

        if (to == null || to.isBlank()) {
            return;
        }

        if (fromPhoneNumber == null || fromPhoneNumber.isBlank()) {
            System.out.println("SMS skipped. Twilio phone number is missing.");
            return;
        }

        Message.creator(
                new PhoneNumber(to),
                new PhoneNumber(fromPhoneNumber),
                messageText
        ).create();
    }
}