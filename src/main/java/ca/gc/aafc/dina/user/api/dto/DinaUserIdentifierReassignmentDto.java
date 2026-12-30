package ca.gc.aafc.dina.user.api.dto;

import com.toedter.spring.hateoas.jsonapi.JsonApiId;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;
import com.toedter.spring.hateoas.jsonapi.JsonApiTypeForClass;
import lombok.Getter;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@JsonApiTypeForClass(DinaUserIdentifierReassignmentDto.TYPE)
public class DinaUserIdentifierReassignmentDto {

  public static final String TYPE = "user-identifier-reassignment";

  @JsonApiId
  private UUID id;

  private UUID reassignmentToUuid;

}
