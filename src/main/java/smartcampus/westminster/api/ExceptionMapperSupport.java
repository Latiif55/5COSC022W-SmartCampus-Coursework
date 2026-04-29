package smartcampus.westminster.api;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import smartcampus.westminster.api.model.ErrorResponse;

final class ExceptionMapperSupport {
    private ExceptionMapperSupport() {
    }

    static Response jsonError(Response.Status status, String message, UriInfo uriInfo) {
        String path = uriInfo == null ? "" : uriInfo.getRequestUri().toString();
        ErrorResponse body = new ErrorResponse(status.getStatusCode(), status.getReasonPhrase(), message, path);
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }

    static Response jsonError(int statusCode, String reason, String message, UriInfo uriInfo) {
        String path = uriInfo == null ? "" : uriInfo.getRequestUri().toString();
        ErrorResponse body = new ErrorResponse(statusCode, reason, message, path);
        return Response.status(statusCode).type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
