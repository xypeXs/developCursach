package ru.rsatu.model.kafka;

public class KafkaConstant {
    public static class Topic {
        public static final String DELIVERY_REQUEST = "delivery_request";
        public static final String DELIVERY_RESPONSE = "delivery_response";
        public static final String OFFER_NOTIFICATION = "offer_notification";
        public static final String OFFER_NOTIFICATION_ROLLBACK = "offer_notification_rollback";
    }
}
