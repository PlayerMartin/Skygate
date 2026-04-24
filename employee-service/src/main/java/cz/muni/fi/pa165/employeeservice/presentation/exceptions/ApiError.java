package cz.muni.fi.pa165.employeeservice.presentation.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 *
 * @author Vladimir Borek
 */
@Schema(name = "ApiError", description = "Standard API error response")
public record ApiError(
        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "Human-readable error message", example = "Employee with id 15 does not exist")
        String message
) {
}
