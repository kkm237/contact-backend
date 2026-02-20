package io.github.kkm237.service;


import io.github.kkm237.dto.ContactDto;
import io.github.kkm237.exception.AccessDeniedException;
import io.github.kkm237.exception.ResourceNotFoundException;
import io.github.kkm237.model.AppUser;
import io.github.kkm237.model.AuditLog;
import io.github.kkm237.model.Contact;
import io.github.kkm237.repository.ContactRepository;
import io.github.kkm237.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public Page<ContactDto.ContactResponse> getContactsByOwner(String ownerId, Pageable pageable) {
        return contactRepository.findByOwnerId(ownerId, pageable).map(ContactDto.ContactResponse::fromContact);
    }

    public Page<ContactDto.ContactResponse> searchContacts(String ownerId, String query, Pageable pageable) {
        return contactRepository.searchByOwner(ownerId, query, pageable).map(ContactDto.ContactResponse::fromContact);
    }

    public ContactDto.ContactResponse getContactById(String id, String requesterId, boolean isAdmin) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));

        if (!isAdmin && !contact.getOwner().getId().equals(requesterId)) {
            throw new AccessDeniedException("You don't have permission to view this contact");
        }

        return ContactDto.ContactResponse.fromContact(contact);
    }

    public ContactDto.ContactResponse createContact(ContactDto.CreateRequest request, String ownerId, String performedBy) {
        AppUser owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));

        Contact contact = Contact.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .company(request.getCompany())
                .category(request.getCategory())
                .notes(request.getNotes())
                .owner(owner)
                .build();

        Contact saved = contactRepository.save(contact);

        auditService.log("CREATE_CONTACT", "CONTACT", saved.getId(),
                saved.getFirstName() + " " + saved.getLastName(),
                performedBy, ownerId,
                "Contact created: " + saved.getFirstName() + " " + saved.getLastName(),
                AuditLog.ActionStatus.SUCCESS);

        return ContactDto.ContactResponse.fromContact(saved);
    }

    public ContactDto.ContactResponse updateContact(String id, ContactDto.UpdateRequest request, String requesterId,
                                                    boolean isAdmin, String performedBy) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));

        if (!isAdmin && !contact.getOwner().getId().equals(requesterId)) {
            throw new AccessDeniedException("You don't have permission to update this contact");
        }

        if (request.getFirstName() != null) contact.setFirstName(request.getFirstName());
        if (request.getLastName() != null) contact.setLastName(request.getLastName());
        if (request.getEmail() != null) contact.setEmail(request.getEmail());
        if (request.getPhone() != null) contact.setPhone(request.getPhone());
        if (request.getAddress() != null) contact.setAddress(request.getAddress());
        if (request.getCompany() != null) contact.setCompany(request.getCompany());
        if (request.getCategory() != null) contact.setCategory(request.getCategory());
        if (request.getNotes() != null) contact.setNotes(request.getNotes());

        Contact saved = contactRepository.save(contact);

        auditService.log("UPDATE_CONTACT", "CONTACT", saved.getId(),
                saved.getFirstName() + " " + saved.getLastName(),
                performedBy, requesterId, "Contact updated", AuditLog.ActionStatus.SUCCESS);

        return ContactDto.ContactResponse.fromContact(saved);
    }

    public void deleteContact(String id, String requesterId, boolean isAdmin, String performedBy) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with id: " + id));

        if (!isAdmin && !contact.getOwner().getId().equals(requesterId)) {
            throw new AccessDeniedException("You don't have permission to delete this contact");
        }

        String name = contact.getFirstName() + " " + contact.getLastName();
        contactRepository.delete(contact);

        auditService.log("DELETE_CONTACT", "CONTACT", id, name,
                performedBy, requesterId, "Contact deleted: " + name, AuditLog.ActionStatus.SUCCESS);
    }

    public long getContactCountByOwner(String ownerId) {
        return contactRepository.countByOwnerId(ownerId);
    }

    public long getTotalContacts() {
        return contactRepository.count();
    }
}
