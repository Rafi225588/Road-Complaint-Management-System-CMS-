
package com.example.road_complaint_cms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "district")
@Getter
@Setter
@NoArgsConstructor
public class District {

    @Id
    private Long id;

    @Column(name = "legacy_id", nullable = false, unique = true)
    private Long legacyId;

    @Column(name = "dist_geo", nullable = false, length = 10)
    private String distGeo;

    @Column(name = "district_name", nullable = false, length = 120)
    private String districtName;

    @Column(name = "district_bangla_name", nullable = false, length = 120)
    private String districtBanglaName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "division_id", nullable = false)
    private Division division;

    @Column(name = "div_geo", length = 10)
    private String divGeo;

    @Column(name = "lsg_id", length = 20)
    private String lsgId;
}
