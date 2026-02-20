package io.github.kkm237.web;


import io.github.kkm237.dto.ContactDto;
import io.github.kkm237.model.AppUser;
import io.github.kkm237.service.ContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @GetMapping
    public ResponseEntity<Page<ContactDto.ContactResponse>> getContacts(
            @RequestParam(required = false) String q,
            @AuthenticationPrincipal AppUser currentUser,
            @PageableDefault(size = 10, sort = "lastName") Pageable pageable) {

        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        String ownerId = currentUser.getId();

        if (q != null && !q.isBlank()) {
            return ResponseEntity.ok(contactService.searchContacts(ownerId, q, pageable));
        }
        return ResponseEntity.ok(contactService.getContactsByOwner(ownerId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDto.ContactResponse> getContact(@PathVariable String id,
                                                                 @AuthenticationPrincipal AppUser currentUser) {
        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        return ResponseEntity.ok(contactService.getContactById(id, currentUser.getId(), isAdmin));
    }

    @PostMapping
    public ResponseEntity<ContactDto.ContactResponse> createContact(@Valid @RequestBody ContactDto.CreateRequest request,
                                                                    @AuthenticationPrincipal AppUser currentUser) {
        ContactDto.ContactResponse created = contactService.createContact(request, currentUser.getId(), currentUser.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactDto.ContactResponse> updateContact(@PathVariable String id,
                                                                    @Valid @RequestBody ContactDto.UpdateRequest request,
                                                                    @AuthenticationPrincipal AppUser currentUser) {
        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        return ResponseEntity.ok(contactService.updateContact(id, request, currentUser.getId(), isAdmin, currentUser.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable String id,
                                              @AuthenticationPrincipal AppUser currentUser) {
        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        contactService.deleteContact(id, currentUser.getId(), isAdmin, currentUser.getUsername());
        return ResponseEntity.noContent().build();
    }
}
