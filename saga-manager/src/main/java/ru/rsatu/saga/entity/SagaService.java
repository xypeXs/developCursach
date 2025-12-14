package ru.rsatu.saga.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "saga_service")
@Immutable
@Getter
public class SagaService extends PanacheEntityBase {

    @Id
    @Column(name = "id")
    public Long id;

    @Column(name = "sys_name")
    private String sysName;

    @Column(name = "name")
    private String name;
}
