
package com.example.road_complaint_cms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "upazila")
@Getter
@Setter
@NoArgsConstructor
public class Upazila {

    @Id
    private Long id;

    @Column(name = "upazila_geo", length = 10)
    private String upazilaGeo;

    @Column(name = "upazila_name", nullable = false, length = 120)
    private String upazilaName;

    @Column(name = "upazila_bangla_name", length = 120)
    private String upazilaBanglaName;

    @Column(name = "city_id")
    private Long cityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "district_id", nullable = false)
    private District district;

    @Column(name = "dist_geo", length = 10)
    private String distGeo;

    @Column(name = "div_geo", length = 10)
    private String divGeo;

    @Column(name = "lsg_id", length = 20)
    private String lsgId;
}
