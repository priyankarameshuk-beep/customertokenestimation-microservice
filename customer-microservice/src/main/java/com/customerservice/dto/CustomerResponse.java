package com.customerservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Customer Response DTO")
public class CustomerResponse {
    @Schema(description = "Customer ID", example = "1")
    private Long id;

    @Schema(description = "Customer first name", example = "John")
    private String firstName;

    @Schema(description = "Customer last name", example = "Doe")
    private String lastName;

    @Schema(description = "Customer email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Customer phone number", example = "+1234567890")
    private String phone;

    @Schema(description = "Street address", example = "123 Main St")
    private String streetAddress;

    @Schema(description = "City", example = "New York")
    private String city;

    @Schema(description = "State/Province", example = "NY")
    private String state;

    @Schema(description = "Zip code", example = "10001")
    private String zipCode;

    @Schema(description = "Country", example = "USA")
    private String country;

    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate dateOfBirth;

    @Schema(description = "Account type", example = "INDIVIDUAL")
    private String accountType;

    @Schema(description = "Customer status", example = "ACTIVE")
    private String status;

    @Schema(description = "Loyalty points", example = "100")
    private Integer loyaltyPoints;

    @Schema(description = "Preferred language", example = "en")
    private String preferredLanguage;

    @Schema(description = "Timezone", example = "America/New_York")
    private String timezone;

    @Schema(description = "Additional metadata", example = "{}")
    private String metadata;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Record last update timestamp")
    private LocalDateTime updatedAt;
}
