package com.employee.Configuration;

import com.employee.Exception.CustomException;
import com.employee.Model.io.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.codec.ErrorDecoder;

import java.io.InputStream;

public class CustomErrorDecoder implements ErrorDecoder {
    
    @Override
    public Exception decode(String methodKey, feign.Response response) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();

        try (InputStream is = response.body().asInputStream()) {
            ErrorResponse errorResponse = mapper.readValue(is, ErrorResponse.class);
            return new CustomException(errorResponse.getMessage(), errorResponse.getStatus());
        } catch (Exception e) {
            return new CustomException("INTERNAL_SERVER_ERROR");
        }
    }
}
