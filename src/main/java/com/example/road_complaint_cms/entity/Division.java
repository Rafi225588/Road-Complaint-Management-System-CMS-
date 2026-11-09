
package com.example.road_complaint_cms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "division")
@Getter
@Setter
@NoArgsConstructor
public class Division {

    @Id
    private Long id;

    @Column(name = "legacy_id", nullable = false, unique = true)
    private Long legacyId;

    @Column(name = "div_geo", nullable = false, unique = true, length = 10)
    private String divGeo;

    @Column(name = "div_name", nullable = false, length = 100)
    private String divName;

    @Column(name = "div_bn_name", nullable = false, length = 100)
    private String divBnName;

    @Column(name = "lsg_id", length = 20)
    private String lsgId;
}
