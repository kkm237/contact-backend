package io.github.kkm237.dto;


import io.github.kkm237.model.Contact;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

public class ContactDto {

    @Data
    public static class CreateRequest {
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name max 50 characters")
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name max 50 characters")
        private String lastName;

        @Email(message = "Invalid email format")
        @Size(max = 100)
        private String email;

        @Pattern(regexp = "^[+]?[0-9\\s\\-().]{6,20}$", message = "Invalid phone number format")
        private String phone;

        @Size(max = 200, message = "Address max 200 characters")
        private String address;

        @Size(max = 100, message = "Company max 100 characters")
        private String company;

        @Size(max = 50)
        private String category;

        @Size(max = 500, message = "Notes max 500 characters")
        private String notes;
    }

    @Data
    public static class UpdateRequest {
        @Size(max = 50)
        private String firstName;

        @Size(max = 50)
        private String lastName;

        @Email(message = "Invalid email format")
        @Size(max = 100)
        private String email;

        @Pattern(regexp = "^[+]?[0-9\\s\\-().]{6,20}$", message = "Invalid phone number format")
        private String phone;

        @Size(max = 200)
        private String address;

        @Size(max = 100)
        private String company;

        @Size(max = 50)
        private String category;

        @Size(max = 500)
        private String notes;
    }

    @Data
    public static class ContactResponse {
        private String id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String address;
        private String company;
        private String category;
        private String notes;
        private String ownerId;
        private String ownerUsername;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static ContactResponse fromContact(Contact contact) {
            ContactResponse response = new ContactResponse();
            response.setId(contact.getId());
            response.setFirstName(contact.getFirstName());
            response.setLastName(contact.getLastName());
            response.setEmail(contact.getEmail());
            response.setPhone(contact.getPhone());
            response.setAddress(contact.getAddress());
            response.setCompany(contact.getCompany());
            response.setCategory(contact.getCategory());
            response.setNotes(contact.getNotes());
            response.setOwnerId(contact.getOwner().getId());
            response.setOwnerUsername(contact.getOwner().getUsername());
            response.setCreatedAt(contact.getCreatedAt());
            response.setUpdatedAt(contact.getUpdatedAt());
            return response;
        }
    }
}
