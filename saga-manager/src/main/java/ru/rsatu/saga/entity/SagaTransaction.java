package ru.rsatu.saga.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "saga_transaction")
@Getter
@Setter
public class SagaTransaction extends PanacheEntityBase {

    @Id
    @Column(name = "id")
    @GeneratedValue
    @SequenceGenerator(name = "saga_transaction_seq", allocationSize = 100)
    private Long id;

    @JoinColumn(name = "state_id")
    @OneToOne(fetch = FetchType.EAGER)
    private SagaState state;

    @OneToMany(mappedBy = "transaction", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<SagaOperation> operaionList;
}
