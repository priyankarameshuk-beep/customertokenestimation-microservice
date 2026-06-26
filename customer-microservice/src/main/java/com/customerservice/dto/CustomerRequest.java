package com.customerservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Customer Create/Update Request DTO")
public class CustomerRequest {
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100)
    @Schema(description = "Customer first name", example = "John")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100)
    @Schema(description = "Customer last name", example = "Doe")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email
    @Schema(description = "Customer email", example = "john.doe@example.com")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[0-9]{10,}$")
    @Schema(description = "Customer phone number", example = "+1234567890")
    private String phone;

    @Size(max = 255)
    @Schema(description = "Street address", example = "123 Main St")
    private String streetAddress;

    @Size(max = 100)
    @Schema(description = "City", example = "New York")
    private String city;

    @Size(max = 100)
    @Schema(description = "State/Province", example = "NY")
    private String state;

    @Pattern(regexp = "^[0-9]{5,10}$", message = "Invalid zip code")
    @Schema(description = "Zip code", example = "10001")
    private String zipCode;

    @Size(max = 100)
    @Schema(description = "Country", example = "USA")
    private String country;

    @PastOrPresent
    @Schema(description = "Date of birth", example = "1990-01-15")
    private LocalDate dateOfBirth;

    @NotNull
    @Schema(description = "Account type", example = "INDIVIDUAL")
    private String accountType; // INDIVIDUAL, BUSINESS, PREMIUM

    @NotNull
    @Schema(description = "Customer status", example = "ACTIVE")
    private String status; // ACTIVE, INACTIVE, SUSPENDED, DELETED

    @Min(0)
    @Schema(description = "Loyalty points", example = "100")
    private Integer loyaltyPoints;

    @Size(max = 50)
    @Schema(description = "Preferred language", example = "en")
    private String preferredLanguage;

    @Size(max = 50)
    @Schema(description = "Timezone", example = "America/New_York")
    private String timezone;

    @Schema(description = "Additional metadata as JSON", example = "{}")
    private String metadata;
}
