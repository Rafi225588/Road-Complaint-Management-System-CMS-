
package com.example.road_complaint_cms.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class SystemRoleResponse {

    private Long id;

    private String roleName;

    private String description;

    private Boolean active;

    private LocalDateTime createdAt;
}
