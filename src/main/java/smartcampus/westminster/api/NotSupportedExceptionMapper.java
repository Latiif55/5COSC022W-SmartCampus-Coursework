package smartcampus.westminster.api;

import javax.ws.rs.NotSupportedException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class NotSupportedExceptionMapper implements ExceptionMapper<NotSupportedException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(NotSupportedException exception) {
        return ExceptionMapperSupport.jsonError(
                Response.Status.UNSUPPORTED_MEDIA_TYPE,
                "This endpoint expects a supported media type, usually application/json.",
                uriInfo
        );
    }
}
