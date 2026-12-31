package net.microfalx.bootstrap.jdbc.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.microfalx.bootstrap.jdbc.entity.surrogate.NamedAndTimestampedIdentityAware;
import org.hibernate.annotations.NaturalId;

import static net.microfalx.lang.ExceptionUtils.rethrowExceptionAndReturn;

@Entity
@Table(name = "test_entity")
@Getter
@Setter
@ToString
public class TestEntity extends NamedAndTimestampedIdentityAware<Integer> implements Cloneable {

    @NaturalId
    @Column(name = "naturalId", nullable = false)
    private String naturalId;

    public TestEntity copy() {
        try {
            return (TestEntity) clone();
        } catch (CloneNotSupportedException e) {
            return rethrowExceptionAndReturn(e);
        }
    }
}
