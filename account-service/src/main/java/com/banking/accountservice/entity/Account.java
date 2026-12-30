package com.banking.accountservice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts", schema = "banking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "account_id_generator")
    @SequenceGenerator(
            name = "account_id_generator",
            sequenceName = "account_id_seq",
            schema = "banking",
            allocationSize = 1
    )
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, name = "account_number")
    private String accountNumber;

    @Column(nullable = false, name = "account_holder_name")
    private String accountHolderName;

    @Column(nullable = false, name = "account_holder_username")
    private String accountHolderUsername;

    @Column(nullable = false, name = "account_holder_id")
    private String accountHolderId;

    @Column(nullable = false, unique = true, name = "account_holder_email")
    private String accountHolderEmail;

    @Column(nullable = false, name = "account_holder_phone_number")
    private String accountHolderPhoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "account_type")
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "account_status")
    private AccountStatus accountStatus;

    @Column(nullable = false, precision = 15, scale = 2, name = "account_balance")
    private BigDecimal accountBalance;

    @Column(nullable = false, precision = 15, scale = 2, name = "daily_transaction_limit")
    private BigDecimal dailyTransactionLimit;
}
