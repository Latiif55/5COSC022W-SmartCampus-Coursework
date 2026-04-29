package smartcampus.westminster.api;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(NotFoundException exception) {
        String message = exception.getMessage() == null ? "Resource not found." : exception.getMessage();
        return ExceptionMapperSupport.jsonError(Response.Status.NOT_FOUND, message, uriInfo);
    }
}
