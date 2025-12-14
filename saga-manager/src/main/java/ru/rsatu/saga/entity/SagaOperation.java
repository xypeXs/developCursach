package ru.rsatu.saga.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "saga_operation")
@Getter
@Setter
public class SagaOperation extends PanacheEntityBase {

    @Id
    @Column(name = "id")
    @GeneratedValue
    @SequenceGenerator(name = "saga_operation_seq", allocationSize = 100)
    private Long id;

    @JoinColumn(name = "state_id")
    @OneToOne(fetch = FetchType.EAGER)
    private SagaState state;

    @Column(name = "external_id")
    private String externalId;

    @JoinColumn(name = "service_id")
    @OneToOne(fetch = FetchType.EAGER)
    private SagaService service;

    @Column(name = "parent_id")
    private Long previousOperationId;

    @JoinColumn(name = "transaction_id")
    @ManyToOne(fetch = FetchType.EAGER)
    private SagaTransaction transaction;
}
