package com.wallet.notification_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WalletTransactionEvent {
    public Type type;
    public String email;
    public String fullName;
    public BigDecimal amount;

    public enum Type {
        SENT,
        RECEIVED
    }
}
