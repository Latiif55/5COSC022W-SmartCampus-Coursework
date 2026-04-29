package smartcampus.westminster.api;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(BadRequestException exception) {
        String message = exception.getMessage() == null ? "Invalid request body or parameters." : exception.getMessage();
        return ExceptionMapperSupport.jsonError(Response.Status.BAD_REQUEST, message, uriInfo);
    }
}
