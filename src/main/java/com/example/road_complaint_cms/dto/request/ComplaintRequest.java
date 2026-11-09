
package com.example.road_complaint_cms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintRequest {

    @NotNull(message = "Division ID is required")
    @Positive(message = "Division ID must be positive")
    private Integer divisionId;

    @NotNull(message = "District ID is required")
    @Positive(message = "District ID must be positive")
    private Integer districtId;

    @NotNull(message = "Upazila ID is required")
    @Positive(message = "Upazila ID must be positive")
    private Integer upazilaId;

    @Size(max = 255, message = "Road name cannot exceed 255 characters")
    private String roadName;

    @NotBlank(message = "Road location is required")
    private String roadLocation;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Problem type is required")
    @Positive(message = "Problem type ID must be positive")
    private Long problemTypeId;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[0-9+\\-() ]{7,20}$",
            message = "Invalid phone number"
    )
    private String phoneNumber;
}
