package org.auth.auth_backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@ToString
@Entity
@Table(name="roles", indexes = {
    @Index(name = "idx_role_name", columnList = "name",unique = true)
})
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class Role extends BaseModel {
    @Column(nullable = false)
    private String name;

}
