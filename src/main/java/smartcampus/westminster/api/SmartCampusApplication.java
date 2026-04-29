package smartcampus.westminster.api;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import smartcampus.westminster.api.BadRequestExceptionMapper;
import smartcampus.westminster.api.GenericExceptionMapper;
import smartcampus.westminster.api.LinkedResourceNotFoundExceptionMapper;
import smartcampus.westminster.api.NotFoundExceptionMapper;
import smartcampus.westminster.api.NotSupportedExceptionMapper;
import smartcampus.westminster.api.RoomNotEmptyExceptionMapper;
import smartcampus.westminster.api.SensorUnavailableExceptionMapper;
import smartcampus.westminster.api.filter.ApiLoggingFilter;
import smartcampus.westminster.api.resource.DiscoveryResource;
import smartcampus.westminster.api.resource.RoomResource;
import smartcampus.westminster.api.resource.SensorResource;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends ResourceConfig {
    public SmartCampusApplication() {
        register(JacksonFeature.class);
        register(DiscoveryResource.class);
        register(RoomResource.class);
        register(SensorResource.class);
        register(ApiLoggingFilter.class);
        register(RoomNotEmptyExceptionMapper.class);
        register(LinkedResourceNotFoundExceptionMapper.class);
        register(SensorUnavailableExceptionMapper.class);
        register(NotFoundExceptionMapper.class);
        register(NotSupportedExceptionMapper.class);
        register(BadRequestExceptionMapper.class);
        register(GenericExceptionMapper.class);
    }
}
