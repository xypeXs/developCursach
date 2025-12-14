package ru.rsatu.model.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfferNotificationRecord {

    private Long offerId;
    private Long goodId;
    private BigDecimal price;
}
