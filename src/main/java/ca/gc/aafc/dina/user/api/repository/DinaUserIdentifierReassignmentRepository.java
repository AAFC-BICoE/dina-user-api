package ca.gc.aafc.dina.user.api.repository;

import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ca.gc.aafc.dina.exception.ResourceNotFoundException;
import ca.gc.aafc.dina.security.auth.DinaAdminCUDAuthorizationService;
import ca.gc.aafc.dina.security.auth.DinaAuthorizationService;
import ca.gc.aafc.dina.user.api.dto.DinaUserIdentifierReassignmentDto;
import ca.gc.aafc.dina.user.api.service.DinaUserIdentifierReassignmentService;

import static com.toedter.spring.hateoas.jsonapi.MediaTypes.JSON_API_VALUE;

/**
 * Administrative endpoint to reassign the records linked to a user identifier (id) to another
 * user identifier (reassignmentToUuid).
 */
@RestController
@RequestMapping(value = "${dina.apiPrefix:}", produces = JSON_API_VALUE)
public class DinaUserIdentifierReassignmentRepository {

  private final DinaAuthorizationService dinaAdminCUDAuthorizationService;
  private final DinaUserIdentifierReassignmentService reassignmentService;

  public DinaUserIdentifierReassignmentRepository(
    DinaAdminCUDAuthorizationService dinaAdminCUDAuthorizationService,
    DinaUserIdentifierReassignmentService reassignmentService) {
    this.dinaAdminCUDAuthorizationService = dinaAdminCUDAuthorizationService;
    this.reassignmentService = reassignmentService;
  }

  @PostMapping(value = "/" + DinaUserIdentifierReassignmentDto.TYPE, consumes = JSON_API_VALUE)
  public ResponseEntity<?> handlePost(
    @RequestBody EntityModel<DinaUserIdentifierReassignmentDto> reassignment)
      throws ResourceNotFoundException {
    DinaUserIdentifierReassignmentDto dto = reassignment.getContent();

    dinaAdminCUDAuthorizationService.authorizeCreate(dto);

    if (dto == null || dto.getId() == null || dto.getReassignmentToUuid() == null) {
      throw new IllegalArgumentException("id and reassignmentToUuid are required");
    }

    reassignmentService.reassign(dto.getId(), dto.getReassignmentToUuid());
    return ResponseEntity.noContent().build();
  }
}
